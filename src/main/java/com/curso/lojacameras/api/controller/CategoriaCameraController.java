package com.curso.lojacameras.api.controller;

import com.curso.lojacameras.api.dto.CategoriaCameraRequest;
import com.curso.lojacameras.api.dto.CategoriaCameraResponse;
import com.curso.lojacameras.api.mapper.CategoriaCameraMapper;
import com.curso.lojacameras.application.CategoriaCameraService;
import com.curso.lojacameras.domain.CategoriaCamera;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categorias-cameras")
public class CategoriaCameraController {

    private final CategoriaCameraService service;
    private final CategoriaCameraMapper mapper;

    public CategoriaCameraController(CategoriaCameraService service, CategoriaCameraMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CategoriaCameraResponse> cadastrar(
            @Valid @RequestBody CategoriaCameraRequest request) {
        boolean jaExistia = service.buscarPorNome(request.nome()).isPresent();
        CategoriaCamera categoria = service.cadastrar(request.nome());
        URI location = URI.create("/api/categorias-cameras/" + categoria.getId());
        if (jaExistia) {
            return ResponseEntity.ok().location(location).body(mapper.toResponse(categoria));
        }
        return ResponseEntity.created(location).body(mapper.toResponse(categoria));
    }

    @GetMapping("/{id}")
    public CategoriaCameraResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public List<CategoriaCameraResponse> listar() {
        return service.listar().stream().map(mapper::toResponse).toList();
    }
}
