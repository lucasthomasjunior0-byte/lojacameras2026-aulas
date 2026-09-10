package com.curso.lojacameras.application;

import com.curso.lojacameras.domain.Camera;
import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.domain.Fornecedor;
import com.curso.lojacameras.repository.CameraRepository;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import com.curso.lojacameras.repository.FornecedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CameraService {

    private final CameraRepository cameraRepository;
    private final CategoriaCameraRepository categoriaRepository;
    private final FornecedorRepository fornecedorRepository;

    public CameraService(
            CameraRepository cameraRepository,
            CategoriaCameraRepository categoriaRepository,
            FornecedorRepository fornecedorRepository) {
        this.cameraRepository = cameraRepository;
        this.categoriaRepository = categoriaRepository;
        this.fornecedorRepository = fornecedorRepository;
    }

    @Transactional
    public Camera cadastrar(Camera camera, Long categoriaId, Long fornecedorId) {
        var existente = cameraRepository.findBySku(camera.getSku());
        if (existente.isPresent()) {
            return cameraRepository.buscarPorIdComRelacionamentos(existente.get().getId())
                    .orElse(existente.get());
        }

        CategoriaCamera categoria = categoriaRepository.findById(categoriaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria de câmera não encontrada"));
        categoria.adicionarCamera(camera);

        if (fornecedorId != null) {
            Fornecedor fornecedor = fornecedorRepository.findById(fornecedorId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Fornecedor não encontrado"));
            camera.associarFornecedor(fornecedor);
        }

        return cameraRepository.save(camera);
    }

    @Transactional(readOnly = true)
    public Camera buscarPorId(Long id) {
        return cameraRepository.buscarPorIdComRelacionamentos(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Câmera não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<Camera> listar() {
        return cameraRepository.buscarTodosComRelacionamentos();
    }

    @Transactional
    public Camera receberEstoque(Long id, BigDecimal quantidade) {
        Camera camera = cameraRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Câmera não encontrada"));
        camera.receberEstoque(quantidade);
        return camera;
    }

    @Transactional(readOnly = true)
    public boolean existeSku(String sku) {
        return cameraRepository.existsBySku(sku);
    }
}
