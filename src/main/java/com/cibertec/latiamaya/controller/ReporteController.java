package com.cibertec.latiamaya.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletResponse;
import com.cibertec.latiamaya.service.DashboardService;
import com.cibertec.latiamaya.service.ReporteService;

@Controller
@RequestMapping("/admin/reportes")
public class ReporteController {

    private final DashboardService dashboardService;
    private final ReporteService reporteService;

    public ReporteController(DashboardService dashboardService,
                             ReporteService reporteService) {
        this.dashboardService = dashboardService;
        this.reporteService = reporteService;
    }

    @GetMapping
    public String reportes(Model model) {
        model.addAttribute("resumen", dashboardService.obtenerResumen());
        model.addAttribute("ventasPorEstado", reporteService.ventasPorEstado());
        model.addAttribute("productosMasVendidos", reporteService.productosMasVendidos());
        model.addAttribute("ventasPorCliente", reporteService.ventasPorCliente());
        return "reportes/index";
    }

    @GetMapping("/csv")
    public void csv(HttpServletResponse response) throws IOException {

        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=reportes-latiamaya.csv");

        try (PrintWriter out = response.getWriter()) {
            out.println("Reporte,Nombre,Cantidad,Total");
            imprimir(out, "Ventas por estado", reporteService.ventasPorEstado());
            imprimir(out, "Productos mas vendidos", reporteService.productosMasVendidos());
            imprimir(out, "Ventas por cliente", reporteService.ventasPorCliente());
        }
    }

    private void imprimir(PrintWriter out,
                          String nombreReporte,
                          List<Object[]> filas) {
        for(Object[] fila : filas) {
            out.printf("%s,%s,%s,%s%n",
                    limpiar(nombreReporte),
                    limpiar(String.valueOf(fila[0])),
                    fila[1],
                    fila[2]);
        }
    }

    private String limpiar(String valor) {
        if(valor == null) {
            return "";
        }
        String limpio = valor.replace("\"", "\"\"");
        if(limpio.contains(",") || limpio.contains("\"") || limpio.contains("\n")) {
            return "\"" + limpio + "\"";
        }
        return limpio;
    }
}

