package com.example.javatcpjsonserverclient.service;

public class ValidationResult {

    private final boolean valid;
    private final String errorCode;
    private final String message;

    private ValidationResult(boolean valid, String errorCode, String message) {
        this.valid = valid;
        this.errorCode = errorCode;
        this.message = message;
    }

    public static ValidationResult valid() {
        return new ValidationResult(true, null, null);
    }

    public static ValidationResult invalid(String errorCode, String message) {
        return new ValidationResult(false, errorCode, message);
    }

    public boolean isValid() {
        return valid;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getMessage() {
        return message;
    }
}
