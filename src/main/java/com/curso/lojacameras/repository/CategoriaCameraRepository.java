package com.curso.lojacameras.repository;

import com.curso.lojacameras.domain.CategoriaCamera;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaCameraRepository extends JpaRepository<CategoriaCamera, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    Optional<CategoriaCamera> findByNomeIgnoreCase(String nome);
}
