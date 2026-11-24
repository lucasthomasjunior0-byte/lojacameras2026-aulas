package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.Status;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Representação de uma categoria de câmera")
public record CategoriaCameraResponse(
        @Schema(description = "Identificador da categoria", example = "1")
        Long id,
        @Schema(description = "Nome da categoria", example = "Mirrorless")
        String nome,
        @Schema(description = "Situação da categoria", example = "ATIVO")
        Status status) {
}
