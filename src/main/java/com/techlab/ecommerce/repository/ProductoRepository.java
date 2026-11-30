package com.techlab.ecommerce.repository;

import com.techlab.ecommerce.model.Producto;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByNombreIgnoreCase(String nombre);

    List<Producto> findByNombreContainingIgnoreCase(String nombre);

    List<Producto> findByCategoriaId(Long categoriaId);

    List<Producto> findByNombreContainingIgnoreCaseAndCategoriaId(String nombre, Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);

    /** Productos cuyo stock llego (o bajo) del minimo que tiene configurado cada uno. */
    @Query("SELECT p FROM Producto p WHERE p.stock <= p.stockMinimo ORDER BY p.stock ASC, p.nombre ASC")
    List<Producto> findConStockBajo();

    /** Productos con stock menor o igual al umbral indicado. */
    List<Producto> findByStockLessThanEqualOrderByStockAscNombreAsc(int umbral);
}
