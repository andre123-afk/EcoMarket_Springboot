package com.ecomarket.exception;

// S07: excepción de Java para "no existe". No conoce códigos HTTP:
// el GlobalExceptionHandler la traduce a 404.
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
