package com.ganesh.practice.fde;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URI;
import java.net.http.*;
import java.util.Map;

public class ToolCalling {

    static final ObjectMapper MAPPER = new ObjectMapper();
    static final HttpClient HTTP = HttpClient.newHttpClient();
    static final String MODEL = "claude-haiku-5-5";
    static final int MAX_TOKENS = 1000;
    static final int MAX_STEPS = 5;

    // 1. Your "order service". At a customer this is a REST call or a DB query.
    static final Map<String, String> ORDER_DB = Map.of(
            "1001", PromptDesign.ORDER_1001,
            "1002", PromptDesign.ORDER_1002);

    static String getOrderStatus(String orderId) {
        String data = ORDER_DB.get(orderId);
        if (data == null) {
            throw new IllegalArgumentException("Order " + orderId + " not found");
        }
        return data;
    }
    static String findOrdersByAddress(String address) {
        var ids = ORDER_DB.entrySet().stream()
                .filter(e -> e.getValue().toLowerCase().contains(address.toLowerCase()))
                .map(Map.Entry::getKey)
                .toList();
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("No orders found for address " + address);
        }
        return "Order IDs: " + ids;
    }
    // 2. The menu: what the model may ASK for. It can never run it itself.
    static final String TOOLS = """
            [
              {
                "name": "get_order_status",
                "description": "Returns the current state and the event log of one telecom order, by order ID. Use it whenever the user asks about a specific order. Read-only: it never changes the order.",
                "strict": true,
                "input_schema": {
                  "type": "object",
                  "properties": {
                    "orderId": { "type": "string", "description": "The order ID, digits only, for example 1001" }
                  },
                  "required": ["orderId"],
                  "additionalProperties": false
                }
              },
              {
                "name": "find_orders_by_address",
                "description": "Finds order IDs for a street address. Use it when the user describes an order by its address instead of giving an order ID.",
                "strict": true,
                "input_schema": {
                  "type": "object",
                  "properties": {
                    "address": { "type": "string", "description": "Street and house number, for example Hauptstr. 5" }
                  },
                  "required": ["address"],
                  "additionalProperties": false
                }
              }
            ]
            """;

    static final String SYSTEM = """
            You are a support assistant for a telecom order management team.
            Your readers are support agents.
            Rules:
            - For any question about a specific order, call get_order_status first. Never guess order data.
            - Use only facts returned by the tool. If the cause is not in the data, say so.
            - If the tool returns an error, tell the agent plainly. Never invent an order.
            - Answer in at most 5 sentences, plain text, no Markdown.
            """;
    // callApi Method ----------------------------------------
    static JsonNode callApi(ArrayNode messages) throws Exception {
        ObjectNode body = MAPPER.createObjectNode();
        body.put("model", MODEL);
        body.put("max_tokens", MAX_TOKENS);
        body.put("system", SYSTEM);
        body.set("tools", MAPPER.readTree(TOOLS));
        body.set("messages", messages);

        //In Jackson's ObjectNode, put() adds raw Java values (like String, int, double, boolean), while set() attaches another JsonNode (like a nested ObjectNode or ArrayNode).
        // Use putObject("address") or putArray("roles") when you want Jackson to create and attach an empty child node for you right away.

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.anthropic.com/v1/messages"))
                .header("x-api-key", System.getenv("ANTHROPIC_API_KEY"))
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)))
                .build();

        if (DEBUG) {
            System.out.println("REQUEST BODY:\n" + MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(body));
            System.out.println();
        }

        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode json = MAPPER.readTree(response.body());
        if (response.statusCode() != 200) {
            throw new IllegalStateException(response.statusCode() + " "
                    + json.path("error").path("type").asText() + ": "
                    + json.path("error").path("message").asText());
        }
        return json;
    }
    static void ask(String question) throws Exception{
        ask(question, MAX_STEPS);
    }
    // "ask" Method ----------------------------------------
    static void ask(String question, int maxSteps) throws Exception {
        System.out.println("QUESTION: " + question);
        ArrayNode messages = MAPPER.createArrayNode();
        messages.addObject().put("role", "user").put("content", question);

        for (int step = 1; step <= maxSteps; step++) {
            JsonNode response = callApi(messages);

            String stopReason = response.path("stop_reason").asText();
            System.out.println("STEP " + step + ": stop_reason = " + stopReason + ", tokens in/out = "
                    + response.path("usage").path("input_tokens").asInt() + " / "
                    + response.path("usage").path("output_tokens").asInt());

            // 3. Append the model's FULL reply (thinking, text, tool_use) to the history, unchanged
            messages.addObject().put("role", "assistant").set("content", response.path("content"));

            if (DEBUG) {
                System.out.println("RESPONSE Body):\n" + MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(response));
                System.out.println();
            }

            if (!"tool_use".equals(stopReason)) {
                if ("max_tokens".equals(stopReason)) {
                    System.out.println("WARNING: answer cut off");
                }
                for (JsonNode block : response.path("content")) {
                    if ("text".equals(block.path("type").asText())) {
                        System.out.println("ANSWER: " + block.path("text").asText());
                    }
                }
                return;
            }

            // 4. The model asked for tools: YOUR code runs each one
            ArrayNode results = MAPPER.createArrayNode();
            for (JsonNode block : response.path("content")) {
                if (!"tool_use".equals(block.path("type").asText())) {
                    continue;
                }
                System.out.println("  MODEL ASKS: " + block.path("name").asText() + " " + block.path("input"));
                ObjectNode result = results.addObject()
                        .put("type", "tool_result")
                        .put("tool_use_id", block.path("id").asText());
                try {
                    String data = switch (block.path("name").asText()) {
                        case "get_order_status"       -> getOrderStatus(block.path("input").path("orderId").asText());
                        case "find_orders_by_address" -> findOrdersByAddress(block.path("input").path("address").asText());
                        default -> throw new IllegalArgumentException("Unknown tool: " + block.path("name").asText());
                    };
                    result.put("content", data);
                    System.out.println("  JAVA RETURNS: order data, " + data.length() + " chars");
                } catch (IllegalArgumentException e) {
                    result.put("content", e.getMessage()).put("is_error", true);
                    System.out.println("  JAVA RETURNS ERROR: " + e.getMessage());
                }
            }

            // 5. Results go back as a USER message, matched by tool_use_id
            messages.addObject().put("role", "user").set("content", results);
        }
        System.out.println("STOPPED: more than " + MAX_STEPS + " steps");
    }
    static boolean DEBUG = true;
    // main Method ----------------------------------------
    public static void main(String[] args) throws Exception {
        ask("Why did order 1001 fail and what should support do next?", 2);
        // ask("Why did the fibre order at Hauptstr. 5 fail?");
        // ask( "Compare orders 1001 and 1002. Which can support fix faster?");
        // ask("What is the status of order 9999?");
        //ask("What does OLT stand for?");

    }
}

/* tests
    1. Address chain, after adding the second tool and the switch: "Why did the fibre order at Hauptstr. 5 fail?" Expect 3 steps.
    2. Parallel: "Compare orders 1001 and 1002. Which can support fix faster?" Look for two MODEL ASKS lines in one step.
    3. Unknown order: "What is the status of order 9999?" Does it admit the order doesn't exist?
    4. Break it: comment out the assistant append line and ask about 1001. Expect a 400.

    5. ("What does OLT stand for?" is optional, just to see that it answers without calling a tool.)
 */