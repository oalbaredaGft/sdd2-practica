package com.example.integrationtest.exception;

public class ForeignKeyNotFoundException extends RuntimeException {
    private final String errorCode;

    public ForeignKeyNotFoundException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { return errorCode; }
}
