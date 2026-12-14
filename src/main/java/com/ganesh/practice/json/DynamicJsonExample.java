package com.ganesh.practice.json;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

//In Jackson's ObjectNode, put() adds raw Java values (like String, int, double, boolean), while set() attaches another JsonNode (like a nested ObjectNode or ArrayNode).
// Use putObject("address") or putArray("roles") when you want Jackson to create and attach an empty child node for you right away.

public class DynamicJsonExample {
    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // 1. Root JSON object { }
       ObjectNode root = mapper.createObjectNode();
       root.put("id",101);
       root.put("name","Mechanical Keyboard");
       root.put("price",89.99);
       root.put("inStock",true);
       root.putNull("discountCode");

        // 2. Nested JSON object: "dimensions": { ... }
        ObjectNode dimensions = root.putObject("dimensions");
        dimensions.put("widthCm", 36.0);
        dimensions.put("weightGrams", 850);


        // 3. Nested JSON array: "tags": [ ... ]
        ArrayNode tags = root.putArray("tags");
        tags.add("hardware")
            .add("peripherals")
            .add("wireless");

        // 4. Array of objects: "warehouses": [ { ... }, { ... } ]
        ArrayNode warehouses = root.putArray("warehouses");
        warehouses.addObject()
                .put("city","Dortmund")
                .put("qty", 14);
        warehouses.addObject()
                .put("city","Berlin")
                .put("qty", 5);
        // Convert to pretty JSON string
        String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(root);
        System.out.println("JSON Created: " + json);
    }
}