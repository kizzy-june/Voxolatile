package de.kizzyjune.System;

import java.util.concurrent.*;

@SuppressWarnings("resource")
public final class Scheduler2 {

    private Scheduler2() {}

    private static boolean run = false;
    public static void start() {
        final ThreadFactory daemonThreadFactory = r -> {
            final Thread thread = new Thread(r, "Misc. scheduler thread");
            thread.setDaemon(true);
            return thread;
        };

        final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1, daemonThreadFactory);

        final Runnable task = new Runnable() {
            @Override
            public void run() {
                if (!run) {
                    run = true;
                    scheduler.schedule(this, 12, TimeUnit.HOURS);
                    return;
                }
                Groq.hasHadError = false;
                scheduler.schedule(this, 12, TimeUnit.HOURS);
            }
        };

        scheduler.schedule(task, 0, TimeUnit.NANOSECONDS);

        ConsoleLogger.log("Started misc. scheduler thread");
    }
}