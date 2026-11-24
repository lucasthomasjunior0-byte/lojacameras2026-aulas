package com.curso.lojacameras.api.controller;

import com.curso.lojacameras.api.dto.CameraAtualizacaoRequest;
import com.curso.lojacameras.api.dto.CameraRequest;
import com.curso.lojacameras.api.dto.CameraResponse;
import com.curso.lojacameras.api.dto.MovimentacaoEstoqueRequest;
import com.curso.lojacameras.api.dto.PaginaResponse;
import com.curso.lojacameras.api.dto.StatusRequest;
import com.curso.lojacameras.api.exception.ApiError;
import com.curso.lojacameras.api.mapper.CameraMapper;
import com.curso.lojacameras.application.CameraService;
import com.curso.lojacameras.domain.Camera;
import com.curso.lojacameras.domain.Status;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Tag(name = "Câmeras", description = "Cadastro, consulta e movimentação de estoque")
@RestController
@RequestMapping("/api/cameras")
public class CameraController {

    private final CameraService service;
    private final CameraMapper mapper;

    public CameraController(CameraService service, CameraMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @Operation(summary = "Cadastrar câmera",
            description = "Cria uma câmera ativa associada a uma categoria e, opcionalmente, a um fornecedor.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Câmera cadastrada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Categoria ou fornecedor não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "SKU já utilizado",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    public ResponseEntity<CameraResponse> cadastrar(
            @Valid @RequestBody CameraRequest request) {
        Camera camera = mapper.toEntity(request);
        Camera cadastrada = service.cadastrar(
                camera,
                request.categoriaId(),
                request.fornecedorId());
        URI location = URI.create("/api/cameras/" + cadastrada.getId());
        return ResponseEntity.created(location).body(mapper.toResponse(cadastrada));
    }

    @Operation(summary = "Consultar câmera por ID",
            description = "Retorna a representação completa usada na visualização e na tela de alteração.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Câmera encontrada"),
            @ApiResponse(responseCode = "404", description = "Câmera não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public CameraResponse buscarPorId(
            @Parameter(description = "Identificador da câmera", example = "1")
            @PathVariable Long id) {
        return mapper.toResponse(service.buscarPorId(id));
    }

    @Operation(summary = "Pesquisar câmeras",
            description = "Combina filtros opcionais e executa paginação e ordenação no banco de dados.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pesquisa executada"),
            @ApiResponse(responseCode = "400", description = "Paginação ou ordenação inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public PaginaResponse<CameraResponse> pesquisar(
            @Parameter(description = "Trecho da descrição, sem diferenciar maiúsculas de minúsculas",
                    example = "sony")
            @RequestParam(required = false) String descricao,
            @Parameter(description = "Status exato da câmera", example = "ATIVO")
            @RequestParam(required = false) Status status,
            @Parameter(description = "Identificador da categoria", example = "1")
            @RequestParam(required = false) Long categoriaId,
            @Parameter(description = "Identificador do fornecedor", example = "1")
            @RequestParam(required = false) Long fornecedorId,
            @Parameter(description = "Quando verdadeiro, retorna câmeras com saldo abaixo do mínimo",
                    example = "true")
            @RequestParam(required = false) Boolean abaixoEstoqueMinimo,
            @Parameter(description = "Parâmetros page, size e sort. A página começa em zero.")
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC)
            Pageable pageable) {
        return PaginaResponse.de(
                service.pesquisar(
                        descricao,
                        status,
                        categoriaId,
                        fornecedorId,
                        abaixoEstoqueMinimo,
                        pageable),
                mapper::toResponse);
    }

    @Operation(summary = "Alterar câmera",
            description = "Substitui descrição, preço, estoque mínimo, categoria e fornecedor. "
                    + "SKU, saldo e status possuem fluxos próprios.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Câmera alterada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Câmera, categoria ou fornecedor não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Operação incompatível com a integridade dos dados",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public CameraResponse alterar(
            @Parameter(description = "Identificador da câmera", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody CameraAtualizacaoRequest request) {
        return mapper.toResponse(service.alterar(
                id,
                request.descricao(),
                request.valorUnitario(),
                request.estoqueMinimo(),
                request.categoriaId(),
                request.fornecedorId()));
    }

    @Operation(summary = "Ativar ou inativar câmera",
            description = "Executa uma transição explícita de status sem alterar os demais campos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status alterado"),
            @ApiResponse(responseCode = "400", description = "Status inválido",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Câmera não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}/status")
    public CameraResponse alterarStatus(
            @Parameter(description = "Identificador da câmera", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {
        return mapper.toResponse(service.alterarStatus(id, request.status()));
    }

    @Operation(summary = "Receber estoque",
            description = "Soma uma quantidade positiva ao saldo atual. Repetir a chamada repete o efeito.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Entrada registrada"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Câmera não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/estoque/entradas")
    public CameraResponse receberEstoque(
            @Parameter(description = "Identificador da câmera", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return mapper.toResponse(service.receberEstoque(id, request.quantidade()));
    }

    @Operation(summary = "Retirar estoque",
            description = "Subtrai uma quantidade positiva sem permitir saldo negativo. Repetir a chamada repete o efeito.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Saída registrada"),
            @ApiResponse(responseCode = "400", description = "Quantidade inválida ou saldo insuficiente",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Câmera não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/estoque/saidas")
    public CameraResponse retirarEstoque(
            @Parameter(description = "Identificador da câmera", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEstoqueRequest request) {
        return mapper.toResponse(service.retirarEstoque(id, request.quantidade()));
    }

    @Operation(summary = "Excluir câmera", description = "Exclui fisicamente a câmera informada.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Câmera excluída"),
            @ApiResponse(responseCode = "404", description = "Câmera não encontrada",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Câmera referenciada por outro registro",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Identificador da câmera", example = "1")
            @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
