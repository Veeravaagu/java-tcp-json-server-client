package com.example.javatcpjsonserverclient.parser;

import com.example.javatcpjsonserverclient.model.Request;
import com.example.javatcpjsonserverclient.model.Response;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonMessageParserTest {

    private final JsonMessageParser parser = new JsonMessageParser();

    @Test
    void parsesValidRequest() {
        String rawJson = """
                {"type":"echo","requestId":"req-1","payload":{"message":"hello"}}
                """;

        Request request = parser.parseRequest(rawJson);

        assertEquals("echo", request.getType());
        assertEquals("req-1", request.getRequestId());
        assertEquals("hello", request.getPayload().get("message").asText());
    }

    @Test
    void throwsForMalformedJson() {
        String malformed = "{\"type\":\"echo\",\"requestId\":\"req-1\",\"payload\":";

        assertThrows(JsonParsingException.class, () -> parser.parseRequest(malformed));
    }

    @Test
    void throwsForNullRequestBody() {
        assertThrows(JsonParsingException.class, () -> parser.parseRequest(null));
    }

    @Test
    void throwsForBlankRequestBody() {
        assertThrows(JsonParsingException.class, () -> parser.parseRequest("   "));
    }

    @Test
    void parsesValidResponse() {
        String rawJson = """
                {"status":"success","requestId":"req-1","data":{"message":"pong"},"errorCode":null,"message":"ok"}
                """;

        Response response = parser.parseResponse(rawJson);

        assertEquals("success", response.getStatus());
        assertEquals("req-1", response.getRequestId());
        assertEquals("pong", response.getData().get("message").asText());
    }
}
