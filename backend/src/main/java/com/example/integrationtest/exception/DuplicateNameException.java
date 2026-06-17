package com.example.integrationtest.exception;

public class DuplicateNameException extends RuntimeException {
    private final String errorCode;

    public DuplicateNameException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() { return errorCode; }
}
