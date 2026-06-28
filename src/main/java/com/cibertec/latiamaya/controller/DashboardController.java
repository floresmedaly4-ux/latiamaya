package com.cibertec.latiamaya.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.cibertec.latiamaya.service.DashboardService;
import com.cibertec.latiamaya.service.PedidoService;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final PedidoService pedidoService;

    public DashboardController(DashboardService dashboardService,
                               PedidoService pedidoService) {
        this.dashboardService = dashboardService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("resumen", dashboardService.obtenerResumen());
        model.addAttribute("ultimosPedidos", pedidoService.ultimos());
        return "dashboard/index";
    }
}

