package com.cibertec.latiamaya.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cibertec.latiamaya.repository.ProductoRepository;
import com.cibertec.latiamaya.repository.UsuarioRepository;
import com.cibertec.latiamaya.service.PedidoService;

@Controller
@RequestMapping("/admin/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public PedidoController(PedidoService pedidoService,
                            UsuarioRepository usuarioRepository,
                            ProductoRepository productoRepository) {
        this.pedidoService = pedidoService;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pedidos", pedidoService.listar());
        model.addAttribute("clientes", usuarioRepository.findByRolAndEstadoTrueOrderByNombreAsc("CLIENTE"));
        model.addAttribute("productos", productoRepository.findByEstadoTrueAndStockGreaterThanOrderByNombreAsc(0));
        return "pedidos/index";
    }

    @PostMapping("/registrar")
    public String registrar(@RequestParam Integer idCliente,
                            @RequestParam Integer idProducto,
                            @RequestParam Integer cantidad,
                            RedirectAttributes redirectAttributes) {
        try {
            pedidoService.registrarPedido(idCliente, idProducto, cantidad);
            redirectAttributes.addFlashAttribute("mensaje", "Pedido registrado correctamente.");
        } catch(Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/pedidos";
    }

    @PostMapping("/estado")
    public String estado(@RequestParam Integer idPedido,
                         @RequestParam String estado) {
        pedidoService.actualizarEstado(idPedido, estado);
        return "redirect:/admin/pedidos";
    }
}

