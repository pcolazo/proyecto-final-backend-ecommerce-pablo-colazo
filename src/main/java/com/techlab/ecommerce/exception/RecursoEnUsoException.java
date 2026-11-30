package com.techlab.ecommerce.exception;

/** Se intenta eliminar algo que otros registros todavia referencian. Responde 409. */
public class RecursoEnUsoException extends RuntimeException {

    public RecursoEnUsoException(String mensaje) {
        super(mensaje);
    }
}
