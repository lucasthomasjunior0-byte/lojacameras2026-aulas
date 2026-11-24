package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.Status;

import java.time.LocalDate;

public record PessoaResponse(Long id, String nome, String email, String cpf,
                             LocalDate dataCadastro, Status status) { }
