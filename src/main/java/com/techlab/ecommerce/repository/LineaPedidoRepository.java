package com.techlab.ecommerce.repository;

import com.techlab.ecommerce.model.LineaPedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LineaPedidoRepository extends JpaRepository<LineaPedido, Long> {

    boolean existsByProductoId(Long productoId);
}
