package de.kizzyjune.System;

public final class  ErrorReporter {

    private ErrorReporter() {}

    private static final boolean[] errorReportMap = {false,false,false};
    // Error ID 0 refers to errors occurring when registering commands to the Discord API.
    // Error ID 1 refers to groq errors.
    // ErrID 2 is errors in the ReloadLists command

    public static void reportError(final Throwable t, final int errId, final String errorMsg) {
       if (t == null && errorMsg == null) ConsoleLogger.handleThrowable(new NullPointerException("Both t and errorMsg were null in ErrorReporter"), true);
       final String errIdString = Integer.toString(errId);
       final char[] errIdChars = errIdString.toCharArray();
       if (errIdChars[0] == '-') ConsoleLogger.handleThrowable(new IllegalArgumentException("errId in ErrorReporter was negative"), true);
       if (errorReportMap[errId]) return;
       if (t != null) {
           LoggingWebhook.logAsync(CreateThrowableOverview.get(t));
           setErrorReportMap(errId);
           return;
       } else {
           final StringBuilder sb = new StringBuilder();
           sb.append(DataProvider.SHARED_CONSTANTS.ERROR);
           sb.append("\n");
           if (errorMsg == null) {
               ConsoleLogger.handleThrowable(new NullPointerException("errorMsg was null in ErrorReporter when t was also null"), true);
           }
           sb.append(errorMsg);
           LoggingWebhook.logAsync(sb.toString());
       }
       setErrorReportMap(errId);
    }
    private static void setErrorReportMap(final int errId) {
        errorReportMap[errId] = true;
    }
}