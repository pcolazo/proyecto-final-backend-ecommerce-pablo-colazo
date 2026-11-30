package com.techlab.ecommerce.exception;

/** Se lanza cuando un producto no existe. Responde 404. */
public class ProductoNoEncontradoException extends RecursoNoEncontradoException {

    public ProductoNoEncontradoException(Long id) {
        super("Producto", id);
    }
}
