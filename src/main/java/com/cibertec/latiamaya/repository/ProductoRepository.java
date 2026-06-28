package com.cibertec.latiamaya.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cibertec.latiamaya.model.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findAllByOrderByNombreAsc();

    List<Producto> findByEstadoTrueAndStockGreaterThanOrderByNombreAsc(Integer stock);

    long countByEstadoTrue();

    @Query("""
            select p
            from Producto p
            join fetch p.categoria c
            where p.stock <= :stockMaximo
              and (:categoria = '' or lower(c.nombre) like lower(concat('%', :categoria, '%')))
              and (:soloActivos = false or p.estado = true)
            order by p.stock asc, p.nombre asc
            """)
    List<Producto> consultarProductos(@Param("categoria") String categoria,
                                       @Param("stockMaximo") Integer stockMaximo,
                                       @Param("soloActivos") boolean soloActivos);
}

