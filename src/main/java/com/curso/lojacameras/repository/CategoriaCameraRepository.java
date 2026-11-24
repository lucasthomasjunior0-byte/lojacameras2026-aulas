package com.curso.lojacameras.repository;

import com.curso.lojacameras.domain.CategoriaCamera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface CategoriaCameraRepository extends
        JpaRepository<CategoriaCamera, Long>,
        JpaSpecificationExecutor<CategoriaCamera> {

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);

    Optional<CategoriaCamera> findByNomeIgnoreCase(String nome);
}
