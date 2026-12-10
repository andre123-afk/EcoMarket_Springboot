package com.ecomarket.exception;

// S07 (lab 2): un valor de entrada que no tiene sentido (precio máximo negativo, estado o método
// de pago desconocido). El GlobalExceptionHandler lo traduce a 400.
public class InvalidFilterException extends RuntimeException {
    public InvalidFilterException(String message) {
        super(message);
    }
}
