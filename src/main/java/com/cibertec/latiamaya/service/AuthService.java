package com.cibertec.latiamaya.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cibertec.latiamaya.model.Usuario;
import com.cibertec.latiamaya.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;

    public AuthService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Usuario> autenticar(String correo,
                                        String password) {

        if(correo == null || password == null) {
            return Optional.empty();
        }

        return usuarioRepository.findByCorreoAndEstadoTrue(correo.trim())
                .filter(usuario -> usuario.getPassword().equals(password.trim()))
                .filter(usuario -> tieneRol(usuario, "ADMINISTRADOR", "ADMIN", "VENDEDOR", "ALMACEN"));
    }

    public boolean tieneRol(Usuario usuario,
                            String... roles) {

        if(usuario == null || usuario.getRol() == null) {
            return false;
        }

        String rolUsuario = normalizar(usuario.getRol());

        for(String rol : roles) {
            if(rolUsuario.equals(normalizar(rol))) {
                return true;
            }
        }

        return false;
    }

    public String normalizar(String rol) {

        if(rol == null) {
            return "";
        }

        return rol.trim()
                .replace(" ", "_")
                .toUpperCase(Locale.ROOT);
    }
}

