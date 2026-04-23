package com.example.javatcpjsonserverclient.service;

import com.example.javatcpjsonserverclient.model.Request;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Set;

public class RequestValidator {

    private static final Set<String> SUPPORTED_TYPES = Set.of("ping", "echo", "uppercase");

    public ValidationResult validate(Request request) {
        if (request == null) {
            return ValidationResult.invalid("VALIDATION_ERROR", "Request body is required.");
        }
        if (isBlank(request.getType())) {
            return ValidationResult.invalid("VALIDATION_ERROR", "Field 'type' is required.");
        }
        if (isBlank(request.getRequestId())) {
            return ValidationResult.invalid("VALIDATION_ERROR", "Field 'requestId' is required.");
        }
        if (request.getPayload() == null) {
            return ValidationResult.invalid("VALIDATION_ERROR", "Field 'payload' is required.");
        }
        if (!request.getPayload().isObject()) {
            return ValidationResult.invalid("VALIDATION_ERROR", "Field 'payload' must be a JSON object.");
        }
        if (!SUPPORTED_TYPES.contains(request.getType())) {
            return ValidationResult.invalid("UNSUPPORTED_TYPE", "Unsupported request type: " + request.getType());
        }
        if ("echo".equals(request.getType()) || "uppercase".equals(request.getType())) {
            JsonNode messageNode = request.getPayload().get("message");
            if (messageNode == null || !messageNode.isTextual() || messageNode.asText().isBlank()) {
                return ValidationResult.invalid(
                        "VALIDATION_ERROR",
                        "Field 'payload.message' must be a non-empty string for type '" + request.getType() + "'."
                );
            }
        }
        return ValidationResult.valid();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
