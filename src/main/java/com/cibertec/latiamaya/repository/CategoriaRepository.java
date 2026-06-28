package com.cibertec.latiamaya.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.cibertec.latiamaya.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {

    List<Categoria> findAllByOrderByNombreAsc();

    List<Categoria> findByEstadoTrueOrderByNombreAsc();
}

