package com.techlab.ecommerce.exception;

/** Regla de negocio incumplida (carrito vacio, cambio de estado no permitido...). Responde 400. */
public class OperacionInvalidaException extends RuntimeException {

    public OperacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
