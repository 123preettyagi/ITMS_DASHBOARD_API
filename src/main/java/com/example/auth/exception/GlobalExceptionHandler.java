package com.example.auth.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.auth.service.ItmsAuthException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ItmsAuthException.class)
    public ResponseEntity<Map<String, Object>> handleItms(ItmsAuthException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", ex.getStatus().value());
        body.put("statusDesc", ex.getMessage());
        return ResponseEntity.status(ex.getStatus()).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleOther(Exception ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("statusCode", 500);
        body.put("statusDesc", "Unexpected error: " + ex.getMessage());
        return ResponseEntity.status(500).body(body);
    }
    
}