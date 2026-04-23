package com.example.javatcpjsonserverclient.service;

import com.example.javatcpjsonserverclient.model.Response;
import com.example.javatcpjsonserverclient.util.JsonMapperFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ResponseFactoryTest {

    private final ObjectMapper objectMapper = JsonMapperFactory.create();
    private final ResponseFactory responseFactory = new ResponseFactory();

    @Test
    void buildsSuccessResponse() {
        ObjectNode data = objectMapper.createObjectNode().put("message", "pong");

        Response response = responseFactory.success("req-1", data, "ok");

        assertEquals("success", response.getStatus());
        assertEquals("req-1", response.getRequestId());
        assertEquals("pong", response.getData().get("message").asText());
        assertNull(response.getErrorCode());
        assertEquals("ok", response.getMessage());
    }

    @Test
    void buildsErrorResponse() {
        Response response = responseFactory.error("req-2", "VALIDATION_ERROR", "bad request");

        assertEquals("error", response.getStatus());
        assertEquals("req-2", response.getRequestId());
        assertNull(response.getData());
        assertEquals("VALIDATION_ERROR", response.getErrorCode());
        assertEquals("bad request", response.getMessage());
    }
}
