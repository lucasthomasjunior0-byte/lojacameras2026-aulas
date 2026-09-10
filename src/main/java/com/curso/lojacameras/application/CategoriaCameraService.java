package com.curso.lojacameras.application;

import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaCameraService {

    private final CategoriaCameraRepository repository;

    public CategoriaCameraService(CategoriaCameraRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CategoriaCamera cadastrar(String nome) {
        return repository.findByNomeIgnoreCase(nome.trim())
                .orElseGet(() -> repository.save(new CategoriaCamera(nome)));
    }

    @Transactional(readOnly = true)
    public CategoriaCamera buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria de câmera não encontrada"));
    }

    @Transactional(readOnly = true)
    public List<CategoriaCamera> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<CategoriaCamera> buscarPorNome(String nome) {
        return repository.findByNomeIgnoreCase(nome.trim());
    }
}
