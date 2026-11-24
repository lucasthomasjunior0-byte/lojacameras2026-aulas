package com.curso.lojacameras.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoriaCameraTest {

    @Test
    void deveCriarCategoriaAtiva() {
        CategoriaCamera categoria = new CategoriaCamera("Mirrorless");

        assertEquals("Mirrorless", categoria.getNome());
        assertEquals(Status.ATIVO, categoria.getStatus());
    }

    @Test
    void naoDeveCriarCategoriaComNomeEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> new CategoriaCamera(" "));
    }

    @Test
    void deveAlterarStatusPorComportamentoExplicito() {
        CategoriaCamera categoria = new CategoriaCamera("DSLR");

        categoria.inativar();
        assertEquals(Status.INATIVO, categoria.getStatus());

        categoria.ativar();
        assertEquals(Status.ATIVO, categoria.getStatus());
    }

    @Test
    void deveAlterarNomeRemovendoEspacosExternos() {
        CategoriaCamera categoria = new CategoriaCamera("Mirrorless");

        categoria.alterarNome("  Câmeras mirrorless  ");

        assertEquals("Câmeras mirrorless", categoria.getNome());
    }

    @Test
    void deveAssociarCameraACategoria() {
        CategoriaCamera categoria = new CategoriaCamera("Cinema");
        Camera camera = new Camera(
                "CAM-BMPCC-6K",
                "Blackmagic Pocket Cinema Camera 6K",
                java.math.BigDecimal.ONE,
                new java.math.BigDecimal("18990.00"),
                java.time.LocalDate.of(2026, 8, 20));

        categoria.adicionarCamera(camera);

        assertEquals(1, categoria.getCameras().size());
        assertEquals("Cinema", camera.getCategoria().getNome());
    }
}
