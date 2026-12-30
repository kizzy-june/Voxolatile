package de.kizzyjune.System;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class LoggingWebhookPublic {

    private LoggingWebhookPublic() {}

    private final static HttpClient httpWoman = HttpClient.newHttpClient();
    private static String address;

    static {
        try {
            address = Util.getPublicWebhookUrl();
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t, true);
        }
    }

    private static HttpRequest buildRequest(final String message) {
        final String escapedMessage = message
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
        final String json = "{\"content\": \"" + escapedMessage + "\"}";
        return HttpRequest.newBuilder()
                .uri(URI.create(address))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }
    public static void logSync(final String message) {
        try {
            final HttpRequest request = buildRequest(message);
            final HttpResponse<String> response = httpWoman.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 400) {
                System.err.println("Webhook failed with status " + response.statusCode() + ": " + response.body());
            }
        } catch (final Exception e) {
            System.err.println("An exception occurred while sending sync webhook: " + e.getClass().getSimpleName());
        }
    }

    @SuppressWarnings("CallToPrintStackTrace")
    public static void logAsync(final String message) {
        try {
            final HttpRequest request = buildRequest(message);
            httpWoman.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .whenComplete((res, _) -> {
                        if (res != null && res.statusCode() >= 400) {
                            System.err.println("Async webhook failed with status " + res.statusCode() + ": " + res.body());
                        }
                    });
        } catch (final Throwable t) {
            System.err.println("An exception occurred while sending async webhook");
            t.printStackTrace();
        }
    }
}
