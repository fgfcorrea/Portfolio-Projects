package pt.ul.fc.css.urbanwheels.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.ul.fc.css.urbanwheels.dto.CriarEstacaoDto;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.services.EstacaoService;

import java.util.List;

@RestController
@RequestMapping("/api/estacoes")
@Tag(name = "Estações", description = "Gestão das estações UrbanWheels")
public class EstacaoController {

    private final EstacaoService estacaoService;

    public EstacaoController(EstacaoService estacaoService) {
        this.estacaoService = estacaoService;
    }

    // =============================================================
    // CREATE
    // =============================================================
    @PostMapping
    @Operation(
        summary = "Criar uma estação",
        description = "Cria uma nova estação com nome, latitude, longitude e capacidade máxima de docas.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Estação criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
        }
    )
    public ResponseEntity<EstacaoDto> criar(@Valid @RequestBody CriarEstacaoDto dto) {
        EstacaoDto created = estacaoService.criarEstacao(dto);
        return ResponseEntity.status(201).body(created);
    }

    // =============================================================
    // READ
    // =============================================================
    @GetMapping("/{id}")
    @Operation(
        summary = "Obter detalhes de uma estação",
        description = "Retorna os detalhes completos de uma estação, incluindo a lista de bicicletas.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Detalhes retornados com sucesso"),
            @ApiResponse(responseCode = "404", description = "Estação não encontrada")
        }
    )
    public ResponseEntity<EstacaoDto> obterPorId(@PathVariable Long id) {
        return ResponseEntity.ok(estacaoService.obterEstacao(id));
    }

    @GetMapping
    @Operation(
        summary = "Listar todas as estações",
        description = "Retorna uma lista de todas as estações registadas, apenas com informações básicas (sem bicicletas).",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<EstacaoDto>> listar() {
        return ResponseEntity.ok(estacaoService.listarEstacoes());
    }

    // =============================================================
    // UPDATE
    // =============================================================
    @PutMapping("/{id}")
    @Operation(
        summary = "Atualizar uma estação",
        description = "Atualiza os dados de uma estação existente.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Estação atualizada"),
            @ApiResponse(responseCode = "404", description = "Estação não encontrada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos")
        }
    )
    public ResponseEntity<EstacaoDto> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CriarEstacaoDto dto
    ) {
        return ResponseEntity.ok(estacaoService.atualizarEstacao(id, dto));
    }

    // =============================================================
    // DELETE
    // =============================================================
    @DeleteMapping("/{id}")
    @Operation(
        summary = "Eliminar uma estação",
        description = "Remove uma estação com o ID especificado.",
        responses = {
            @ApiResponse(responseCode = "204", description = "Estação eliminada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Estação não encontrada")
        }
    )
    public ResponseEntity<Void> apagar(@PathVariable Long id) {
        estacaoService.apagarEstacao(id);
        return ResponseEntity.noContent().build();
    }

    // =============================================================
    // QUERIES DE NEGÓCIO
    // =============================================================
    @GetMapping("/mais-disponiveis")
    @Operation(
        summary = "Estações com mais bicicletas disponíveis",
        description = "Retorna a lista de estações ordenadas por número de bicicletas disponíveis (do maior para o menor).",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<Object[]>> estacoesComMaisBicicletasDisponiveis() {
        return ResponseEntity.ok(estacaoService.estacoesComMaisBicicletasDisponiveis());
    }
}
