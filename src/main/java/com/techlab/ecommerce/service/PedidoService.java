package com.techlab.ecommerce.service;

import com.techlab.ecommerce.dto.ItemRequest;
import com.techlab.ecommerce.dto.PedidoRequest;
import com.techlab.ecommerce.dto.PedidoResponse;
import com.techlab.ecommerce.exception.OperacionInvalidaException;
import com.techlab.ecommerce.exception.RecursoNoEncontradoException;
import com.techlab.ecommerce.exception.StockInsuficienteException;
import com.techlab.ecommerce.model.Carrito;
import com.techlab.ecommerce.model.EstadoPedido;
import com.techlab.ecommerce.model.ItemCarrito;
import com.techlab.ecommerce.model.LineaPedido;
import com.techlab.ecommerce.model.Pedido;
import com.techlab.ecommerce.model.Producto;
import com.techlab.ecommerce.model.Usuario;
import com.techlab.ecommerce.repository.CarritoRepository;
import com.techlab.ecommerce.repository.PedidoRepository;
import com.techlab.ecommerce.util.Mapeador;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pedidos: al crearlos se valida y descuenta el stock en la misma transaccion y quedan en estado
 * PENDIENTE. Si algun producto no alcanza, se lanza StockInsuficienteException (HTTP 400) y no se
 * modifica nada. Al cancelar un pedido el stock se devuelve.
 */
@Service
@Transactional(readOnly = true)
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarritoRepository carritoRepository;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;

    @Autowired
    public PedidoService(PedidoRepository pedidoRepository, CarritoRepository carritoRepository,
                         UsuarioService usuarioService, ProductoService productoService) {
        this.pedidoRepository = pedidoRepository;
        this.carritoRepository = carritoRepository;
        this.usuarioService = usuarioService;
        this.productoService = productoService;
    }

    @Transactional
    public PedidoResponse crear(PedidoRequest req) {
        Usuario usuario = usuarioService.buscarEntidad(req.usuarioId());
        Pedido pedido = armarPedido(usuario, req.items());
        return Mapeador.aDto(pedido);
    }

    /** Convierte el carrito del usuario en un pedido y lo vacia. */
    @Transactional
    public PedidoResponse crearDesdeCarrito(Long usuarioId) {
        Usuario usuario = usuarioService.buscarEntidad(usuarioId);
        Carrito carrito = carritoRepository.findByUsuarioId(usuarioId).orElse(null);
        if (carrito == null || carrito.getItems().isEmpty()) {
            throw new OperacionInvalidaException("El carrito esta vacio: agrega productos antes de realizar el pedido");
        }
        List<ItemRequest> items = new ArrayList<>();
        for (ItemCarrito item : carrito.getItems()) {
            items.add(new ItemRequest(item.getProducto().getId(), item.getCantidad()));
        }
        Pedido pedido = armarPedido(usuario, items);
        carrito.vaciar();
        carritoRepository.save(carrito);
        return Mapeador.aDto(pedido);
    }

    public List<PedidoResponse> listar(EstadoPedido estado) {
        List<Pedido> pedidos = (estado == null)
                ? pedidoRepository.findAllByOrderByFechaDesc()
                : pedidoRepository.findByEstadoOrderByFechaDesc(estado);
        return pedidos.stream().map(Mapeador::aDto).toList();
    }

    public PedidoResponse obtener(Long id) {
        return Mapeador.aDto(buscarEntidad(id));
    }

    /** Historial de pedidos de un usuario (mas recientes primero). */
    public List<PedidoResponse> historialDeUsuario(Long usuarioId) {
        usuarioService.buscarEntidad(usuarioId); // 404 si el usuario no existe
        return pedidoRepository.findByUsuarioIdOrderByFechaDesc(usuarioId).stream().map(Mapeador::aDto).toList();
    }

    @Transactional
    public PedidoResponse cambiarEstado(Long id, EstadoPedido nuevoEstado) {
        Pedido pedido = buscarEntidad(id);
        EstadoPedido actual = pedido.getEstado();
        if (!actual.puedePasarA(nuevoEstado)) {
            throw new OperacionInvalidaException(
                    "No se puede pasar un pedido de " + actual + " a " + nuevoEstado);
        }
        if (nuevoEstado == EstadoPedido.CANCELADO) {
            for (LineaPedido linea : pedido.getLineas()) {
                linea.getProducto().reponerStock(linea.getCantidad());
            }
        }
        pedido.setEstado(nuevoEstado);
        return Mapeador.aDto(pedidoRepository.save(pedido));
    }

    // ---- internos ----

    private Pedido buscarEntidad(Long id) {
        return pedidoRepository.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Pedido", id));
    }

    private Pedido armarPedido(Usuario usuario, List<ItemRequest> items) {
        // Si el mismo producto viene repetido se suman las cantidades.
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (ItemRequest item : items) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }
        // 1) Se resuelven los productos y se valida el stock de TODOS antes de tocar nada.
        Map<Producto, Integer> productos = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {
            Producto producto = productoService.buscarEntidad(entrada.getKey());
            if (entrada.getValue() > producto.getStock()) {
                throw new StockInsuficienteException(producto.getNombre(), producto.getStock(), entrada.getValue());
            }
            productos.put(producto, entrada.getValue());
        }
        // 2) Recien ahora se descuenta el stock y se arman las lineas.
        Pedido pedido = new Pedido(usuario);
        for (Map.Entry<Producto, Integer> entrada : productos.entrySet()) {
            entrada.getKey().descontarStock(entrada.getValue());
            pedido.agregarLinea(new LineaPedido(entrada.getKey(), entrada.getValue()));
        }
        pedido.recalcularTotal();
        return pedidoRepository.save(pedido);
    }
}
