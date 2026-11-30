package com.techlab.ecommerce.repository;

import com.techlab.ecommerce.model.EstadoPedido;
import com.techlab.ecommerce.model.Pedido;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findAllByOrderByFechaDesc();

    List<Pedido> findByEstadoOrderByFechaDesc(EstadoPedido estado);

    List<Pedido> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
}
