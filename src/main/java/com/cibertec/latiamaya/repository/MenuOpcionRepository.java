package com.cibertec.latiamaya.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.latiamaya.model.MenuOpcion;

public interface MenuOpcionRepository extends JpaRepository<MenuOpcion, Integer> {

    List<MenuOpcion> findByTipoAndEstadoTrueOrderByNombreAsc(String tipo);
}

