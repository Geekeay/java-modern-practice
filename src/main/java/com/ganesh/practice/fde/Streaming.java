package com.ganesh.practice.fde;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URI;
import java.net.http.*;
import java.util.stream.Stream;
import java.util.Iterator;

public class Streaming {

    static final ObjectMapper MAPPER = new ObjectMapper();
    static final HttpClient HTTP = HttpClient.newHttpClient();
    static final String MODEL = "claude-haiku-5-5";
    static final int MAX_TOKENS = 1000;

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
            handleLine(lines.next());
            //andleLineGKPlay(lines.next(), false);
        }
        System.out.println();

    }

    //  Please refer the sample response here -> /Users/ganeshkumarnatarajan/IdeaProjects/java-modern-practice/src/main/resources/Stream_Sample_response.log
    static void handleLine(String line) throws Exception {
        if (!line.startsWith("data: ")) return;               // 1
        JsonNode event = MAPPER.readTree(line.substring(6));   // 2
        String type = event.path("type").asText();            // 3

        if (type.equals("content_block_delta")) {             // 4
            JsonNode delta = event.path("delta");
            if (delta.path("type").asText().equals("text_delta")) {
                System.out.print(delta.path("text").asText()); // 5
                System.out.flush();
            }
        }
    }

    //  Please refer the sample response here -> /Users/ganeshkumarnatarajan/IdeaProjects/java-modern-practice/src/main/resources/Stream_Sample_response.log

    static void handleLineGKPlay(String line, boolean debug) throws Exception {
        if (!line.startsWith("data: ")) return;               // 1

        // data: {"type":"content_block_delta","index":1,"delta":{"type":"text_delta","text":"Order 1001 "}}
        // 0123456
        if (debug) System.out.println("line.substring(6) :" +line.substring(6));

        // event -> {"type":"content_block_delta","index":1,"delta":{"type":"text_delta","text":"Order 1001 "}}
        JsonNode event = MAPPER.readTree(line.substring(6));   // 2

        //type -> content_block_delta from {"type":"content_block_delta" .....}
        String type = event.path("type").asText();            // 3

        if (type.equals("content_block_delta")) {             // 4

            // delta -> {"type":"text_delta","text":"Order 1001 "}  from {"type":"content_block_delta","index":1,"delta":{"type":"text_delta","text":"Order 1001 "}}
            JsonNode delta = event.path("delta");
            if (delta.path("type").asText().equals("text_delta")) {
                System.out.print(delta.path("text").asText()); // 5
                //System.out.flush();
            }
        }
    }
}