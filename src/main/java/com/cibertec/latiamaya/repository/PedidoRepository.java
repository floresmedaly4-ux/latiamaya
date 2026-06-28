package com.cibertec.latiamaya.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.cibertec.latiamaya.model.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findTop5ByOrderByFechaDesc();

    @Query("select coalesce(sum(p.total), 0) from Pedido p where p.estado <> 'Cancelado'")
    BigDecimal sumarVentasValidas();

    @Query("""
            select p.estado, count(p), coalesce(sum(p.total), 0)
            from Pedido p
            group by p.estado
            order by p.estado
            """)
    List<Object[]> ventasPorEstado();

    @Query("""
            select d.producto.nombre, sum(d.cantidad), coalesce(sum(d.subtotal), 0)
            from DetallePedido d
            group by d.producto.nombre
            order by sum(d.cantidad) desc, sum(d.subtotal) desc
            """)
    List<Object[]> productosMasVendidos();

    @Query("""
            select p.usuario.nombre, count(p), coalesce(sum(p.total), 0)
            from Pedido p
            where p.estado <> 'Cancelado'
            group by p.usuario.nombre
            order by sum(p.total) desc
            """)
    List<Object[]> ventasPorCliente();

    @Query("""
            select distinct p
            from Pedido p
            join fetch p.usuario u
            join fetch p.detalles d
            join fetch d.producto pr
            where (:estado = '' or p.estado = :estado)
              and (:cliente = '' or lower(u.nombre) like lower(concat('%', :cliente, '%')))
              and (:inicio is null or p.fecha >= :inicio)
              and (:fin is null or p.fecha <= :fin)
            order by p.fecha desc
            """)
    List<Pedido> consultarPedidos(@Param("estado") String estado,
                                  @Param("cliente") String cliente,
                                  @Param("inicio") LocalDateTime inicio,
                                  @Param("fin") LocalDateTime fin);
}

