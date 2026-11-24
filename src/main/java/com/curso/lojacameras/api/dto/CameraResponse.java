package com.curso.lojacameras.api.dto;

import com.curso.lojacameras.domain.Status;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Representação completa de uma câmera")
public record CameraResponse(
        @Schema(description = "Identificador da câmera", example = "1")
        Long id,
        @Schema(description = "SKU único da câmera", example = "CAM-SONY-A7IV")
        String sku,
        @Schema(description = "Descrição comercial", example = "Sony Alpha A7 IV")
        String descricao,
        @Schema(description = "Saldo atual", example = "10.000")
        BigDecimal saldoEstoque,
        @Schema(description = "Preço atual por unidade", example = "12990.00")
        BigDecimal valorUnitario,
        @Schema(description = "Limite usado para indicar reposição", example = "3.000")
        BigDecimal estoqueMinimo,
        @Schema(description = "Saldo multiplicado pelo valor unitário", example = "129900.00")
        BigDecimal valorEstoque,
        @Schema(description = "Data de entrada da câmera no cadastro", example = "2026-09-29")
        LocalDate dataCadastro,
        @Schema(description = "Situação da câmera", example = "ATIVO")
        Status status,
        @Schema(description = "Identificador da categoria", example = "1")
        Long categoriaId,
        @Schema(description = "Nome da categoria", example = "Mirrorless")
        String categoriaNome,
        @Schema(description = "Identificador do fornecedor, quando associado", example = "1",
                nullable = true)
        Long fornecedorId,
        @Schema(description = "Razão social do fornecedor, quando associado",
                example = "Sony Brasil Ltda", nullable = true)
        String fornecedorRazaoSocial) {
}
