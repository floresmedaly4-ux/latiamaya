package com.cibertec.latiamaya.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.cibertec.latiamaya.model.Usuario;
import com.cibertec.latiamaya.repository.UsuarioRepository;

@Controller
@RequestMapping("/admin/clientes")
public class ClienteController {

    private final UsuarioRepository usuarioRepository;

    public ClienteController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", usuarioRepository.findByRolAndEstadoTrueOrderByNombreAsc("CLIENTE"));
        model.addAttribute("cliente", nuevoCliente());
        return "clientes/index";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id,
                         Model model) {
        model.addAttribute("clientes", usuarioRepository.findByRolAndEstadoTrueOrderByNombreAsc("CLIENTE"));
        model.addAttribute("cliente", usuarioRepository.findById(id).orElse(nuevoCliente()));
        return "clientes/index";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Usuario cliente) {
        cliente.setRol("CLIENTE");
        cliente.setEstado(true);
        if(cliente.getPassword() == null || cliente.getPassword().isBlank()) {
            cliente.setPassword("123456");
        }
        usuarioRepository.save(cliente);
        return "redirect:/admin/clientes";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id) {
        usuarioRepository.findById(id).ifPresent(cliente -> {
            cliente.setEstado(false);
            usuarioRepository.save(cliente);
        });
        return "redirect:/admin/clientes";
    }

    private Usuario nuevoCliente() {
        Usuario cliente = new Usuario();
        cliente.setRol("CLIENTE");
        cliente.setEstado(true);
        cliente.setPassword("123456");
        return cliente;
    }
}

