package com.cibertec.latiamaya.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.cibertec.latiamaya.model.Producto;
import com.cibertec.latiamaya.repository.CategoriaRepository;
import com.cibertec.latiamaya.repository.ProductoRepository;

@Controller
@RequestMapping("/admin/productos")
public class ProductoController {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoController(ProductoRepository productoRepository,
                              CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public String listar(Model model) {
        prepararModelo(model, new Producto());
        return "productos/index";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id,
                         Model model) {
        prepararModelo(model, productoRepository.findById(id).orElse(new Producto()));
        return "productos/index";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Producto producto,
                          @RequestParam Integer idCategoria) {
        producto.setCategoria(categoriaRepository.findById(idCategoria).orElseThrow());
        productoRepository.save(producto);
        return "redirect:/admin/productos";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        productoRepository.findById(id).ifPresent(producto -> {
            producto.setEstado(false);
            productoRepository.save(producto);
        });
        return "redirect:/admin/productos";
    }

    private void prepararModelo(Model model,
                                Producto producto) {
        model.addAttribute("productos", productoRepository.findAllByOrderByNombreAsc());
        model.addAttribute("categorias", categoriaRepository.findByEstadoTrueOrderByNombreAsc());
        model.addAttribute("producto", producto);
    }
}

