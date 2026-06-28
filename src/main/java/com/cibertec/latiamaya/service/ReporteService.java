package com.cibertec.latiamaya.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cibertec.latiamaya.repository.PedidoRepository;

@Service
public class ReporteService {

    private final PedidoRepository pedidoRepository;

    public ReporteService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    public List<Object[]> ventasPorEstado() {
        return pedidoRepository.ventasPorEstado();
    }

    public List<Object[]> productosMasVendidos() {
        return pedidoRepository.productosMasVendidos();
    }

    public List<Object[]> ventasPorCliente() {
        return pedidoRepository.ventasPorCliente();
    }
}

