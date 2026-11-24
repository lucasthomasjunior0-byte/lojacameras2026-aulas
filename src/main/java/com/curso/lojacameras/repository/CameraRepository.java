package com.curso.lojacameras.repository;

import com.curso.lojacameras.domain.Camera;
import com.curso.lojacameras.domain.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CameraRepository extends
        JpaRepository<Camera, Long>,
        JpaSpecificationExecutor<Camera> {

    Optional<Camera> findBySku(String sku);

    boolean existsBySku(String sku);

    List<Camera> findByCategoriaId(Long categoriaId);

    boolean existsByCategoriaId(Long categoriaId);

    List<Camera> findByStatus(Status status);

    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    @Query("select c from Camera c order by c.id")
    List<Camera> buscarTodosComRelacionamentos();

    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    @Query("select c from Camera c where c.id = :id")
    Optional<Camera> buscarPorIdComRelacionamentos(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = {"categoria", "fornecedor"})
    Page<Camera> findAll(Specification<Camera> specification, Pageable pageable);
}
