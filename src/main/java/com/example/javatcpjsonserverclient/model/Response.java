package com.example.javatcpjsonserverclient.model;

import com.fasterxml.jackson.databind.JsonNode;

public class Response {

    private String status;
    private String requestId;
    private JsonNode data;
    private String errorCode;
    private String message;

    public Response() {
    }

    public Response(String status, String requestId, JsonNode data, String errorCode, String message) {
        this.status = status;
        this.requestId = requestId;
        this.data = data;
        this.errorCode = errorCode;
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public JsonNode getData() {
        return data;
    }

    public void setData(JsonNode data) {
        this.data = data;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
