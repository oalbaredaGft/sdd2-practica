package com.example.integrationtest.exception;

import com.example.integrationtest.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Comparator;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final List<String> FIELD_DECLARATION_ORDER = List.of("username", "password");

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();

        FieldError first = fieldErrors.stream()
            .min(Comparator.comparingInt(fe -> declarationIndex(fe.getField())))
            .orElse(null);

        if (first == null) {
            return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("VALIDATION_ERROR", "Invalid request"));
        }

        String safeField = sanitize(first.getField());
        String defaultMsg = first.getDefaultMessage();
        String message = (defaultMsg != null && !defaultMsg.isBlank())
            ? sanitize(defaultMsg)
            : safeField + " is invalid";

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(new ErrorResponse("VALIDATION_ERROR", message));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(new ErrorResponse("NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(DuplicateNameException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateNameException ex) {
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(new ErrorResponse(ex.getErrorCode(), ex.getMessage()));
    }

    @ExceptionHandler(ForeignKeyNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleForeignKeyNotFound(ForeignKeyNotFoundException ex) {
        return ResponseEntity
            .status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(new ErrorResponse(ex.getErrorCode(), ex.getMessage()));
    }

    private int declarationIndex(String fieldName) {
        int idx = FIELD_DECLARATION_ORDER.indexOf(fieldName);
        return idx >= 0 ? idx : Integer.MAX_VALUE;
    }

    // SECURITY CWE-117: strip CR/LF to prevent log injection
    private String sanitize(String value) {
        if (value == null) return "";
        return value.replace("\r", "").replace("\n", "");
    }
}

