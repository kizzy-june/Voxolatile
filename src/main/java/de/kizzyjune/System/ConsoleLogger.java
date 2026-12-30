package de.kizzyjune.System;

import de.kizzyjune.Main;
import de.kizzyjune.PropClass;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.io.StringWriter;
import java.io.PrintWriter;

import static de.kizzyjune.System.EarlyRun.logsFolder;
import static de.kizzyjune.System.EarlyRun.sysLogFolder;

@SuppressWarnings({"CallToPrintStackTrace", "unused", "JavaPrintToLogpoint"})
public final class ConsoleLogger extends PropClass {
    private static boolean shouldSendWebhook = true;
    static boolean crash = true;
    private static final StringBuilder logSb = new StringBuilder();
    private static boolean hasSavedLog = false;

    public ConsoleLogger() {
        super("startupCounter");
    }

    static {
        logSb.append("--- LOG STARTED ");
        logSb.append(Main.startUpTimeDate);
        logSb.append(" ---");
        for (byte b = 0; b < 3; b++) logSb.append("\n");
        try {
            if (!Files.exists(logsFolder)) {
                Files.createDirectories(logsFolder);
                warn("Logs folder doesn't exist, creating it...");
            }
            if (!Files.exists(sysLogFolder)) {
                Files.createDirectories(sysLogFolder);
                warn("Syslog folder doesn't exist, creating it...");
            }
        } catch (final Throwable t) {
            System.err.println(CreateThrowableOverview.get(t));
            System.exit(1);
        }
    }

    public static StringBuilder getSb() {
        return logSb;
    }

    public void saveLogSb() {
        WatchDog.stopAll();
        if (hasSavedLog) handleThrowable(new IllegalStateException("Can only save log once, the shutdown thread is supposed to do so"), true);
        final Path sysLog = Path.of("logs/system/syslog-" + super.readLong() + ".log");
        super.incrementLong();
        try {
            WatchDog.runIgnored(() -> {
                if (Files.exists(sysLog)) Files.deleteIfExists(sysLog);
                Files.writeString(sysLog,logSb.toString());
            }, sysLog);
        } catch (final Throwable t) {
            final String err = "Failed to write log to disk";
            LoggingWebhook.logSync(err);
            System.err.println(err);
        } finally {
            hasSavedLog = true;
        }
    }

    public static void handleThrowable(final Throwable t, final boolean sendWebhook) {
        final String sb = "Something went wrong\n" +
                Util.getThrowableMessage(t) + "\n" +
                "Throwable type: " +
                Util.getThrowableType(t);
        LoggingWebhookPublic.logSync(sb);
        err("Goodbye World!");
        final String stackTrace = getStackTrace(t);
        t.printStackTrace();
        systemLog(stackTrace, 3);
        if (sendWebhook) {
            logStackTraceToWebhook(stackTrace);
        }
        if (crash) {
            crash("Fatal: " + t.getMessage());
        } else {
            crash = true;
        }
        // old bugged shit
    }

    public static void logStackTraceToWebhook(final String stackTrace) {
        if (!shouldSendWebhook) return;

        final String formattedStackTrace = (stackTrace.length() > 1965)
                ? stackTrace.substring(0, 1965) + "..."
                : stackTrace;

        try {
            LoggingWebhook.logAsync("Exception occurred:\n```java\n" + formattedStackTrace + "\n```");
        } catch (final Throwable ignored) {
            final String err = "Error in webhook!";
            System.err.println(err);
            systemLog(err, 3);
        }
    }

    private static String getStackTrace(final Throwable e) {
        final StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    public static void log(final String message) {
        System.out.println("[" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "] INFO: " + message);
        systemLog(message, 1);
    }

    public static void err(final String message) {
        final String reason = ("[" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "] ERROR: " + message);
        System.err.println(reason);
        systemLog(message, 3);
        try {
            LoggingWebhook.logAsync(reason);
        }
        catch (final Throwable t) {
            shouldSendWebhook = false;
            t.printStackTrace();
            crash("Failed to send webhook log");
        }
    }

    static void crash(final String message) {
        if (Main.getGateway() == null) Main.shutdownFromCmd = true;
        final String reason = "[" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "] FATAL (EXITING NOW): " + message;
        System.err.println(reason);
        systemLog(message, 4);
        try {
            if (shouldSendWebhook) {
                LoggingWebhook.logSync(reason);
            }
        } catch (final Throwable t) {
            t.printStackTrace();
            System.err.println("Error sending crash to webhook");
        }
        System.exit(1);
    }

    public static void crashNoLog(final String message) {
        final String reason = "[" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "] (NOT LOGGED) FATAL (EXITING NOW): " + message;
        System.err.println(reason);
        try {
            if (shouldSendWebhook) {
                LoggingWebhook.logSync(reason);
                }
        } catch (final Throwable t) {
            t.printStackTrace();
            System.err.println("Error sending crash to webhook");
        }
        System.exit(1);
    }

    public static void infoNoLog(final String message) {
        final String reason = "[" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "] INFO (NOT LOGGED): " + message;
        IO.println(reason);
    }

    public static void warn(final String message) {
        final String reason = ("[" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "] WARNING: " + message);
        System.err.println(reason);
        systemLog(message, 2);
        try {
            LoggingWebhook.logAsync(reason);
        } catch (final Throwable t) {
            t.printStackTrace();
            System.err.println("Error sending warning to webhook");
        }
    }

    private static void systemLog(final String input, final int logType) {
        if (DataProvider.SHARED_VARIABLES.READ_ONLY_FS) return;
        final String logType2 = switch (logType) {
                case 1 -> "INFO";
                case 2 -> "WARNING";
                case 3 -> "ERROR";
                case 4 -> "CRASH";
                default -> "UNSPECIFIED";
            };
            if (logType2.equals("UNSPECIFIED")) {
                final String reason = "Failed to write to system log: Unspecified log type, input for byte was " + logType;
                System.err.println(reason);
                System.exit(1);
            }
            final String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            final String logEntry = "[" + timestamp + "] " + logType2 + ": " + input + System.lineSeparator();
            logSb.append(logEntry);
    }
}