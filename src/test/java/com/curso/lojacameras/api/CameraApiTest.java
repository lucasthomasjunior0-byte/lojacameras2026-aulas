package com.curso.lojacameras.api;

import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.domain.Fornecedor;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import com.curso.lojacameras.repository.FornecedorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class CameraApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaCameraRepository categoriaRepository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Test
    void deveCadastrarCameraERetornar201() throws Exception {
        CategoriaCamera categoria = categoriaRepository.save(new CategoriaCamera("Mirrorless"));
        Fornecedor fornecedor = fornecedorRepository.save(new Fornecedor(
                "Sony Brasil Ltda",
                "12345678000195"));

        String json = """
                {
                  "sku": "CAM-SONY-A7IV",
                  "descricao": "Sony Alpha A7 IV",
                  "saldoEstoque": 4.000,
                  "valorUnitario": 12990.00,
                  "estoqueMinimo": 1.000,
                  "categoriaId": %d,
                  "fornecedorId": %d
                }
                """.formatted(categoria.getId(), fornecedor.getId());

        mockMvc.perform(post("/api/cameras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.sku").value("CAM-SONY-A7IV"))
                .andExpect(jsonPath("$.categoriaNome").value("Mirrorless"))
                .andExpect(jsonPath("$.fornecedorRazaoSocial").value("Sony Brasil Ltda"));
    }

    @Test
    void deveRetornar409QuandoSkuJaExiste() throws Exception {
        CategoriaCamera categoria = categoriaRepository.save(new CategoriaCamera("DSLR"));
        String json = """
                {
                  "sku": "CAM-CANON-90D",
                  "descricao": "Canon EOS 90D",
                  "saldoEstoque": 6.000,
                  "valorUnitario": 7490.00,
                  "estoqueMinimo": 1.000,
                  "categoriaId": %d
                }
                """.formatted(categoria.getId());

        mockMvc.perform(post("/api/cameras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/cameras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("SKU já cadastrado"));
    }

    @Test
    void deveRetornar400ComErrosPorCampo() throws Exception {
        mockMvc.perform(post("/api/cameras")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Um ou mais campos são inválidos"))
                .andExpect(jsonPath("$.fields.sku").exists())
                .andExpect(jsonPath("$.fields.categoriaId").exists());
    }

    @Test
    void deveRetornar404ParaCameraInexistente() throws Exception {
        mockMvc.perform(get("/api/cameras/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Câmera não encontrada"))
                .andExpect(jsonPath("$.path").value("/api/cameras/" + Long.MAX_VALUE));
    }
}
