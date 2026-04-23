package com.example.javatcpjsonserverclient.parser;

import com.example.javatcpjsonserverclient.model.Request;
import com.example.javatcpjsonserverclient.model.Response;
import com.example.javatcpjsonserverclient.util.JsonMapperFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonMessageParser {

    private final ObjectMapper objectMapper;

    public JsonMessageParser() {
        this(JsonMapperFactory.create());
    }

    public JsonMessageParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Request parseRequest(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            throw new JsonParsingException("Request body must not be null or blank.");
        }
        try {
            return objectMapper.readValue(rawJson, Request.class);
        } catch (JsonProcessingException exception) {
            throw new JsonParsingException("Malformed JSON request", exception);
        }
    }

    public Response parseResponse(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) {
            throw new JsonParsingException("Response body must not be null or blank.");
        }
        try {
            return objectMapper.readValue(rawJson, Response.class);
        } catch (JsonProcessingException exception) {
            throw new JsonParsingException("Malformed JSON response", exception);
        }
    }

    public String toJson(Response response) {
        try {
            return objectMapper.writeValueAsString(response);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize response", exception);
        }
    }
}
