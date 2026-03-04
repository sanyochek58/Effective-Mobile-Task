package com.example.authservice.exception;

public class AlreadyUserExistsException extends RuntimeException {
    public AlreadyUserExistsException(String message) {
        super(message);
    }
    public AlreadyUserExistsException(String message, Throwable cause) { super(message, cause); }
}
