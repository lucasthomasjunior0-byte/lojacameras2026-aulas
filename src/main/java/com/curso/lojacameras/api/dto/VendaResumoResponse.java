package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.StatusVenda;

import java.time.LocalDateTime;

public record VendaResumoResponse(Long id, Long clienteId, String clienteNome,
                                  Long vendedorId, String vendedorNome,
                                  LocalDateTime dataVenda, StatusVenda status) { }
