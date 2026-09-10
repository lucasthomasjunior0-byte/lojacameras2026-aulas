package com.curso.lojacameras.api.mapper;

import com.curso.lojacameras.api.dto.CameraRequest;
import com.curso.lojacameras.api.dto.CameraResponse;
import com.curso.lojacameras.domain.Camera;
import com.curso.lojacameras.domain.Fornecedor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class CameraMapper {

    public Camera toEntity(CameraRequest request) {
        return new Camera(
                request.sku(),
                request.descricao(),
                request.saldoEstoque(),
                request.valorUnitario(),
                request.estoqueMinimo(),
                LocalDate.now());
    }

    public CameraResponse toResponse(Camera camera) {
        Fornecedor fornecedor = camera.getFornecedor();

        return new CameraResponse(
                camera.getId(),
                camera.getSku(),
                camera.getDescricao(),
                camera.getSaldoEstoque(),
                camera.getValorUnitario(),
                camera.getEstoqueMinimo(),
                camera.calcularValorEstoque(),
                camera.getDataCadastro(),
                camera.getStatus(),
                camera.getCategoria().getId(),
                camera.getCategoria().getNome(),
                fornecedor == null ? null : fornecedor.getId(),
                fornecedor == null ? null : fornecedor.getRazaoSocial());
    }
}
