package com.curso.lojacameras.application;

import com.curso.lojacameras.domain.Camera;
import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.domain.Fornecedor;
import com.curso.lojacameras.domain.Status;
import com.curso.lojacameras.repository.CameraRepository;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import com.curso.lojacameras.repository.FornecedorRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class CameraService {

    private final CameraRepository cameraRepository;
    private final CategoriaCameraRepository categoriaRepository;
    private final FornecedorRepository fornecedorRepository;
    private final EntityManager entityManager;

    public CameraService(
            CameraRepository cameraRepository,
            CategoriaCameraRepository categoriaRepository,
            FornecedorRepository fornecedorRepository,
            EntityManager entityManager) {
        this.cameraRepository = cameraRepository;
        this.categoriaRepository = categoriaRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public Camera cadastrar(Camera camera, Long categoriaId, Long fornecedorId) {
        if (cameraRepository.existsBySku(camera.getSku())) {
            throw new RecursoDuplicadoException("SKU já cadastrado");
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
        return buscarEntidade(id);
    }

    @Transactional(readOnly = true)
    public List<Camera> listar() {
        return cameraRepository.buscarTodosComRelacionamentos();
    }

    @Transactional
    public Camera receberEstoque(Long id, BigDecimal quantidade) {
        Camera camera = buscarEntidade(id);
        entityManager.refresh(camera, LockModeType.PESSIMISTIC_WRITE);
        camera.receberEstoque(quantidade);
        return camera;
    }

    @Transactional
    public Camera retirarEstoque(Long id, BigDecimal quantidade) {
        Camera camera = buscarEntidade(id);
        entityManager.refresh(camera, LockModeType.PESSIMISTIC_WRITE);
        camera.retirarEstoque(quantidade);
        return camera;
    }

    @Transactional
    public Camera alterar(
            Long id,
            String descricao,
            BigDecimal valorUnitario,
            BigDecimal estoqueMinimo,
            Long categoriaId,
            Long fornecedorId) {
        Camera camera = buscarEntidade(id);
        CategoriaCamera categoria = buscarCategoria(categoriaId);
        Fornecedor fornecedor = fornecedorId == null
                ? null
                : buscarFornecedor(fornecedorId);

        camera.alterarDescricao(descricao);
        camera.alterarValorUnitario(valorUnitario);
        camera.alterarEstoqueMinimo(estoqueMinimo);
        camera.alterarCategoria(categoria);
        camera.alterarFornecedor(fornecedor);
        return camera;
    }

    @Transactional
    public Camera alterarStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status é obrigatório");
        }
        Camera camera = buscarEntidade(id);
        if (status == Status.ATIVO) {
            camera.ativar();
        } else {
            camera.inativar();
        }
        return camera;
    }

    @Transactional
    public void excluir(Long id) {
        Camera camera = buscarEntidade(id);
        cameraRepository.delete(camera);
        cameraRepository.flush();
    }

    @Transactional(readOnly = true)
    public Page<Camera> pesquisar(
            String descricao,
            Status status,
            Long categoriaId,
            Long fornecedorId,
            Boolean abaixoEstoqueMinimo,
            Pageable pageable) {
        validarOrdenacao(
                pageable,
                Set.of("id", "sku", "descricao", "saldoEstoque",
                        "valorUnitario", "estoqueMinimo", "dataCadastro", "status"));
        Specification<Camera> filtros = (root, query, cb) -> cb.conjunction();

        if (descricao != null && !descricao.isBlank()) {
            String trecho = "%" + descricao.trim().toLowerCase(Locale.ROOT) + "%";
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("descricao")), trecho));
        }
        if (status != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }
        if (categoriaId != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("categoria").get("id"), categoriaId));
        }
        if (fornecedorId != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("fornecedor").get("id"), fornecedorId));
        }
        if (Boolean.TRUE.equals(abaixoEstoqueMinimo)) {
            filtros = filtros.and((root, query, cb) ->
                    cb.lessThan(root.get("saldoEstoque"), root.get("estoqueMinimo")));
        }

        return cameraRepository.findAll(filtros, pageable);
    }

    private Camera buscarEntidade(Long id) {
        return cameraRepository.buscarPorIdComRelacionamentos(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Câmera não encontrada"));
    }

    private CategoriaCamera buscarCategoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria de câmera não encontrada"));
    }

    private Fornecedor buscarFornecedor(Long id) {
        return fornecedorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Fornecedor não encontrado"));
    }

    private void validarOrdenacao(Pageable pageable, Set<String> camposPermitidos) {
        pageable.getSort().forEach(ordem -> {
            if (!camposPermitidos.contains(ordem.getProperty())) {
                throw new IllegalArgumentException(
                        "Campo de ordenação inválido: " + ordem.getProperty());
            }
        });
    }
}
