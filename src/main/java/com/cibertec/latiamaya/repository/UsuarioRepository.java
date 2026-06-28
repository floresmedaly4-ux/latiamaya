package com.cibertec.latiamaya.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.latiamaya.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreoAndEstadoTrue(String correo);

    Optional<Usuario> findFirstByTelefonoOrCorreo(String telefono, String correo);

    List<Usuario> findByRolAndEstadoTrueOrderByNombreAsc(String rol);

    long countByRolAndEstadoTrue(String rol);
}

