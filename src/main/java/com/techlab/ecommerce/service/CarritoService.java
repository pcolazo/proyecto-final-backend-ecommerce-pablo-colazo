package com.techlab.ecommerce.service;

import com.techlab.ecommerce.dto.CarritoResponse;
import com.techlab.ecommerce.dto.ItemRequest;
import com.techlab.ecommerce.exception.RecursoNoEncontradoException;
import com.techlab.ecommerce.exception.StockInsuficienteException;
import com.techlab.ecommerce.model.Carrito;
import com.techlab.ecommerce.model.ItemCarrito;
import com.techlab.ecommerce.model.Producto;
import com.techlab.ecommerce.repository.CarritoRepository;
import com.techlab.ecommerce.util.Mapeador;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carrito de compras de cada usuario: agregar, actualizar cantidad, quitar y vaciar. */
@Service
@Transactional
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;

    @Autowired
    public CarritoService(CarritoRepository carritoRepository, UsuarioService usuarioService,
                          ProductoService productoService) {
        this.carritoRepository = carritoRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
    }

    public CarritoResponse obtener(Long usuarioId) {
        return Mapeador.aDto(obtenerOCrear(usuarioId));
    }

    /** Suma la cantidad al item si el producto ya estaba en el carrito. */
    public CarritoResponse agregar(Long usuarioId, ItemRequest req) {
        Carrito carrito = obtenerOCrear(usuarioId);
        Producto producto = productoService.buscarEntidad(req.productoId());
        ItemCarrito item = carrito.buscarItem(producto.getId());
        int nuevaCantidad = (item == null ? 0 : item.getCantidad()) + req.cantidad();
        validarStock(producto, nuevaCantidad);
        if (item == null) {
            carrito.agregarItem(new ItemCarrito(producto, nuevaCantidad));
        } else {
            item.setCantidad(nuevaCantidad);
        }
        return Mapeador.aDto(carritoRepository.save(carrito));
    }

    /** Reemplaza la cantidad de un producto que ya esta en el carrito. */
    public CarritoResponse actualizarCantidad(Long usuarioId, Long productoId, int cantidad) {
        Carrito carrito = obtenerOCrear(usuarioId);
        ItemCarrito item = carrito.buscarItem(productoId);
        if (item == null) {
            throw new RecursoNoEncontradoException("El producto " + productoId + " no esta en el carrito");
        }
        validarStock(item.getProducto(), cantidad);
        item.setCantidad(cantidad);
        return Mapeador.aDto(carritoRepository.save(carrito));
    }

    public CarritoResponse quitar(Long usuarioId, Long productoId) {
        Carrito carrito = obtenerOCrear(usuarioId);
        if (!carrito.quitarItem(productoId)) {
            throw new RecursoNoEncontradoException("El producto " + productoId + " no esta en el carrito");
        }
        return Mapeador.aDto(carritoRepository.save(carrito));
    }

    public CarritoResponse vaciar(Long usuarioId) {
        Carrito carrito = obtenerOCrear(usuarioId);
        carrito.vaciar();
        return Mapeador.aDto(carritoRepository.save(carrito));
    }

    private Carrito obtenerOCrear(Long usuarioId) {
        return carritoRepository.findByUsuarioId(usuarioId).orElseGet(
                () -> carritoRepository.save(new Carrito(usuarioService.buscarEntidad(usuarioId))));
    }

    private void validarStock(Producto producto, int cantidad) {
        if (cantidad > producto.getStock()) {
            throw new StockInsuficienteException(producto.getNombre(), producto.getStock(), cantidad);
        }
    }
}
