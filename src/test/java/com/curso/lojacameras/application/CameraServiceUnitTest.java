package com.curso.lojacameras.application;

import com.curso.lojacameras.domain.Camera;
import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.repository.CameraRepository;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import com.curso.lojacameras.repository.FornecedorRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CameraServiceUnitTest {

    @Mock
    private CameraRepository cameraRepository;

    @Mock
    private CategoriaCameraRepository categoriaRepository;

    @Mock
    private FornecedorRepository fornecedorRepository;

    @Mock
    private EntityManager entityManager;

    @InjectMocks
    private CameraService service;

    @Test
    void deveAlterarDadosECategoriaDaCamera() {
        CategoriaCamera categoriaOriginal = new CategoriaCamera("Categoria original");
        CategoriaCamera novaCategoria = new CategoriaCamera("Nova categoria");
        Camera camera = novaCamera();
        categoriaOriginal.adicionarCamera(camera);
        when(cameraRepository.buscarPorIdComRelacionamentos(1L))
                .thenReturn(Optional.of(camera));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(novaCategoria));

        Camera alterada = service.alterar(
                1L,
                "Descrição alterada",
                new BigDecimal("75.90"),
                new BigDecimal("3.000"),
                2L,
                null);

        assertEquals("Descrição alterada", alterada.getDescricao());
        assertEquals(novaCategoria, alterada.getCategoria());
        assertEquals(0, categoriaOriginal.getCameras().size());
        assertEquals(1, novaCategoria.getCameras().size());
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOSaldo() {
        Camera camera = novaCamera();
        when(cameraRepository.buscarPorIdComRelacionamentos(1L))
                .thenReturn(Optional.of(camera));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.retirarEstoque(1L, new BigDecimal("10.001")));
        assertEquals(0, new BigDecimal("10.000").compareTo(camera.getSaldoEstoque()));
    }

    @Test
    void deveRejeitarOrdenacaoNaoPermitida() {
        PageRequest pagina = PageRequest.of(
                0,
                20,
                Sort.by("fornecedor.razaoSocial"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.pesquisar(null, null, null, null, null, pagina));
    }

    private Camera novaCamera() {
        return new Camera(
                "UNIT-001",
                "Câmera unitária",
                new BigDecimal("10.000"),
                new BigDecimal("49.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 29));
    }
}
