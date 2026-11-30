package com.techlab.ecommerce.dto;

import com.techlab.ecommerce.model.EstadoPedido;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long usuarioId,
        String usuario,
        LocalDateTime fecha,
        EstadoPedido estado,
        double total,
        List<LineaPedidoResponse> lineas) {
}
