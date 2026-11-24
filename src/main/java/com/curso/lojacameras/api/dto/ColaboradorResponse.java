package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.FuncaoColaborador;
import com.curso.lojacameras.domain.Status;

import java.time.LocalDate;

public record ColaboradorResponse(Long id, Long pessoaId, String nome, String email,
                                  String cpf, Status status, String matricula,
                                  FuncaoColaborador funcao, LocalDate dataAdmissao) { }
