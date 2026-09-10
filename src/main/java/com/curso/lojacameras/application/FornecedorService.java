package com.curso.lojacameras.application;

import com.curso.lojacameras.domain.Fornecedor;
import com.curso.lojacameras.repository.FornecedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FornecedorService {

    private final FornecedorRepository repository;

    public FornecedorService(FornecedorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Fornecedor cadastrar(Fornecedor fornecedor) {
        return repository.findByCnpj(fornecedor.getCnpj())
                .orElseGet(() -> repository.save(fornecedor));
    }

    @Transactional(readOnly = true)
    public Fornecedor buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Fornecedor não encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Fornecedor> listar() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public boolean existeCnpj(String cnpj) {
        return repository.existsByCnpj(cnpj);
    }
}
