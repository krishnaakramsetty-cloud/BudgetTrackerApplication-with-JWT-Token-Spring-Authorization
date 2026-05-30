package com.budget.application.Exceptions;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Uniquely handles missing data entities across the service layer
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    // 2. Uniquely handles enum parsing issues or bad client input payloads
    @ExceptionHandler(InvalidTransactionTypeException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(InvalidTransactionTypeException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage());
    }

    // 3. SINGLE, COMBINED SECURITY EXCEPTION HANDLER (Resolves all security ambiguities)
    @ExceptionHandler({
        UsernameNotFoundException.class,
        BadCredentialsException.class,
        InternalAuthenticationServiceException.class
    })
    public ResponseEntity<Map<String, Object>> handleAuthenticationFailures(Exception ex) {
        // Obfuscates structural messages for infrastructure security
        return buildErrorResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", "Authentication Failed: Invalid username or password credentials.");
    }

    // Reusable, unified response layout utility method
    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String errorLabel, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", status.value());
        body.put("error", errorLabel);
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}