package com.techlab.ecommerce.repository;

import com.techlab.ecommerce.model.ItemCarrito;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemCarritoRepository extends JpaRepository<ItemCarrito, Long> {

    /** Debe llamarse dentro de una transaccion. */
    void deleteByProductoId(Long productoId);
}
