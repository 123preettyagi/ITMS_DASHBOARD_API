package com.example.auth.exception;

public class ParivahanApiException extends RuntimeException
{
    public ParivahanApiException(String message) { super(message); }
    public ParivahanApiException(String message, Throwable cause) { super(message, cause); }
}