package com.curso.lojacameras.api;

import com.curso.lojacameras.domain.Camera;
import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.repository.CameraRepository;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class CategoriaCameraApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaCameraRepository repository;

    @Autowired
    private CameraRepository cameraRepository;

    @Test
    void deveAlterarEInativarCategoria() throws Exception {
        CategoriaCamera categoria = repository.save(new CategoriaCamera("Categoria original"));

        mockMvc.perform(put("/api/categorias-cameras/{id}", categoria.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Categoria alterada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Categoria alterada"));

        mockMvc.perform(put("/api/categorias-cameras/{id}/status", categoria.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    @Test
    void deveBuscarCategoriaPorIdParaPreencherTelaDeAlteracao() throws Exception {
        CategoriaCamera categoria = repository.save(new CategoriaCamera("Categoria para alteração"));

        mockMvc.perform(get("/api/categorias-cameras/{id}", categoria.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(categoria.getId()))
                .andExpect(jsonPath("$.nome").value("Categoria para alteração"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void devePesquisarCategoriasComPaginacao() throws Exception {
        repository.save(new CategoriaCamera("Mirrorless profissional"));
        repository.save(new CategoriaCamera("Equipamentos"));

        mockMvc.perform(get("/api/categorias-cameras")
                        .param("nome", "mirror")
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.conteudo[0].nome").value("Mirrorless profissional"))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(5));
    }

    @Test
    void deveExcluirCategoriaSemCameras() throws Exception {
        CategoriaCamera categoria = repository.save(new CategoriaCamera("Categoria descartável"));

        mockMvc.perform(delete("/api/categorias-cameras/{id}", categoria.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void naoDeveExcluirCategoriaQuePossuiCameras() throws Exception {
        CategoriaCamera categoria = repository.save(new CategoriaCamera("Categoria em uso"));
        Camera camera = new Camera(
                "CATEGORIA-EM-USO-001",
                "Câmera relacionada",
                BigDecimal.ONE,
                BigDecimal.TEN,
                LocalDate.of(2026, 9, 29));
        categoria.adicionarCamera(camera);
        cameraRepository.saveAndFlush(camera);

        mockMvc.perform(delete("/api/categorias-cameras/{id}", categoria.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "Categoria de câmera não pode ser excluída porque possui câmeras"));
    }
}
