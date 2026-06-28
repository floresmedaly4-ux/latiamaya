package com.cibertec.latiamaya.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.cibertec.latiamaya.model.Categoria;
import com.cibertec.latiamaya.repository.CategoriaRepository;

@Controller
@RequestMapping("/admin/categorias")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaRepository.findAllByOrderByNombreAsc());
        model.addAttribute("categoria", new Categoria());
        return "categorias/index";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id,
                         Model model) {
        model.addAttribute("categorias", categoriaRepository.findAllByOrderByNombreAsc());
        model.addAttribute("categoria", categoriaRepository.findById(id).orElse(new Categoria()));
        return "categorias/index";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Categoria categoria) {
        categoriaRepository.save(categoria);
        return "redirect:/admin/categorias";
    }

    @GetMapping("/cambiar-estado/{id}")
    public String cambiarEstado(@PathVariable Integer id) {
        categoriaRepository.findById(id).ifPresent(categoria -> {
            categoria.setEstado(!Boolean.TRUE.equals(categoria.getEstado()));
            categoriaRepository.save(categoria);
        });
        return "redirect:/admin/categorias";
    }
}

