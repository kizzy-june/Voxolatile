package de.kizzyjune.System;

import java.io.PrintWriter;
import java.io.StringWriter;

public final class CreateThrowableOverview {

    private CreateThrowableOverview() {}

    public static String get(final Throwable t) {
        final StringBuilder sb = new StringBuilder();
        final boolean isError = t instanceof Error;
        final boolean isException = t instanceof Exception;
        final boolean justThrowable = !isError && !isException;
        final String type;
        if (isError || isException) {
            type = !isError ? "exception" : "error";
        } else {
            type = "throwable";
        }
        sb.append("Something went wrong\n");
        sb.append(justThrowable ? "A " : "An " + type + " has occurred\nThrowable class: ");
        sb.append(t.getClass());
        sb.append("\n");
        sb.append("Throwable message: ");
        sb.append(t.getMessage());
        sb.append("\nStacktrace:\n");
        final StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        final String stackTrace = sw.toString();
        sb.append(stackTrace);
        String message = sb.toString();
        if (message.length() > 2000) {
            message = message.substring(0, 1997) + "...";
        }
        ConsoleLogger.logStackTraceToWebhook(stackTrace);
        return message;
    }
}