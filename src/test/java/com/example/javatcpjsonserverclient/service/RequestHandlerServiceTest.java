package com.example.javatcpjsonserverclient.service;

import com.example.javatcpjsonserverclient.model.Response;
import com.example.javatcpjsonserverclient.parser.JsonMessageParser;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class RequestHandlerServiceTest {

    private final RequestHandlerService requestHandlerService = new RequestHandlerService();
    private final JsonMessageParser parser = new JsonMessageParser();

    @Test
    void returnsMalformedJsonErrorResponse() {
        Response response = requestHandlerService.handle("{\"type\":\"echo\"");

        assertEquals("error", response.getStatus());
        assertEquals("MALFORMED_JSON", response.getErrorCode());
        assertNull(response.getRequestId());
    }

    @Test
    void returnsMalformedJsonForBlankInput() {
        Response response = requestHandlerService.handle("   ");

        assertEquals("error", response.getStatus());
        assertEquals("MALFORMED_JSON", response.getErrorCode());
        assertEquals("Request body must not be null or blank.", response.getMessage());
    }

    @Test
    void generatesPingResponse() {
        String rawJson = """
                {"type":"ping","requestId":"req-3","payload":{}}
                """;

        Response response = requestHandlerService.handle(rawJson);

        assertEquals("success", response.getStatus());
        assertEquals("req-3", response.getRequestId());
        assertEquals("pong", response.getData().get("message").asText());
        assertNull(response.getErrorCode());
    }

    @Test
    void generatesUppercaseResponse() {
        String rawJson = """
                {"type":"uppercase","requestId":"req-4","payload":{"message":"hello world"}}
                """;

        Response response = requestHandlerService.handle(rawJson);

        assertEquals("success", response.getStatus());
        assertEquals("HELLO WORLD", response.getData().get("message").asText());
    }

    @Test
    void serializesResponseAsJson() {
        String rawJson = """
                {"type":"echo","requestId":"req-5","payload":{"message":"mirror"}}
                """;

        Response response = requestHandlerService.handle(rawJson);
        String json = parser.toJson(response);

        assertEquals(
                "{\"status\":\"success\",\"requestId\":\"req-5\",\"data\":{\"message\":\"mirror\"},\"errorCode\":null,\"message\":\"Request processed successfully.\"}",
                json
        );
    }

    @Test
    void returnsValidationErrorForInvalidPayloadStructure() {
        String rawJson = """
                {"type":"echo","requestId":"req-6","payload":"not-an-object"}
                """;

        Response response = requestHandlerService.handle(rawJson);

        assertEquals("error", response.getStatus());
        assertEquals("req-6", response.getRequestId());
        assertEquals("VALIDATION_ERROR", response.getErrorCode());
        assertEquals("Field 'payload' must be a JSON object.", response.getMessage());
    }

    @Test
    void returnsUnsupportedTypeErrorWithRequestId() {
        String rawJson = """
                {"type":"reverse","requestId":"req-7","payload":{}}
                """;

        Response response = requestHandlerService.handle(rawJson);

        assertEquals("error", response.getStatus());
        assertEquals("req-7", response.getRequestId());
        assertEquals("UNSUPPORTED_TYPE", response.getErrorCode());
    }

    @Test
    void returnsInternalErrorAndPreservesRequestId() {
        RequestHandlerService service = new RequestHandlerService(
                new JsonMessageParser(),
                new RequestValidator(),
                new RequestProcessor() {
                    @Override
                    public com.fasterxml.jackson.databind.JsonNode process(com.example.javatcpjsonserverclient.model.Request request) {
                        throw new RuntimeException("boom");
                    }
                },
                new ResponseFactory()
        );

        Response response = service.handle("""
                {"type":"ping","requestId":"req-8","payload":{}}
                """);

        assertEquals("error", response.getStatus());
        assertEquals("req-8", response.getRequestId());
        assertEquals("INTERNAL_ERROR", response.getErrorCode());
        assertEquals("Internal server error.", response.getMessage());
    }

    @Test
    void handlesConcurrentRequests() throws ExecutionException, InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(6);
        try {
            List<Callable<Response>> tasks = new ArrayList<>();
            for (int index = 0; index < 24; index++) {
                int requestNumber = index;
                tasks.add(() -> requestHandlerService.handle(
                        "{\"type\":\"uppercase\",\"requestId\":\"req-" + requestNumber
                                + "\",\"payload\":{\"message\":\"hello " + requestNumber + "\"}}"
                ));
            }

            List<Future<Response>> futures = executorService.invokeAll(tasks);
            for (int index = 0; index < futures.size(); index++) {
                Response response = futures.get(index).get();
                assertEquals("success", response.getStatus());
                assertEquals("req-" + index, response.getRequestId());
                assertNotNull(response.getData());
                assertEquals("HELLO " + index, response.getData().get("message").asText());
            }
        } finally {
            executorService.shutdownNow();
        }
    }
}
