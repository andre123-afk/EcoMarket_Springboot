package com.ecomarket.exception;

// S07: la petición es válida, pero choca con el estado actual de los datos (409).
// Ejemplos: stock insuficiente, pedido ya pagado, categoría con productos.
public class BusinessConflictException extends RuntimeException {
    public BusinessConflictException(String message) {
        super(message);
    }
}
