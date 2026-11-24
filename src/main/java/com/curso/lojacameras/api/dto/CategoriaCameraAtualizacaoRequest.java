package com.curso.lojacameras.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Campos substituíveis de uma categoria de câmera")
public record CategoriaCameraAtualizacaoRequest(
        @Schema(description = "Novo nome único da categoria", example = "Câmeras mirrorless")
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 120, message = "Nome deve possuir no máximo 120 caracteres")
        String nome) {
}
