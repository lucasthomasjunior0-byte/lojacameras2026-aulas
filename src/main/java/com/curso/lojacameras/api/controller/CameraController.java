package com.curso.lojacameras.api.controller;

import com.curso.lojacameras.api.dto.CameraRequest;
import com.curso.lojacameras.api.dto.CameraResponse;
import com.curso.lojacameras.api.mapper.CameraMapper;
import com.curso.lojacameras.application.CameraService;
import com.curso.lojacameras.domain.Camera;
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
@RequestMapping("/api/cameras")
public class CameraController {

    private final CameraService service;
    private final CameraMapper mapper;

    public CameraController(CameraService service, CameraMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CameraResponse> cadastrar(
            @Valid @RequestBody CameraRequest request) {
        boolean jaExistia = service.existeSku(request.sku());
        Camera camera = mapper.toEntity(request);
        Camera cadastrada = service.cadastrar(
                camera,
                request.categoriaId(),
                request.fornecedorId());
        URI location = URI.create("/api/cameras/" + cadastrada.getId());
        CameraResponse body = mapper.toResponse(cadastrada);
        if (jaExistia) {
            return ResponseEntity.ok().location(location).body(body);
        }
        return ResponseEntity.created(location).body(body);
    }

    @GetMapping("/{id}")
    public CameraResponse buscarPorId(@PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @GetMapping
    public List<CameraResponse> listar() {
        return service.listar().stream().map(mapper::toResponse).toList();
    }
}
