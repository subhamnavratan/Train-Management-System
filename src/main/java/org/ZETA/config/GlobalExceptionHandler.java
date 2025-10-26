package org.ZETA.config; // Recommended package

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@ControllerAdvice // This annotation makes the class handle exceptions across all controllers
public class GlobalExceptionHandler {

    /**
     * Handles RuntimeExceptions, including application-defined and unexpected errors (like NullPointerException).
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleAllRuntimeErrors(RuntimeException ex) {
        System.err.println("500 INTERNAL SERVER ERROR: " + ex.getMessage());
        ex.printStackTrace(); // Always print the stack trace for debugging purposes

        // 1. Map known business-logic conflicts to 409 CONFLICT
        if (ex.getMessage().contains("Train ID already exists") || ex.getMessage().contains("User ID already taken")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }

        // 2. Map Not Found errors (which weren't caught specifically in the controller) to 404 NOT FOUND
        if (ex.getMessage().contains("User not found") || ex.getMessage().contains("Train not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }

        // 3. Generic catch-all for unexpected errors (NullPointerException, etc.)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "An unexpected internal error occurred. Please check server logs."));
    }
}