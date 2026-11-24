package com.curso.lojacameras.application;

import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.domain.Status;
import com.curso.lojacameras.repository.CameraRepository;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class CategoriaCameraService {

    private final CategoriaCameraRepository repository;
    private final CameraRepository cameraRepository;

    public CategoriaCameraService(
            CategoriaCameraRepository repository,
            CameraRepository cameraRepository) {
        this.repository = repository;
        this.cameraRepository = cameraRepository;
    }

    @Transactional
    public CategoriaCamera cadastrar(String nome) {
        String nomeNormalizado = normalizarNome(nome);
        if (repository.existsByNomeIgnoreCase(nomeNormalizado)) {
            throw new RecursoDuplicadoException("Nome da categoria já cadastrado");
        }
        return repository.save(new CategoriaCamera(nomeNormalizado));
    }

    @Transactional
    public CategoriaCamera alterar(Long id, String nome) {
        String nomeNormalizado = normalizarNome(nome);
        if (repository.existsByNomeIgnoreCaseAndIdNot(nomeNormalizado, id)) {
            throw new RecursoDuplicadoException("Nome da categoria já cadastrado");
        }

        CategoriaCamera categoria = buscarEntidade(id);
        categoria.alterarNome(nomeNormalizado);
        return categoria;
    }

    @Transactional
    public CategoriaCamera alterarStatus(Long id, Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status é obrigatório");
        }
        CategoriaCamera categoria = buscarEntidade(id);
        if (status == Status.ATIVO) {
            categoria.ativar();
        } else {
            categoria.inativar();
        }
        return categoria;
    }

    @Transactional
    public void excluir(Long id) {
        CategoriaCamera categoria = buscarEntidade(id);
        if (cameraRepository.existsByCategoriaId(id)) {
            throw new RecursoEmUsoException(
                    "Categoria de câmera não pode ser excluída porque possui câmeras");
        }
        repository.delete(categoria);
        repository.flush();
    }

    @Transactional(readOnly = true)
    public CategoriaCamera buscarPorId(Long id) {
        return buscarEntidade(id);
    }

    @Transactional(readOnly = true)
    public List<CategoriaCamera> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<CategoriaCamera> pesquisar(
            String nome,
            Status status,
            Pageable pageable) {
        validarOrdenacao(pageable, Set.of("id", "nome", "status"));
        Specification<CategoriaCamera> filtros = (root, query, cb) -> cb.conjunction();

        if (nome != null && !nome.isBlank()) {
            String trecho = "%" + nome.trim().toLowerCase(Locale.ROOT) + "%";
            filtros = filtros.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("nome")), trecho));
        }
        if (status != null) {
            filtros = filtros.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }

        return repository.findAll(filtros, pageable);
    }

    private CategoriaCamera buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria de câmera não encontrada"));
    }

    private String normalizarNome(String nome) {
        return nome == null ? null : nome.trim();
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
