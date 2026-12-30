package de.kizzyjune.System;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;

public final class WatchDog {
    private static final long DEBOUNCE_SECONDS = 3L;
    private static final long SUPPRESS_GRACE_NANOS = TimeUnit.SECONDS.toNanos(3);
    private static int watchdogsMade = 0;
    private static volatile boolean allStopped = false;
    private static final Set<ActiveWatcher> activeWatchers = ConcurrentHashMap.newKeySet();
    private static final Map<Path, SuppressionState> suppressedPaths = new ConcurrentHashMap<>();

    @FunctionalInterface
    public interface ThrowingRunnable<E extends Throwable> {
        void run() throws E;
    }

    private static final class SuppressionState {
        int activeWrites;
        boolean hasDeadline;
        long suppressUntilNanos;
    }

    private static final class ActiveWatcher {
        private final AtomicBoolean stopped;
        private final WatchService watcher;
        private final ScheduledExecutorService debouncer;
        private final Map<Path, ScheduledFuture<?>> pending;
        private final Thread thread;

        private ActiveWatcher(
                final AtomicBoolean stopped,
                final WatchService watcher,
                final ScheduledExecutorService debouncer,
                final Map<Path, ScheduledFuture<?>> pending,
                final Thread thread
        ) {
            this.stopped = stopped;
            this.watcher = watcher;
            this.debouncer = debouncer;
            this.pending = pending;
            this.thread = thread;
        }

        void stop() {
            if (!stopped.compareAndSet(false, true)) {
                return;
            }
            synchronized (pending) {
                for (final ScheduledFuture<?> future : pending.values()) {
                    future.cancel(false);
                }
                pending.clear();
                debouncer.shutdownNow();
            }
            thread.interrupt();
            try {
                watcher.close();
            } catch (final IOException ignored) {
            }
        }
    }

    WatchDog() {
        ConsoleLogger.log("(A WatchDog has started!) Woof!");
    }

    public static void stopAll() {
        allStopped = true;
        for (final ActiveWatcher active : activeWatchers) {
            active.stop();
        }
        activeWatchers.clear();
    }

    public static <E extends Throwable> void runIgnored(final ThrowingRunnable<E> action, final Path... paths) throws E {
        final Path[] normalized = new Path[paths.length];
        for (int i = 0; i < paths.length; i++) {
            normalized[i] = paths[i].toAbsolutePath().normalize();
            beginSuppress(normalized[i]);
        }
        try {
            action.run();
        } finally {
            final long untilNanos = System.nanoTime() + SUPPRESS_GRACE_NANOS;
            for (final Path path : normalized) {
                endSuppress(path, untilNanos);
            }
        }
    }

    private static void beginSuppress(final Path normalized) {
        suppressedPaths.compute(normalized, (_, state) -> {
            final SuppressionState s = (state != null) ? state : new SuppressionState();
            s.activeWrites++;
            return s;
        });
    }

    private static void endSuppress(final Path normalized, final long untilNanos) {
        suppressedPaths.computeIfPresent(normalized, (_, state) -> {
            state.activeWrites = Math.max(0, state.activeWrites - 1);
            if (!state.hasDeadline || (untilNanos - state.suppressUntilNanos > 0)) {
                state.hasDeadline = true;
                state.suppressUntilNanos = untilNanos;
            }
            return state;
        });
    }

    private static boolean isSuppressed(final Path normalized) {
        final boolean[] suppressed = {false};
        suppressedPaths.computeIfPresent(normalized, (_, state) -> {
            if (state.activeWrites > 0) {
                suppressed[0] = true;
                return state;
            }
            if (state.hasDeadline && (state.suppressUntilNanos - System.nanoTime() > 0)) {
                suppressed[0] = true;
                return state;
            }
            return null;
        });
        return suppressed[0];
    }

    Thread start(final Path dir, final BiConsumer<WatchEvent.Kind<?>, Path> onChange) throws IOException {
        final int id = ++watchdogsMade;
        final WatchService watcher = FileSystems.getDefault().newWatchService();
        dir.register(watcher,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_MODIFY,
                StandardWatchEventKinds.ENTRY_DELETE);

        final ScheduledExecutorService debouncer = Executors.newSingleThreadScheduledExecutor(r -> {
            final Thread t = new Thread(r, String.format("WatchDog #%d debouncer", id));
            t.setDaemon(true);
            return t;
        });
        final Map<Path, ScheduledFuture<?>> pending = new HashMap<>();
        final AtomicBoolean stopped = new AtomicBoolean(false);
        final ActiveWatcher[] handleHolder = new ActiveWatcher[1];

        final Thread thread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted() && !allStopped && !stopped.get()) {
                    final WatchKey key = watcher.take();
                    for (final WatchEvent<?> event : key.pollEvents()) {
                        if (allStopped || stopped.get()) {
                            return;
                        }
                        final WatchEvent.Kind<?> kind = event.kind();
                        if (kind == StandardWatchEventKinds.OVERFLOW) {
                            continue;
                        }
                        final Path file = dir.resolve((Path) event.context());
                        final Path normalized = file.toAbsolutePath().normalize();
                        if (isSuppressed(normalized)) {
                            continue;
                        }
                        synchronized (pending) {
                            if (allStopped || stopped.get()) {
                                return;
                            }
                            final ScheduledFuture<?> previous = pending.get(normalized);
                            if (previous != null) {
                                previous.cancel(false);
                            }
                            final ScheduledFuture<?>[] holder = new ScheduledFuture<?>[1];
                            holder[0] = debouncer.schedule(() -> {
                                synchronized (pending) {
                                    if (allStopped || stopped.get() || pending.get(normalized) != holder[0]) {
                                        return;
                                    }
                                    pending.remove(normalized);
                                }
                                if (allStopped || stopped.get()) {
                                    return;
                                }
                                try {
                                    onChange.accept(kind, file);
                                } catch (final Throwable t) {
                                    ConsoleLogger.handleThrowable(t, true);
                                }
                            }, DEBOUNCE_SECONDS, TimeUnit.SECONDS);
                            pending.put(normalized, holder[0]);
                        }
                    }
                    if (!key.reset()) break;
                }
            } catch (final Throwable t) {
                if (allStopped || stopped.get() || t instanceof InterruptedException || t instanceof ClosedWatchServiceException) {
                    if (t instanceof InterruptedException) {
                        Thread.currentThread().interrupt();
                    }
                    return;
                }
                ConsoleLogger.handleThrowable(t, true);
            } finally {
                final ActiveWatcher handle = handleHolder[0];
                if (handle != null) {
                    activeWatchers.remove(handle);
                    handle.stop();
                } else {
                    debouncer.shutdownNow();
                    try { watcher.close(); } catch (IOException ignored) {}
                }
            }
        }, String.format("WatchDog #%d, he's so cute!!!", id));

        final ActiveWatcher handle = new ActiveWatcher(stopped, watcher, debouncer, pending, thread);
        handleHolder[0] = handle;
        activeWatchers.add(handle);
        if (allStopped) {
            activeWatchers.remove(handle);
            handle.stop();
            return thread;
        }

        thread.setDaemon(true);
        thread.start();
        return thread;
    }
}
