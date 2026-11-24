package com.curso.lojacameras.domain;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class PersistenciaJpaTest {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    void devePersistirERelerCategoriaECamera() {
        CategoriaCamera categoria = new CategoriaCamera("Mirrorless");
        Camera camera = new Camera(
                "CAM-SONY-A7IV",
                "Sony Alpha A7 IV",
                new BigDecimal("4.000"),
                new BigDecimal("12990.00"),
                LocalDate.of(2026, 3, 10));

        categoria.adicionarCamera(camera);

        entityManager.persist(categoria);
        entityManager.persist(camera);
        entityManager.flush();

        Long cameraId = camera.getId();
        entityManager.clear();

        Camera cameraRecuperada = entityManager.find(Camera.class, cameraId);

        assertNotNull(cameraRecuperada);
        assertEquals("Sony Alpha A7 IV", cameraRecuperada.getDescricao());
        assertEquals("Mirrorless", cameraRecuperada.getCategoria().getNome());
        assertEquals(Status.ATIVO, cameraRecuperada.getStatus());
    }

    @Test
    void deveRegistrarTodosOsChangeSetsDoCurso() {
        Integer quantidade = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM databasechangelog",
                Integer.class);

        assertEquals(39, quantidade);
    }

    @Test
    @Transactional
    void bancoDeveImpedirNomeDeCategoriaDuplicadoIgnorandoMaiusculas() {
        inserirCategoriaDiretamente("Mirrorless");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirCategoriaDiretamente("MIRRORLESS"));
    }

    @Test
    @Transactional
    void bancoDeveImpedirSkuDuplicado() {
        Long categoriaId = inserirCategoriaDiretamente("Categoria para unicidade");

        inserirCameraDiretamente(categoriaId, "SKU-REPETIDO", "Primeira câmera", "1.000", "10.00");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirCameraDiretamente(
                        categoriaId,
                        "SKU-REPETIDO",
                        "Segunda câmera",
                        "1.000",
                        "20.00"));
    }

    @Test
    @Transactional
    void bancoDeveImpedirSaldoNegativo() {
        Long categoriaId = inserirCategoriaDiretamente("Categoria para saldo");

        assertThrows(
                DataIntegrityViolationException.class,
                () -> inserirCameraDiretamente(
                        categoriaId,
                        "SKU-SALDO-NEGATIVO",
                        "Câmera inválida",
                        "-1.000",
                        "10.00"));
    }

    private Long inserirCategoriaDiretamente(String nome) {
        return jdbcTemplate.queryForObject(
                """
                        INSERT INTO categoria_camera (nome, status)
                        VALUES (?, 'ATIVO')
                        RETURNING id
                        """,
                Long.class,
                nome);
    }

    private void inserirCameraDiretamente(
            Long categoriaId,
            String sku,
            String descricao,
            String saldo,
            String valor) {
        jdbcTemplate.update(
                """
                        INSERT INTO camera (
                          sku,
                          descricao,
                          saldo_estoque,
                          valor_unitario,
                          estoque_minimo,
                          data_cadastro,
                          status,
                          categoria_camera_id
                        )
                        VALUES (?, ?, CAST(? AS NUMERIC), CAST(? AS NUMERIC), 0, DATE '2026-03-10', 'ATIVO', ?)
                        """,
                sku,
                descricao,
                saldo,
                valor,
                categoriaId);
    }
}
