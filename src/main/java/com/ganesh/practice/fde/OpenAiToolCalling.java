package com.ganesh.practice.fde;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.net.URI;
import java.net.http.*;

public class OpenAiToolCalling {

    static final ObjectMapper MAPPER = new ObjectMapper();
    static final HttpClient HTTP = HttpClient.newHttpClient();
    static final String URL = "https://openrouter.ai/api/v1/chat/completions";
    static final String MODEL = "meta/muse-ember-1.1:free";
    static final int MAX_TOKENS = 1000;

    // Same two tools, wrapped in {type: function, function: {...}} and "parameters" instead of "input_schema"
    static final String TOOLS = """
            [
              {
                "type": "function",
                "function": {
                  "name": "get_order_status",
                  "description": "Returns the current state and the event log of one telecom order, by order ID. Use it whenever the user asks about a specific order. Read-only: it never changes the order.",
                  "parameters": {
                    "type": "object",
                    "properties": {
                      "orderId": { "type": "string", "description": "The order ID, digits only, for example 1001" }
                    },
                    "required": ["orderId"],
                    "additionalProperties": false
                  }
                }
              },
              {
                "type": "function",
                "function": {
                  "name": "find_orders_by_address",
                  "description": "Finds order IDs for a street address. Use it when the user describes an order by its address instead of giving an order ID.",
                  "parameters": {
                    "type": "object",
                    "properties": {
                      "address": { "type": "string", "description": "Street and house number, for example Hauptstr. 5" }
                    },
                    "required": ["address"],
                    "additionalProperties": false
                  }
                }
              }
            ]
            """;

    static JsonNode callApi(ArrayNode messages) throws Exception {
        ObjectNode body = MAPPER.createObjectNode();
        body.put("model", MODEL);
        body.put("max_tokens", MAX_TOKENS);
        body.set("tools", MAPPER.readTree(TOOLS));
        body.set("messages", messages);          // no top-level "system" field here

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(URL))
                .header("Authorization", "Bearer " + System.getenv("OPENROUTER_API_KEY"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body)))
                .build();

        System.out.println("REQUEST:\n" + MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(body));
        System.out.println();

        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        JsonNode json = MAPPER.readTree(response.body());
        if (response.statusCode() != 200) {
            throw new IllegalStateException(response.statusCode() + ": " + json.path("error").path("message").asText());
        }
        return json;
    }

    public static void main(String[] args) throws Exception {
        ArrayNode messages = MAPPER.createArrayNode();
        messages.addObject().put("role", "system").put("content", ToolCalling.SYSTEM);   // system is a MESSAGE here
        messages.addObject().put("role", "user").put("content", "Why did order 1001 fail and what should support do next?");

        JsonNode response = callApi(messages);
        System.out.println("RESPONSE:\n" + MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(response));
    }
}