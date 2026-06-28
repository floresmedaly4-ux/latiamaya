package com.cibertec.latiamaya.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.cibertec.latiamaya.model.ResumenDashboard;
import com.cibertec.latiamaya.repository.PedidoRepository;
import com.cibertec.latiamaya.repository.ProductoRepository;
import com.cibertec.latiamaya.repository.UsuarioRepository;

@Service
public class DashboardService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public DashboardService(PedidoRepository pedidoRepository,
                            ProductoRepository productoRepository,
                            UsuarioRepository usuarioRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ResumenDashboard obtenerResumen() {

        BigDecimal totalVentas =
                pedidoRepository.sumarVentasValidas();

        return new ResumenDashboard(
                pedidoRepository.count(),
                usuarioRepository.countByRolAndEstadoTrue("CLIENTE"),
                productoRepository.countByEstadoTrue(),
                totalVentas);
    }
}

