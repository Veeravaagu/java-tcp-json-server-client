package com.example.javatcpjsonserverclient.service;

import com.example.javatcpjsonserverclient.model.Request;
import com.example.javatcpjsonserverclient.util.JsonMapperFactory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RequestProcessorTest {

    private final ObjectMapper objectMapper = JsonMapperFactory.create();
    private final RequestProcessor processor = new RequestProcessor();

    @Test
    void returnsPongForPing() {
        Request request = new Request("ping", "req-1", objectMapper.createObjectNode());

        JsonNode data = processor.process(request);

        assertEquals("pong", data.get("message").asText());
    }

    @Test
    void echoesMessage() {
        Request request = new Request(
                "echo",
                "req-2",
                objectMapper.createObjectNode().put("message", "mirror")
        );

        JsonNode data = processor.process(request);

        assertEquals("mirror", data.get("message").asText());
    }

    @Test
    void uppercasesMessage() {
        Request request = new Request(
                "uppercase",
                "req-3",
                objectMapper.createObjectNode().put("message", "hello world")
        );

        JsonNode data = processor.process(request);

        assertEquals("HELLO WORLD", data.get("message").asText());
    }

    @Test
    void throwsForUnsupportedType() {
        Request request = new Request("reverse", "req-4", objectMapper.createObjectNode());

        assertThrows(IllegalArgumentException.class, () -> processor.process(request));
    }
}
