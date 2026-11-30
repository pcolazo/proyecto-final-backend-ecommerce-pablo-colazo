package com.techlab.ecommerce.dto;

import com.techlab.ecommerce.model.EstadoPedido;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(
        @NotNull(message = "El estado es obligatorio")
        EstadoPedido estado) {
}
