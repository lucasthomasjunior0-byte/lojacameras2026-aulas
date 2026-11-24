package com.curso.lojacameras.api;

import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.domain.Fornecedor;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import com.curso.lojacameras.repository.FornecedorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class ListagemApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaCameraRepository categoriaRepository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Test
    void deveListarCategorias() throws Exception {
        categoriaRepository.save(new CategoriaCamera("Lista-Categoria-A"));
        categoriaRepository.save(new CategoriaCamera("Lista-Categoria-B"));

        mockMvc.perform(get("/api/categorias-cameras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[0].nome").exists())
                .andExpect(jsonPath("$.conteudo[1].nome").exists());
    }

    @Test
    void deveListarFornecedores() throws Exception {
        fornecedorRepository.save(new Fornecedor("Lista Fornecedor A", "12345678000195"));
        fornecedorRepository.save(new Fornecedor("Lista Fornecedor B", "11222333000181"));

        mockMvc.perform(get("/api/fornecedores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].razaoSocial").exists())
                .andExpect(jsonPath("$[1].cnpj").exists());
    }
}
