package com.cibertec.latiamaya.model;

import java.math.BigDecimal;

public class ResumenDashboard {

    private long totalPedidos;
    private long totalClientes;
    private long totalProductos;
    private BigDecimal totalVentas = BigDecimal.ZERO;

    public ResumenDashboard(long totalPedidos,
                            long totalClientes,
                            long totalProductos,
                            BigDecimal totalVentas) {
        this.totalPedidos = totalPedidos;
        this.totalClientes = totalClientes;
        this.totalProductos = totalProductos;
        this.totalVentas = totalVentas == null ? BigDecimal.ZERO : totalVentas;
    }

    public long getTotalPedidos() {
        return totalPedidos;
    }

    public long getTotalClientes() {
        return totalClientes;
    }

    public long getTotalProductos() {
        return totalProductos;
    }

    public BigDecimal getTotalVentas() {
        return totalVentas;
    }
}

