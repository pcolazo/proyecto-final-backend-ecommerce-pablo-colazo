package com.techlab.ecommerce.exception;

/** Se intenta crear algo que ya existe (nombre de producto, email de usuario...). Responde 409. */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
