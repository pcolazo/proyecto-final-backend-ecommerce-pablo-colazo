package com.techlab.ecommerce.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Formato unico de error que recibe el frontend. */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> detalles) {
}
