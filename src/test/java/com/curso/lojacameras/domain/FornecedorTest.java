package com.curso.lojacameras.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FornecedorTest {

    @Test
    void deveCriarFornecedorAtivo() {
        Fornecedor fornecedor = new Fornecedor("Sony Brasil Ltda", "11222333000181");

        assertEquals("Sony Brasil Ltda", fornecedor.getRazaoSocial());
        assertEquals("11222333000181", fornecedor.getCnpj());
        assertEquals(Status.ATIVO, fornecedor.getStatus());
    }

    @Test
    void naoDeveAceitarCnpjComTamanhoInvalido() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Fornecedor("Canon do Brasil", "123"));
    }
}
