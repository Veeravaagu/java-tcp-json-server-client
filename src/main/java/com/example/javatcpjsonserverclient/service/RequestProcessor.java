package com.example.javatcpjsonserverclient.service;

import com.example.javatcpjsonserverclient.model.Request;
import com.example.javatcpjsonserverclient.util.JsonMapperFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Locale;

public class RequestProcessor {

    private final ObjectMapper objectMapper;

    public RequestProcessor() {
        this(JsonMapperFactory.create());
    }

    public RequestProcessor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public JsonNode process(Request request) {
        ObjectNode data = objectMapper.createObjectNode();
        String type = request.getType();

        switch (type) {
            case "ping" -> data.put("message", "pong");
            case "echo" -> data.set("message", request.getPayload().get("message").deepCopy());
            case "uppercase" -> data.put("message", request.getPayload().get("message").asText().toUpperCase(Locale.ROOT));
            default -> throw new IllegalArgumentException("Unsupported request type: " + type);
        }

        return data;
    }
}
