package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.Status;

public record CategoriaCameraResponse(
        Long id,
        String nome,
        Status status) {
}
