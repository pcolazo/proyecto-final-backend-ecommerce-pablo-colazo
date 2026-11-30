package com.techlab.ecommerce.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** Carrito de compras persistente: uno por usuario. */
@Entity
@Table(name = "carritos")
public class Carrito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    @OneToMany(mappedBy = "carrito", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemCarrito> items = new ArrayList<>();

    protected Carrito() {
        // requerido por JPA
    }

    public Carrito(Usuario usuario) {
        this.usuario = usuario;
    }

    /** Devuelve el item de ese producto o null si no esta en el carrito. */
    public ItemCarrito buscarItem(Long productoId) {
        for (ItemCarrito item : items) {
            if (item.getProducto().getId().equals(productoId)) {
                return item;
            }
        }
        return null;
    }

    public void agregarItem(ItemCarrito item) {
        item.setCarrito(this);
        items.add(item);
    }

    public boolean quitarItem(Long productoId) {
        return items.removeIf(i -> i.getProducto().getId().equals(productoId));
    }

    public void vaciar() {
        items.clear();
    }

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public List<ItemCarrito> getItems() {
        return items;
    }
}
