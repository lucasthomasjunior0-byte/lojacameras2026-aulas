package com.curso.lojacameras.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CameraTest {

    @Test
    void deveCriarCameraAtivaComDadosValidos() {
        Camera camera = novaCamera("3.000", "12990.00");

        assertEquals("CAM-SONY-A7IV", camera.getSku());
        assertEquals("Sony Alpha A7 IV", camera.getDescricao());
        assertEquals(Status.ATIVO, camera.getStatus());
        assertEquals(LocalDate.of(2026, 8, 20), camera.getDataCadastro());
    }

    @Test
    void deveCalcularValorDoEstoque() {
        Camera camera = novaCamera("3.000", "12990.00");

        BigDecimal valorEstoque = camera.calcularValorEstoque();

        assertEquals(0, new BigDecimal("38970.00").compareTo(valorEstoque));
    }

    @Test
    void deveReceberERetirarEstoque() {
        Camera camera = novaCamera("3.000", "12990.00");

        camera.receberEstoque(new BigDecimal("2.000"));
        camera.retirarEstoque(new BigDecimal("1.000"));

        assertEquals(0, new BigDecimal("4.000").compareTo(camera.getSaldoEstoque()));
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOSaldo() {
        Camera camera = novaCamera("3.000", "12990.00");

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> camera.retirarEstoque(new BigDecimal("3.001")));

        assertEquals("Saldo de estoque insuficiente", excecao.getMessage());
    }

    @Test
    void naoDeveCriarCameraComSkuEmBranco() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Camera(
                        " ",
                        "Sony Alpha A7 IV",
                        BigDecimal.ZERO,
                        new BigDecimal("12990.00"),
                        LocalDate.of(2026, 8, 20)));
    }

    @Test
    void naoDeveCriarCameraComSaldoNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> novaCamera("-0.001", "12990.00"));
    }

    @Test
    void deveAlterarOStatusPorComportamentoExplicito() {
        Camera camera = novaCamera("3.000", "12990.00");

        camera.inativar();
        assertEquals(Status.INATIVO, camera.getStatus());

        camera.ativar();
        assertEquals(Status.ATIVO, camera.getStatus());
    }

    private Camera novaCamera(String saldo, String valorUnitario) {
        return new Camera(
                "CAM-SONY-A7IV",
                "Sony Alpha A7 IV",
                new BigDecimal(saldo),
                new BigDecimal(valorUnitario),
                LocalDate.of(2026, 8, 20));
    }
}
