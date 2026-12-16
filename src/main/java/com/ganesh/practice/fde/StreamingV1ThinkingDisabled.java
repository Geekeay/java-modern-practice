package com.ganesh.practice.fde;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Iterator;
import java.util.stream.Stream;

public class StreamingV1ThinkingDisabled {

    static final ObjectMapper MAPPER = new ObjectMapper();
    static final HttpClient HTTP = HttpClient.newHttpClient();
    static final String MODEL = "claude-haiku-5-5";
    static final int MAX_TOKENS = 50; //1000;

    static final String SYSTEM = """
            You are a support assistant for a telecom order management team.
            Use only the facts inside <order_data>. Answer in plain text, at most 5 sentences.
            """;

    static HttpRequest buildRequest(String question) throws Exception {
        ObjectNode body = MAPPER.createObjectNode();
        body.put("model", MODEL);
        body.put("max_tokens", MAX_TOKENS);
        body.put("stream", true);                                   // the ONE new line
        body.put("system", SYSTEM);
        body.putObject("thinking").put("type", "disabled");
        body.putArray("messages").addObject()
                .put("role", "user")
                .put("content", "<order_data>\n" + PromptDesign.ORDER_1001 + "\n</order_data>\n" + question);

        return HttpRequest.newBuilder()
                .uri(URI.create("https://api.anthropic.com/v1/messages"))
                .header("x-api-key", System.getenv("ANTHROPIC_API_KEY"))
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)))
                .build();
    }

    public static void main(String[] args) throws Exception {
        HttpRequest request = buildRequest("Why did this order fail and what should support do next?");

        long start = System.currentTimeMillis();
        // ofLines(): hand me each line the moment it arrives (instead of ofString(): wait for everything)
        HttpResponse<Stream<String>> response = HTTP.send(request, HttpResponse.BodyHandlers.ofLines());
        System.out.println("HTTP status: " + response.statusCode());

//        response.body().forEach(line ->
//                System.out.printf("%5d ms | %s%n", System.currentTimeMillis() - start, line));

        // in main, instead of response.body().forEach(...)
        Iterator<String> lines = response.body().iterator();
        while (lines.hasNext()) {
            boolean finished = handleLine(lines.next());
            if (finished) break;
        }
        System.out.println();

    }

    //  Please refer the sample response here -> /Users/ganeshkumarnatarajan/IdeaProjects/java-modern-practice/src/main/resources/Stream_Sample_response.log
    static boolean handleLine(String line) throws Exception {   // true = stream finished
        if (!line.startsWith("data: ")) return false;
        JsonNode event = MAPPER.readTree(line.substring(6));

        switch (event.path("type").asText()) {
            case "content_block_delta" -> {                      // same as 2a
                JsonNode delta = event.path("delta");
                if (delta.path("type").asText().equals("text_delta")) {
                    System.out.print(delta.path("text").asText());
                }
            }
            case "message_delta" -> {

                String stopReason = event.path("delta").path("stop_reason").asText();
                int outputTokens = event.path("usage").path("output_tokens").asInt();
                System.out.println("\n\n[stop_reason=" + stopReason + ", output_tokens=" + outputTokens + "]");

                if (stopReason.equals("max_tokens")) {
                    System.out.println("WARNING: answer was cut off");
                }
            }
            case "message_stop" -> { return true; }

            case "error" -> {
                JsonNode error = event.path("error");
                throw new IllegalStateException("Stream error: "
                        + error.path("type").asText() + " - " + error.path("message").asText());
            }
            default -> { }   // message_start, content_block_start/stop, ping: ignore
        }
        return false;
    }
}