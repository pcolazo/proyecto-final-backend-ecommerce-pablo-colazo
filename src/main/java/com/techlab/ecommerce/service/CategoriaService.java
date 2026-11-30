package com.techlab.ecommerce.service;

import com.techlab.ecommerce.dto.CategoriaRequest;
import com.techlab.ecommerce.dto.CategoriaResponse;
import com.techlab.ecommerce.exception.RecursoDuplicadoException;
import com.techlab.ecommerce.exception.RecursoEnUsoException;
import com.techlab.ecommerce.exception.RecursoNoEncontradoException;
import com.techlab.ecommerce.model.Categoria;
import com.techlab.ecommerce.repository.CategoriaRepository;
import com.techlab.ecommerce.repository.ProductoRepository;
import com.techlab.ecommerce.util.Mapeador;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    @Autowired
    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<CategoriaResponse> listar() {
        return categoriaRepository.findAll().stream().map(Mapeador::aDto).toList();
    }

    public CategoriaResponse obtener(Long id) {
        return Mapeador.aDto(buscarEntidad(id));
    }

    /** Usado por otros servicios para obtener la entidad (404 si no existe). */
    public Categoria buscarEntidad(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoria", id));
    }

    @Transactional
    public CategoriaResponse crear(CategoriaRequest req) {
        validarNombreLibre(req.nombre(), null);
        Categoria categoria = new Categoria(req.nombre().trim(), req.descripcion());
        return Mapeador.aDto(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse actualizar(Long id, CategoriaRequest req) {
        Categoria categoria = buscarEntidad(id);
        validarNombreLibre(req.nombre(), id);
        categoria.setNombre(req.nombre().trim());
        categoria.setDescripcion(req.descripcion());
        return Mapeador.aDto(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminar(Long id) {
        Categoria categoria = buscarEntidad(id);
        if (productoRepository.existsByCategoriaId(id)) {
            throw new RecursoEnUsoException(
                    "No se puede eliminar la categoria '" + categoria.getNombre() + "' porque tiene productos asociados");
        }
        categoriaRepository.delete(categoria);
    }

    private void validarNombreLibre(String nombre, Long idActual) {
        categoriaRepository.findByNombreIgnoreCase(nombre.trim()).ifPresent(existente -> {
            if (idActual == null || !existente.getId().equals(idActual)) {
                throw new RecursoDuplicadoException("Ya existe una categoria llamada '" + existente.getNombre() + "'");
            }
        });
    }
}
