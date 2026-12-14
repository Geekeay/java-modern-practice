package com.ganesh.practice.fde;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URI;
import java.net.http.*;
import java.util.List;
import java.util.Map;

public class ModelSettings {
    private static final int MAX_TOKENS = 1000;
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final Map<String, double[]> PRICE = Map.of(   // $ per 1M tokens: input, output
            "claude-haiku-4-5",  new double[]{1.00, 5.00},
            "claude-haiku-5-5",  new double[]{0.10, 0.50},
            "claude-sonnet-5-5", new double[]{2.00, 10.00});

    record Result(String text, String stopReason, int in, int out, long millis, double cost) {}

    static Result call(String model, String prompt, Double temperature) throws Exception {
        return call(model, null, prompt, temperature);
    }

    static Result call(String model, String system, String prompt, Double temperature) throws Exception {
        ObjectNode body = MAPPER.createObjectNode();
        body.put("model", model);
        body.put("max_tokens", MAX_TOKENS);
        if (system != null) body.put("system", system);
        if (temperature != null) body.put("temperature", temperature);
        body.putArray("messages").addObject().put("role", "user").put("content", prompt);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.anthropic.com/v1/messages"))
                .header("x-api-key", System.getenv("ANTHROPIC_API_KEY"))
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)))
                .build();

        long start = System.nanoTime();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        long millis = (System.nanoTime() - start) / 1_000_000;

        JsonNode root = MAPPER.readTree(response.body());
        if (response.statusCode() != 200) {
            throw new IllegalStateException(response.statusCode() + " "
                    + root.path("error").path("type").asText() + ": " + root.path("error").path("message").asText());
        }
        String text = "";
        for (JsonNode block : root.path("content")) {          // newer models may put a "thinking" block first
            if ("text".equals(block.path("type").asText())) { text = block.path("text").asText(); break; }
        }
        int in = root.path("usage").path("input_tokens").asInt();
        int out = root.path("usage").path("output_tokens").asInt();
        double[] p = PRICE.get(model);
        double cost = in * p[0] / 1_000_000 + out * p[1] / 1_000_000;
        return new Result(text, root.path("stop_reason").asText(), in, out, millis, cost);
    }

    public static void main(String[] args) throws Exception {
        String creative = "Suggest a short, catchy name for an AI assistant that explains failed telecom orders. Reply with the name only.";
        System.out.println("== Part A: temperature on claude-haiku-4-5 ==");
        for (double t : new double[]{0.0, 1.0}) {
            for (int run = 1; run <= 3; run++) {
                System.out.printf("t=%.1f run %d: %s%n", t, run, call("claude-haiku-4-5", creative, t).text());
            }
        }

        String task = "Explain in 2 sentences why a telecom order can fail in provisioning.";
        System.out.println("\n== Part B: same question, three models ==");
        for (String model : List.of("claude-haiku-4-5", "claude-haiku-5-5", "claude-sonnet-5-5")) {
            Result r = call(model, task, null);
            System.out.printf("%s | %d in, %d out | %d ms | $%.5f | %s%n%s%n%n",
                    model, r.in(), r.out(), r.millis(), r.cost(), r.stopReason(), r.text());
        }


        System.out.println("\n== Part B.1 with temp 0.5: same question, three models ==");
        for (String model : List.of("claude-haiku-4-5", "claude-haiku-5-5", "claude-sonnet-5-5")) {
            try {
                Result r = call(model, task, 0.5);
                System.out.printf("%s | %d in, %d out | %d ms | $%.5f | %s%n%s%n%n",
                        model, r.in(), r.out(), r.millis(), r.cost(), r.stopReason(), r.text());
            } catch (IllegalStateException e) {
                System.out.printf("%s | FAILED: %s%n%n", model, e.getMessage());
            }
        }
    }
}