package com.ganesh.practice.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
public class JacksonBasics {

    record Product(long id, String name, double price, boolean inStock){}
    public static void main(String[] args) throws JsonProcessingException {

        ObjectMapper mapper = new ObjectMapper();

        //1. Java Object -> JSON (Serialization)
        Product laptop = new Product(101, "Mechanical Keyboard", 89.99, true);
        String json = mapper.writeValueAsString(laptop);
        System.out.println("Compact JSON: " + json);

        // Pretty-printed JSON (useful for debugging/logging)
        String prettyJson =  mapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(laptop);

        System.out.println("Pretty JSON: \n" + prettyJson);

        // 2. JSON String -> Java Object (Deserialization)
        String inputJson = """
                {
                  "id": 202,
                  "name": "USB-C Hub",
                  "price": 34.50,
                  "inStock": false
                }
                """;

        Product parsed = mapper.readValue(inputJson, Product.class);
        System.out.println("Parsed Object: " + parsed);
    }
}
