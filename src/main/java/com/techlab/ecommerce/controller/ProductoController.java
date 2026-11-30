package com.techlab.ecommerce.controller;

import com.techlab.ecommerce.dto.ProductoRequest;
import com.techlab.ecommerce.dto.ProductoResponse;
import com.techlab.ecommerce.dto.StockRequest;
import com.techlab.ecommerce.service.ProductoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    @Autowired
    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    /** GET /api/productos?nombre=react&categoriaId=2 (ambos filtros son opcionales). */
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) String nombre,
                                         @RequestParam(required = false) Long categoriaId) {
        return productoService.listar(nombre, categoriaId);
    }

    /** Alerta de stock bajo. GET /api/productos/stock-bajo  o  /api/productos/stock-bajo?umbral=10 */
    @GetMapping("/stock-bajo")
    public List<ProductoResponse> stockBajo(@RequestParam(required = false) Integer umbral) {
        return productoService.stockBajo(umbral);
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtener(id);
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(req));
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return productoService.actualizar(id, req);
    }

    @PatchMapping("/{id}/stock")
    public ProductoResponse actualizarStock(@PathVariable Long id, @Valid @RequestBody StockRequest req) {
        return productoService.actualizarStock(id, req.stock());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
