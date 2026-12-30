package com.example.auth.service;

import org.springframework.http.HttpStatus;

public class ItmsAuthException extends RuntimeException 
{

    private final HttpStatus status;

    public ItmsAuthException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}