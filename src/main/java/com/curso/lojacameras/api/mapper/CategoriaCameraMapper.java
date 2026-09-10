package com.curso.lojacameras.api.mapper;

import com.curso.lojacameras.api.dto.CategoriaCameraResponse;
import com.curso.lojacameras.domain.CategoriaCamera;
import org.springframework.stereotype.Component;

@Component
public class CategoriaCameraMapper {

    public CategoriaCameraResponse toResponse(CategoriaCamera categoria) {
        return new CategoriaCameraResponse(
                categoria.getId(),
                categoria.getNome(),
                categoria.getStatus());
    }
}
