package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.Status;

public record ClienteResponse(Long id, Long pessoaId, String nome, String email,
                              String cpf, String telefone, Status status) { }
