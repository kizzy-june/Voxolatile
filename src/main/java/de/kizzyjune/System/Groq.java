package de.kizzyjune.System;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class Groq {

    private Groq() {}

    static volatile boolean hasHadError = false;
    private static final ObjectMapper objMapper = new ObjectMapper();
    private static String GROQ_API_KEY;
    private static final HttpClient client = HttpClient.newHttpClient();

    static {
        try {
            GROQ_API_KEY = Util.getGroqToken();
        } catch (final Throwable t) {
            ConsoleLogger.handleThrowable(t, true);
        }
    }

    private static String groq(final String prompt) {
        try {
            final ObjectNode rootNode = objMapper.createObjectNode();
            rootNode.put("model", "openai/gpt-oss-120b");
            final ArrayNode messagesNode = rootNode.putArray("messages");
            final ObjectNode userMessage = messagesNode.addObject();
            userMessage.put("role", "user");
            userMessage.put("content", prompt != null ? prompt : "");

            final String jsonBody = objMapper.writeValueAsString(rootNode);

            final HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.groq.com/openai/v1/chat/completions"))
                    .header("Authorization", "Bearer " + GROQ_API_KEY)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            final HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                hasHadError = false;
                final JsonNode resNode = objMapper.readTree(response.body());
                return resNode.path("choices")
                        .path(0)
                        .path("message")
                        .path("content")
                        .asText();
            } else {
                return "err:" + response.statusCode();
            }
        } catch (final Throwable t) {
            return null;
        }
    }

    @SuppressWarnings({"DataFlowIssue", "ConstantValue"})
    public static String groqWrapper(final String prompt) {
        final String ERR = DataProvider.SHARED_CONSTANTS.ERROR + "\nThe error has been reported";
        final String ERR2 = "Groq is currently unavailable";
        // Safety precaution: Don't process prompt if it contains "err:"
        // Someone could be instructing the AI to respond with a message starting with "err:"
        // In this case, force the hasHadError bool to stay on false and don't report error
        final boolean safety = prompt.toLowerCase().contains("err:");
        final String response = groq(prompt);
        String result;
        if (response.startsWith("err:")) {
            final boolean alreadyHadError = hasHadError;
            if (!safety) {
                ErrorReporter.reportError(null, 1, "Groq error: API responded with code " + response.substring(4));
                hasHadError = true;
            }
            result = alreadyHadError ? ERR2 : ERR;
        } else {
            result = response;
        }

        if (result != null && result.length() > 2000) {
            result = result.substring(0, 1997) + "...";
        }
        return result;
    }
}