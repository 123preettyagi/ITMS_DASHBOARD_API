package com.example.auth.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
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
    
    
    @ExceptionHandler(ParivahanApiException.class)
    public ResponseEntity<Map<String, Object>> handleParivahan(ParivahanApiException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "PARIVAHAN_API_ERROR");
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex)
    {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", "VALIDATION_ERROR");
        body.put("message", message);
        return ResponseEntity.badRequest().body(body);
    }
    
    
}