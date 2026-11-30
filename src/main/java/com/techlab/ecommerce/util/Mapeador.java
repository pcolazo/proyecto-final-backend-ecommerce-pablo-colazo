package com.techlab.ecommerce.util;

import com.techlab.ecommerce.dto.CarritoResponse;
import com.techlab.ecommerce.dto.CategoriaResponse;
import com.techlab.ecommerce.dto.ItemCarritoResponse;
import com.techlab.ecommerce.dto.LineaPedidoResponse;
import com.techlab.ecommerce.dto.PedidoResponse;
import com.techlab.ecommerce.dto.ProductoResponse;
import com.techlab.ecommerce.dto.UsuarioResponse;
import com.techlab.ecommerce.model.Carrito;
import com.techlab.ecommerce.model.Categoria;
import com.techlab.ecommerce.model.ItemCarrito;
import com.techlab.ecommerce.model.LineaPedido;
import com.techlab.ecommerce.model.Pedido;
import com.techlab.ecommerce.model.Producto;
import com.techlab.ecommerce.model.Usuario;
import java.util.List;

/** Convierte entidades en DTOs de respuesta. Se usa dentro de los servicios (con la sesion abierta). */
public final class Mapeador {

    private Mapeador() {
    }

    public static CategoriaResponse aDto(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }

    public static ProductoResponse aDto(Producto p) {
        return new ProductoResponse(p.getId(), p.getNombre(), p.getDescripcion(), p.getPrecio(),
                p.getStock(), p.getStockMinimo(), p.isStockBajo(), p.getImagenUrl(),
                p.getCategoria().getId(), p.getCategoria().getNombre());
    }

    public static UsuarioResponse aDto(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNombre(), u.getEmail(), u.getRol());
    }

    public static LineaPedidoResponse aDto(LineaPedido l) {
        return new LineaPedidoResponse(l.getProducto().getId(), l.getProducto().getNombre(),
                l.getCantidad(), l.getPrecioUnitario(), redondear(l.getSubtotal()));
    }

    public static PedidoResponse aDto(Pedido p) {
        List<LineaPedidoResponse> lineas = p.getLineas().stream().map(Mapeador::aDto).toList();
        return new PedidoResponse(p.getId(), p.getUsuario().getId(), p.getUsuario().getNombre(),
                p.getFecha(), p.getEstado(), p.getTotal(), lineas);
    }

    public static ItemCarritoResponse aDto(ItemCarrito i) {
        Producto p = i.getProducto();
        return new ItemCarritoResponse(p.getId(), p.getNombre(), p.getImagenUrl(), p.getPrecio(),
                i.getCantidad(), p.getStock(), redondear(p.getPrecio() * i.getCantidad()));
    }

    public static CarritoResponse aDto(Carrito c) {
        List<ItemCarritoResponse> items = c.getItems().stream().map(Mapeador::aDto).toList();
        double total = items.stream().mapToDouble(ItemCarritoResponse::subtotal).sum();
        int cantidad = items.stream().mapToInt(ItemCarritoResponse::cantidad).sum();
        return new CarritoResponse(c.getUsuario().getId(), items, cantidad, redondear(total));
    }

    private static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
