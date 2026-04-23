package com.example.javatcpjsonserverclient.service;

import com.example.javatcpjsonserverclient.model.Request;
import com.example.javatcpjsonserverclient.util.JsonMapperFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestValidatorTest {

    private final ObjectMapper objectMapper = JsonMapperFactory.create();
    private final RequestValidator validator = new RequestValidator();

    @Test
    void rejectsMissingType() {
        ObjectNode payload = objectMapper.createObjectNode().put("message", "hello");
        Request request = new Request(null, "req-0", payload);

        ValidationResult result = validator.validate(request);

        assertFalse(result.isValid());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        assertEquals("Field 'type' is required.", result.getMessage());
    }

    @Test
    void rejectsMissingRequiredField() {
        ObjectNode payload = objectMapper.createObjectNode().put("message", "hello");
        Request request = new Request("echo", "", payload);

        ValidationResult result = validator.validate(request);

        assertFalse(result.isValid());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        assertEquals("Field 'requestId' is required.", result.getMessage());
    }

    @Test
    void rejectsMissingPayload() {
        Request request = new Request("echo", "req-1", null);

        ValidationResult result = validator.validate(request);

        assertFalse(result.isValid());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        assertEquals("Field 'payload' is required.", result.getMessage());
    }

    @Test
    void rejectsUnsupportedRequestType() {
        ObjectNode payload = objectMapper.createObjectNode();
        Request request = new Request("reverse", "req-2", payload);

        ValidationResult result = validator.validate(request);

        assertFalse(result.isValid());
        assertEquals("UNSUPPORTED_TYPE", result.getErrorCode());
        assertEquals("Unsupported request type: reverse", result.getMessage());
    }

    @Test
    void rejectsNonObjectPayload() {
        Request request = new Request("echo", "req-3", objectMapper.getNodeFactory().textNode("hello"));

        ValidationResult result = validator.validate(request);

        assertFalse(result.isValid());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        assertEquals("Field 'payload' must be a JSON object.", result.getMessage());
    }

    @Test
    void rejectsMissingMessageForUppercase() {
        Request request = new Request("uppercase", "req-4", objectMapper.createObjectNode());

        ValidationResult result = validator.validate(request);

        assertFalse(result.isValid());
        assertEquals("VALIDATION_ERROR", result.getErrorCode());
        assertEquals("Field 'payload.message' must be a non-empty string for type 'uppercase'.", result.getMessage());
    }

    @Test
    void acceptsPingWithObjectPayload() {
        Request request = new Request("ping", "req-5", objectMapper.createObjectNode());

        ValidationResult result = validator.validate(request);

        assertTrue(result.isValid());
    }
}
