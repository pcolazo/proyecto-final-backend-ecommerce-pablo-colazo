package com.techlab.ecommerce.dto;

public record LineaPedidoResponse(
        Long productoId,
        String producto,
        int cantidad,
        double precioUnitario,
        double subtotal) {
}
