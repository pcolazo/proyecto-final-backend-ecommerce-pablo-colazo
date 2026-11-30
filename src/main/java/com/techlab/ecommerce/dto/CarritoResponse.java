package com.techlab.ecommerce.dto;

import java.util.List;

public record CarritoResponse(
        Long usuarioId,
        List<ItemCarritoResponse> items,
        int cantidadItems,
        double total) {
}
