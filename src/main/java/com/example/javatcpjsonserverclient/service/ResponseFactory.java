package com.example.javatcpjsonserverclient.service;

import com.example.javatcpjsonserverclient.model.Response;
import com.fasterxml.jackson.databind.JsonNode;

public class ResponseFactory {

    public Response success(String requestId, JsonNode data, String message) {
        return new Response("success", requestId, data, null, message);
    }

    public Response error(String requestId, String errorCode, String message) {
        return new Response("error", requestId, null, errorCode, message);
    }
}
