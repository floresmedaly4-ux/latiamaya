package com.cibertec.latiamaya.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.cibertec.latiamaya.model.MenuOpcion;
import com.cibertec.latiamaya.repository.MenuOpcionRepository;

@Controller
@RequestMapping("/admin/menu")
public class MenuController {

    private final MenuOpcionRepository menuOpcionRepository;

    public MenuController(MenuOpcionRepository menuOpcionRepository) {
        this.menuOpcionRepository = menuOpcionRepository;
    }

    @GetMapping
    public String listar(Model model) {
        preparar(model, new MenuOpcion());
        return "menu/index";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id,
                         Model model) {
        preparar(model, menuOpcionRepository.findById(id).orElse(new MenuOpcion()));
        return "menu/index";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute MenuOpcion opcion) {
        menuOpcionRepository.save(opcion);
        return "redirect:/admin/menu";
    }

    @GetMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Integer id) {
        menuOpcionRepository.findById(id).ifPresent(opcion -> {
            opcion.setEstado(false);
            menuOpcionRepository.save(opcion);
        });
        return "redirect:/admin/menu";
    }

    private void preparar(Model model,
                          MenuOpcion opcion) {
        model.addAttribute("opcion", opcion);
        model.addAttribute("entradas", menuOpcionRepository.findByTipoAndEstadoTrueOrderByNombreAsc("ENTRADA"));
        model.addAttribute("segundos", menuOpcionRepository.findByTipoAndEstadoTrueOrderByNombreAsc("SEGUNDO"));
        model.addAttribute("bebidas", menuOpcionRepository.findByTipoAndEstadoTrueOrderByNombreAsc("BEBIDA"));
    }
}
