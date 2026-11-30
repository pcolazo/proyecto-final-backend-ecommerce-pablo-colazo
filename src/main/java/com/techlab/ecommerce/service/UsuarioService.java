package com.techlab.ecommerce.service;

import com.techlab.ecommerce.dto.UsuarioRequest;
import com.techlab.ecommerce.dto.UsuarioResponse;
import com.techlab.ecommerce.exception.RecursoDuplicadoException;
import com.techlab.ecommerce.exception.RecursoNoEncontradoException;
import com.techlab.ecommerce.model.Rol;
import com.techlab.ecommerce.model.Usuario;
import com.techlab.ecommerce.repository.UsuarioRepository;
import com.techlab.ecommerce.util.Mapeador;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(Mapeador::aDto).toList();
    }

    public UsuarioResponse obtener(Long id) {
        return Mapeador.aDto(buscarEntidad(id));
    }

    public Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario", id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest req) {
        validarEmailLibre(req.email(), null);
        Rol rol = req.rol() != null ? req.rol() : Rol.CLIENTE;
        Usuario usuario = new Usuario(req.nombre().trim(), req.email().trim(), rol);
        return Mapeador.aDto(usuarioRepository.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest req) {
        Usuario usuario = buscarEntidad(id);
        validarEmailLibre(req.email(), id);
        usuario.setNombre(req.nombre().trim());
        usuario.setEmail(req.email().trim());
        if (req.rol() != null) {
            usuario.setRol(req.rol());
        }
        return Mapeador.aDto(usuarioRepository.save(usuario));
    }

    private void validarEmailLibre(String email, Long idActual) {
        usuarioRepository.findByEmailIgnoreCase(email.trim()).ifPresent(existente -> {
            if (idActual == null || !existente.getId().equals(idActual)) {
                throw new RecursoDuplicadoException("Ya existe un usuario con el email '" + existente.getEmail() + "'");
            }
        });
    }
}
