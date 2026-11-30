package com.techlab.ecommerce.dto;

public record ItemCarritoResponse(
        Long productoId,
        String producto,
        String imagenUrl,
        double precioUnitario,
        int cantidad,
        int stockDisponible,
        double subtotal) {
}
