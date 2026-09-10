package com.curso.lojacameras.application;

import com.curso.lojacameras.domain.Camera;
import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.domain.Fornecedor;
import com.curso.lojacameras.repository.CameraRepository;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import com.curso.lojacameras.repository.FornecedorRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CameraServiceTest {

    @Autowired
    private CameraService cameraService;

    @Autowired
    private CategoriaCameraRepository categoriaRepository;

    @Autowired
    private FornecedorRepository fornecedorRepository;

    @Autowired
    private CameraRepository cameraRepository;

    @Test
    void deveCadastrarCameraComCategoriaEFornecedor() {
        CategoriaCamera categoria = categoriaRepository.save(new CategoriaCamera("DSLR"));
        Fornecedor fornecedor = fornecedorRepository.save(new Fornecedor(
                "Canon do Brasil",
                "11111111000191"));

        Camera cadastrada = cameraService.cadastrar(
                novaCamera("CAM-CANON-90D"),
                categoria.getId(),
                fornecedor.getId());

        assertNotNull(cadastrada.getId());
        assertEquals(categoria.getId(), cadastrada.getCategoria().getId());
        assertEquals(fornecedor.getId(), cadastrada.getFornecedor().getId());
    }

    @Test
    void deveReutilizarCameraQuandoSkuJaExiste() {
        CategoriaCamera categoria = categoriaRepository.save(new CategoriaCamera("Action Cam"));
        Camera primeira = cameraService.cadastrar(novaCamera("CAM-GOPRO-13"), categoria.getId(), null);

        Camera repetida = cameraService.cadastrar(
                novaCamera("CAM-GOPRO-13"),
                categoria.getId(),
                null);

        assertEquals(primeira.getId(), repetida.getId());
        assertEquals(1, cameraRepository.findBySku("CAM-GOPRO-13").stream().count());
    }

    @Test
    void deveInformarCategoriaInexistenteSemSalvarCamera() {
        Camera camera = novaCamera("CAM-SEM-CATEGORIA");

        assertThrows(
                RecursoNaoEncontradoException.class,
                () -> cameraService.cadastrar(camera, Long.MAX_VALUE, null));
        assertEquals(false, cameraRepository.existsBySku("CAM-SEM-CATEGORIA"));
    }

    @Test
    void deveAtualizarSaldoPorDirtyChecking() {
        CategoriaCamera categoria = categoriaRepository.save(new CategoriaCamera("Compacta"));
        Camera camera = cameraService.cadastrar(
                novaCamera("CAM-DIRTY-CHECKING"),
                categoria.getId(),
                null);

        cameraService.receberEstoque(camera.getId(), new BigDecimal("5.000"));

        Camera atualizada = cameraRepository.findById(camera.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("15.000").compareTo(atualizada.getSaldoEstoque()));
    }

    private Camera novaCamera(String sku) {
        return new Camera(
                sku,
                "Câmera de teste",
                new BigDecimal("10.000"),
                new BigDecimal("2590.00"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 8, 27));
    }
}
