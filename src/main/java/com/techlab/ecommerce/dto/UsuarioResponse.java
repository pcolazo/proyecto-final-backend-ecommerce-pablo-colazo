package com.techlab.ecommerce.dto;

import com.techlab.ecommerce.model.Rol;

public record UsuarioResponse(Long id, String nombre, String email, Rol rol) {
}
