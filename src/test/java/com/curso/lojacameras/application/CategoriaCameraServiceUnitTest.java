package com.curso.lojacameras.application;

import com.curso.lojacameras.domain.CategoriaCamera;
import com.curso.lojacameras.repository.CameraRepository;
import com.curso.lojacameras.repository.CategoriaCameraRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaCameraServiceUnitTest {

    @Mock
    private CategoriaCameraRepository repository;

    @Mock
    private CameraRepository cameraRepository;

    @InjectMocks
    private CategoriaCameraService service;

    @Test
    void deveNormalizarNomeAoAlterar() {
        CategoriaCamera categoria = new CategoriaCamera("Nome original");
        when(repository.existsByNomeIgnoreCaseAndIdNot("Nome alterado", 1L))
                .thenReturn(false);
        when(repository.findById(1L)).thenReturn(Optional.of(categoria));

        CategoriaCamera alterada = service.alterar(1L, "  Nome alterado  ");

        assertEquals("Nome alterado", alterada.getNome());
        verify(repository).existsByNomeIgnoreCaseAndIdNot("Nome alterado", 1L);
    }

    @Test
    void naoDeveExcluirCategoriaQuePossuiCameras() {
        CategoriaCamera categoria = new CategoriaCamera("Categoria em uso");
        when(repository.findById(1L)).thenReturn(Optional.of(categoria));
        when(cameraRepository.existsByCategoriaId(1L)).thenReturn(true);

        assertThrows(RecursoEmUsoException.class, () -> service.excluir(1L));
    }

    @Test
    void deveRejeitarOrdenacaoNaoPermitida() {
        PageRequest pagina = PageRequest.of(0, 20).withSort(
                org.springframework.data.domain.Sort.by("cameras.descricao"));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.pesquisar(null, null, pagina));
    }
}
