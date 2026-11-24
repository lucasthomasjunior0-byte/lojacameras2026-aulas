package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.PerfilAcesso;
import com.curso.lojacameras.domain.StatusContaAcesso;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

@Schema(description = "Conta autenticável; nunca contém senha ou hash")
public record ContaAcessoResponse(
        Long id,
        Long pessoaId,
        String nomePessoa,
        String login,
        StatusContaAcesso status,
        Set<PerfilAcesso> perfis) {
}
