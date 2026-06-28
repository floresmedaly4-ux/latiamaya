package com.cibertec.latiamaya.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cibertec.latiamaya.model.Pedido;
import com.cibertec.latiamaya.repository.MenuOpcionRepository;
import com.cibertec.latiamaya.repository.ProductoRepository;
import com.cibertec.latiamaya.service.PedidoService;

@Controller
public class PublicController {

    private final ProductoRepository productoRepository;
    private final MenuOpcionRepository menuOpcionRepository;
    private final PedidoService pedidoService;

    public PublicController(ProductoRepository productoRepository,
                            MenuOpcionRepository menuOpcionRepository,
                            PedidoService pedidoService) {
        this.productoRepository = productoRepository;
        this.menuOpcionRepository = menuOpcionRepository;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/")
    public String carta(Model model) {
        model.addAttribute("productos", productoRepository.findByEstadoTrueAndStockGreaterThanOrderByNombreAsc(0));
        model.addAttribute("entradas", menuOpcionRepository.findByTipoAndEstadoTrueOrderByNombreAsc("ENTRADA"));
        model.addAttribute("segundos", menuOpcionRepository.findByTipoAndEstadoTrueOrderByNombreAsc("SEGUNDO"));
        model.addAttribute("bebidas", menuOpcionRepository.findByTipoAndEstadoTrueOrderByNombreAsc("BEBIDA"));
        return "publico/carta";
    }

    @PostMapping("/pedido")
    public String pedido(@RequestParam String nombre,
                         @RequestParam String telefono,
                         @RequestParam String direccion,
                         @RequestParam(required = false) String correo,
                         @RequestParam Integer idProducto,
                         @RequestParam Integer cantidad,
                         @RequestParam(required = false, defaultValue = "") String entrada,
                         @RequestParam(required = false, defaultValue = "") String segundo,
                         @RequestParam(required = false, defaultValue = "") String bebida,
                         @RequestParam(required = false, defaultValue = "COMPLETO") String modalidadMenu,
                         @RequestParam String metodoPago,
                         @RequestParam(required = false) MultipartFile comprobanteYape,
                         RedirectAttributes redirectAttributes) {

        try {
            String detalle =
                    detalleMenu(modalidadMenu, entrada, segundo, bebida);
            String comprobante =
                    guardarComprobante(comprobanteYape);

            Pedido pedido =
                    pedidoService.registrarPedidoCliente(
                            nombre, telefono, direccion, correo,
                            idProducto, cantidad, detalle, modalidadMenu, metodoPago, comprobante);

            return "redirect:/ticket/" + pedido.getIdPedido();

        } catch(Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/#pedido";
        }
    }

    @GetMapping("/ticket/{id}")
    public String ticket(@org.springframework.web.bind.annotation.PathVariable Integer id,
                         Model model) {
        model.addAttribute("pedido", pedidoService.buscarPorId(id));
        return "publico/ticket";
    }

    private String detalleMenu(String modalidadMenu,
                               String entrada,
                               String segundo,
                               String bebida) {
        if(entrada.isBlank() && segundo.isBlank() && bebida.isBlank()) {
            return "";
        }
        if("SOLO_SEGUNDO".equalsIgnoreCase(modalidadMenu)) {
            return "Solo segundo: " + segundo;
        }
        return "Entrada: " + entrada + " | Segundo: " + segundo + " | Bebida: " + bebida;
    }

    private String guardarComprobante(MultipartFile comprobanteYape) throws Exception {

        if(comprobanteYape == null || comprobanteYape.isEmpty()) {
            return "";
        }

        String original =
                comprobanteYape.getOriginalFilename() == null
                        ? "comprobante.jpg" : comprobanteYape.getOriginalFilename();
        String extension =
                original.contains(".")
                        ? original.substring(original.lastIndexOf('.'))
                        : ".jpg";
        String nombreArchivo =
                "yape-" + UUID.randomUUID() + extension;
        Path carpeta =
                Path.of("uploads", "yape");
        Files.createDirectories(carpeta);
        Path destino =
                carpeta.resolve(nombreArchivo);
        comprobanteYape.transferTo(destino);
        return destino.toString();
    }
}

