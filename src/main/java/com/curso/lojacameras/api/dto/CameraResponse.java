package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.Status;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CameraResponse(
        Long id,
        String sku,
        String descricao,
        BigDecimal saldoEstoque,
        BigDecimal valorUnitario,
        BigDecimal estoqueMinimo,
        BigDecimal valorEstoque,
        LocalDate dataCadastro,
        Status status,
        Long categoriaId,
        String categoriaNome,
        Long fornecedorId,
        String fornecedorRazaoSocial) {
}
