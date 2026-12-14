import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

static void main() throws Exception {
    //String apiKey = System.getenv("ANTHROPIC_API_KEY");
    String apiKey = getAPIKey("ANTHROPIC_API_KEY");
    if (apiKey == null) throw new IllegalStateException("Set ANTHROPIC_API_KEY first");

    String body = """
        {
          "model": "claude-haiku-4-5",
          "max_tokens": 2000,
          "messages": [
            {"role": "user", "content": "Explain in 2 sentences why a telecom order can fail in provisioning."}
          ]
        }
        """;

    HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("https://api.anthropic.com/v1/messages"))
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .header("content-type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();

    HttpResponse<String> response = HttpClient.newHttpClient()
            .send(request, HttpResponse.BodyHandlers.ofString());

//    IO.println("Status: " + response.statusCode());
//      IO.println(response.body());

    ObjectMapper mapper = new ObjectMapper();
    JsonNode root = mapper.readTree(response.body());

//    JsonNode root = new ObjectMapper().readTree(response.body());

    if (response.statusCode() != 200) {
        JsonNode err = root.path("error");
        System.out.printf("API error %d %s: %s (request %s)%n",
                response.statusCode(), err.path("type").asText(),
                err.path("message").asText(), root.path("request_id").asText());
        return;
    }

    String text = root.path("content").get(0).path("text").asText();
    String stopReason = root.path("stop_reason").asText();
    int in  = root.path("usage").path("input_tokens").asInt();
    int out = root.path("usage").path("output_tokens").asInt();
    double cost = in * 1.0 / 1_000_000 + out * 5.0 / 1_000_000;

    System.out.println(text);
    if ("max_tokens".equals(stopReason)) {
        System.out.println("WARNING: answer was cut off");
    }
    System.out.printf("Tokens: %d in, %d out, about $%.5f%n", in, out, cost);
    System.out.println();
    System.out.println("Response Body:");
    System.out.println("----------------");
    System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root));
}

 static String getAPIKey(String key){
    String apiKey = switch(key) {
        case "ANTHROPIC_API_KEY" -> System.getenv("ANTHROPIC_API_KEY");
        default -> key;
    };
    return apiKey;
}

