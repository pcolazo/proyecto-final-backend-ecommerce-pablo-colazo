package com.techlab.ecommerce.controller;

import com.techlab.ecommerce.dto.EstadoRequest;
import com.techlab.ecommerce.dto.PedidoRequest;
import com.techlab.ecommerce.dto.PedidoResponse;
import com.techlab.ecommerce.model.EstadoPedido;
import com.techlab.ecommerce.service.PedidoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    @Autowired
    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    /** Crea un pedido (estado PENDIENTE). Si falta stock responde 400 con un mensaje claro. */
    @PostMapping
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.crear(req));
    }

    /** GET /api/pedidos  o  GET /api/pedidos?estado=PENDIENTE (uso administrativo). */
    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) EstadoPedido estado) {
        return pedidoService.listar(estado);
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id) {
        return pedidoService.obtener(id);
    }

    /** PATCH /api/pedidos/3/estado   {"estado":"CONFIRMADO"} */
    @PatchMapping("/{id}/estado")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest req) {
        return pedidoService.cambiarEstado(id, req.estado());
    }
}
