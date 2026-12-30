package de.kizzyjune.System;

import de.kizzyjune.Main;
import discord4j.core.object.presence.ClientActivity;
import discord4j.core.object.presence.Status;
import gb.paintdev.SixtyNineKt;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static de.kizzyjune.System.DataProvider.statuses;

public final class StatusThingy {

    private StatusThingy() {}

    private static final Object LOCK = new Object();
    private static ScheduledExecutorService scheduler;
    private static ScheduledFuture<?> scheduledTask;
    private static Runnable task;
    private static boolean diesel = false;
    private static final String dieselText = "Working 72 hours a day...";

    public static void start() {
        final ThreadFactory daemonThreadFactory = r -> {
            final Thread thread = new Thread(r, "Status changing scheduler thread");
            thread.setDaemon(true);
            return thread;
        };

        synchronized (LOCK) {
            scheduler = Executors.newScheduledThreadPool(1, daemonThreadFactory);

            task = new Runnable() {
                @Override
                public void run() {
                    synchronized (LOCK) {
                        if (!DataProvider.autoStatus) {
                            return;
                        }
                        chooseStatus();
                        final boolean useDieselDelay = diesel;
                        if (diesel) {
                            diesel = false;
                        }
                        final int nextDelay = Random.intWithRange(15 - Random.intWithRange(0, 7, false), 46 + Random.intWithRange(0, 8, false), false);
                        scheduledTask = scheduler.schedule(this, !useDieselDelay ? nextDelay : 72, TimeUnit.MINUTES);
                    }
                }
            };

            if (DataProvider.autoStatus) {
                scheduledTask = scheduler.schedule(task, 0, TimeUnit.NANOSECONDS);
            }
        }

        ConsoleLogger.log("Started status changing scheduler");
    }

    public static Mono<Void> setCustomStatus(final Status presenceStatus, final ClientActivity activity, final String statusText) {
        return Mono.defer(() -> {
            synchronized (LOCK) {
                DataProvider.autoStatus = false;
                diesel = false;
                if (scheduledTask != null) {
                    scheduledTask.cancel(false);
                    scheduledTask = null;
                }
                return Main.setStatus(presenceStatus, activity, statusText);
            }
        });
    }

    public static boolean resumeAutoStatus() {
        synchronized (LOCK) {
            if (DataProvider.autoStatus) {
                return false;
            }
            DataProvider.autoStatus = true;
            if (scheduledTask != null) {
                scheduledTask.cancel(false);
                scheduledTask = null;
            }
            if (scheduler != null) {
                scheduledTask = scheduler.schedule(task, 0, TimeUnit.NANOSECONDS);
            }
            return true;
        }
    }

    private static void chooseStatus() {
        if (!DataProvider.autoStatus) return;
        final List<String> msgs = new ArrayList<>();
        msgs.add("Here's a random number: " + Random.intWithRange(0, 1000, true));
        msgs.add("Random bool: " + Random.randBool());
        msgs.add("Version " + DataProvider.SHARED_CONSTANTS.BOT_INFO[0]);
        msgs.add("It was " + Main.currentDateTime(Random.randBool()) + " when this status was set");
        msgs.add(SixtyNineKt.make69());
        if (!statuses.isEmpty()) {
            msgs.addAll(statuses);
        }
        String randInternal = msgs.get(Random.intWithRange(0, msgs.toArray().length, false));
        randInternal = switch (Random.randByte()) {
            case Byte.MAX_VALUE -> StringUtils.randomise(randInternal);
            case Byte.MIN_VALUE -> StringUtils.reverse(randInternal);
            case -127 -> StringUtils.uppercaseLowercase(randInternal, Random.randBool());
            case -126 -> StringUtils.masterHackerText(randInternal);
            case -125 -> dieselText;
            default -> randInternal;
        };
        if (randInternal.equals(dieselText)) diesel = true;
        Main.setStatus(randInternal);
    }
}