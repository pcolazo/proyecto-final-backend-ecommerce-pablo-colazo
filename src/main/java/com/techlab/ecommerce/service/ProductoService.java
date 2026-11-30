package com.techlab.ecommerce.service;

import com.techlab.ecommerce.dto.ProductoRequest;
import com.techlab.ecommerce.dto.ProductoResponse;
import com.techlab.ecommerce.exception.ProductoNoEncontradoException;
import com.techlab.ecommerce.exception.RecursoDuplicadoException;
import com.techlab.ecommerce.exception.RecursoEnUsoException;
import com.techlab.ecommerce.model.Categoria;
import com.techlab.ecommerce.model.Producto;
import com.techlab.ecommerce.repository.ItemCarritoRepository;
import com.techlab.ecommerce.repository.LineaPedidoRepository;
import com.techlab.ecommerce.repository.ProductoRepository;
import com.techlab.ecommerce.util.Mapeador;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private static final int STOCK_MINIMO_POR_DEFECTO = 5;

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final LineaPedidoRepository lineaPedidoRepository;
    private final ItemCarritoRepository itemCarritoRepository;

    @Autowired
    public ProductoService(ProductoRepository productoRepository, CategoriaService categoriaService,
                           LineaPedidoRepository lineaPedidoRepository,
                           ItemCarritoRepository itemCarritoRepository) {
        this.productoRepository = productoRepository;
        this.categoriaService = categoriaService;
        this.lineaPedidoRepository = lineaPedidoRepository;
        this.itemCarritoRepository = itemCarritoRepository;
    }

    /** Lista todos los productos; permite filtrar por nombre (parcial) y/o categoria. */
    public List<ProductoResponse> listar(String nombre, Long categoriaId) {
        boolean conNombre = nombre != null && !nombre.isBlank();
        List<Producto> productos;
        if (conNombre && categoriaId != null) {
            productos = productoRepository.findByNombreContainingIgnoreCaseAndCategoriaId(nombre.trim(), categoriaId);
        } else if (conNombre) {
            productos = productoRepository.findByNombreContainingIgnoreCase(nombre.trim());
        } else if (categoriaId != null) {
            productos = productoRepository.findByCategoriaId(categoriaId);
        } else {
            productos = productoRepository.findAll();
        }
        return productos.stream().map(Mapeador::aDto).toList();
    }

    public ProductoResponse obtener(Long id) {
        return Mapeador.aDto(buscarEntidad(id));
    }

    /**
     * Alerta de stock bajo. Sin umbral usa el stock minimo de cada producto;
     * con umbral devuelve los que tengan stock menor o igual a ese valor.
     */
    public List<ProductoResponse> stockBajo(Integer umbral) {
        List<Producto> productos = (umbral == null)
                ? productoRepository.findConStockBajo()
                : productoRepository.findByStockLessThanEqualOrderByStockAscNombreAsc(umbral);
        return productos.stream().map(Mapeador::aDto).toList();
    }

    public Producto buscarEntidad(Long id) {
        return productoRepository.findById(id).orElseThrow(() -> new ProductoNoEncontradoException(id));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest req) {
        Categoria categoria = categoriaService.buscarEntidad(req.categoriaId());
        validarNombreLibre(req.nombre(), null);
        int minimo = req.stockMinimo() != null ? req.stockMinimo() : STOCK_MINIMO_POR_DEFECTO;
        Producto producto = new Producto(req.nombre().trim(), req.descripcion(), req.precio(), req.stock(),
                minimo, req.imagenUrl(), categoria);
        return Mapeador.aDto(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest req) {
        Producto producto = buscarEntidad(id);
        Categoria categoria = categoriaService.buscarEntidad(req.categoriaId());
        validarNombreLibre(req.nombre(), id);
        producto.setNombre(req.nombre().trim());
        producto.setDescripcion(req.descripcion());
        producto.setPrecio(req.precio());
        producto.setStock(req.stock());
        if (req.stockMinimo() != null) {
            producto.setStockMinimo(req.stockMinimo());
        }
        producto.setImagenUrl(req.imagenUrl());
        producto.setCategoria(categoria);
        return Mapeador.aDto(productoRepository.save(producto));
    }

    /** Ajuste administrativo del stock (valor absoluto, nunca negativo). */
    @Transactional
    public ProductoResponse actualizarStock(Long id, int stock) {
        Producto producto = buscarEntidad(id);
        producto.setStock(stock);
        return Mapeador.aDto(productoRepository.save(producto));
    }

    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarEntidad(id);
        if (lineaPedidoRepository.existsByProductoId(id)) {
            throw new RecursoEnUsoException(
                    "No se puede eliminar '" + producto.getNombre() + "' porque forma parte de pedidos existentes");
        }
        itemCarritoRepository.deleteByProductoId(id); // lo saca de los carritos que lo tengan
        productoRepository.delete(producto);
    }

    private void validarNombreLibre(String nombre, Long idActual) {
        productoRepository.findByNombreIgnoreCase(nombre.trim()).ifPresent(existente -> {
            if (idActual == null || !existente.getId().equals(idActual)) {
                throw new RecursoDuplicadoException("Ya existe un producto llamado '" + existente.getNombre() + "'");
            }
        });
    }
}
