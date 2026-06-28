package com.cibertec.latiamaya.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.cibertec.latiamaya.repository.CategoriaRepository;
import com.cibertec.latiamaya.repository.ProductoRepository;
import com.cibertec.latiamaya.service.PedidoService;

@Controller
@RequestMapping("/admin/consultas")
public class ConsultaController {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PedidoService pedidoService;

    public ConsultaController(CategoriaRepository categoriaRepository,
                              ProductoRepository productoRepository,
                              PedidoService pedidoService) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.pedidoService = pedidoService;
    }

    @GetMapping
    public String consultar(@RequestParam(defaultValue = "") String categoria,
                            @RequestParam(defaultValue = "9999") Integer stockMaximo,
                            @RequestParam(defaultValue = "true") boolean soloActivos,
                            @RequestParam(defaultValue = "") String estado,
                            @RequestParam(defaultValue = "") String cliente,
                            @RequestParam(defaultValue = "") String fechaInicio,
                            @RequestParam(defaultValue = "") String fechaFin,
                            Model model) {

        model.addAttribute("categorias", categoriaRepository.findByEstadoTrueOrderByNombreAsc());
        model.addAttribute("productosConsulta",
                productoRepository.consultarProductos(categoria, stockMaximo, soloActivos));
        model.addAttribute("pedidosConsulta",
                pedidoService.consultar(estado, cliente, fechaInicio, fechaFin));

        model.addAttribute("categoriaFiltro", categoria);
        model.addAttribute("stockMaximoFiltro", stockMaximo);
        model.addAttribute("soloActivosFiltro", soloActivos);
        model.addAttribute("estadoFiltro", estado);
        model.addAttribute("clienteFiltro", cliente);
        model.addAttribute("fechaInicioFiltro", fechaInicio);
        model.addAttribute("fechaFinFiltro", fechaFin);

        return "consultas/index";
    }
}

