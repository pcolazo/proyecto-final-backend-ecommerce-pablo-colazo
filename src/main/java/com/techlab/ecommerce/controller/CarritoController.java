package com.techlab.ecommerce.controller;

import com.techlab.ecommerce.dto.CantidadRequest;
import com.techlab.ecommerce.dto.CarritoResponse;
import com.techlab.ecommerce.dto.ItemRequest;
import com.techlab.ecommerce.dto.PedidoResponse;
import com.techlab.ecommerce.service.CarritoService;
import com.techlab.ecommerce.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios/{usuarioId}/carrito")
public class CarritoController {

    private final CarritoService carritoService;
    private final PedidoService pedidoService;

    @Autowired
    public CarritoController(CarritoService carritoService, PedidoService pedidoService) {
        this.carritoService = carritoService;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public CarritoResponse ver(@PathVariable Long usuarioId) {
        return carritoService.obtener(usuarioId);
    }

    @PostMapping("/items")
    public ResponseEntity<CarritoResponse> agregar(@PathVariable Long usuarioId,
                                                   @Valid @RequestBody ItemRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(carritoService.agregar(usuarioId, req));
    }

    @PutMapping("/items/{productoId}")
    public CarritoResponse actualizarCantidad(@PathVariable Long usuarioId, @PathVariable Long productoId,
                                              @Valid @RequestBody CantidadRequest req) {
        return carritoService.actualizarCantidad(usuarioId, productoId, req.cantidad());
    }

    @DeleteMapping("/items/{productoId}")
    public CarritoResponse quitar(@PathVariable Long usuarioId, @PathVariable Long productoId) {
        return carritoService.quitar(usuarioId, productoId);
    }

    @DeleteMapping
    public CarritoResponse vaciar(@PathVariable Long usuarioId) {
        return carritoService.vaciar(usuarioId);
    }

    /** Convierte el carrito en un pedido (estado PENDIENTE), descuenta stock y vacia el carrito. */
    @PostMapping("/checkout")
    public ResponseEntity<PedidoResponse> realizarPedido(@PathVariable Long usuarioId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crearDesdeCarrito(usuarioId));
    }
}
