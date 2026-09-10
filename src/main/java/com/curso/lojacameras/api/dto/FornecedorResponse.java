package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.Status;

public record FornecedorResponse(
        Long id,
        String razaoSocial,
        String cnpj,
        Status status) {
}
