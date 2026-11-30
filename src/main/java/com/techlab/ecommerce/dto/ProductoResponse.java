package com.techlab.ecommerce.dto;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        double precio,
        int stock,
        int stockMinimo,
        boolean stockBajo,
        String imagenUrl,
        Long categoriaId,
        String categoria) {
}
