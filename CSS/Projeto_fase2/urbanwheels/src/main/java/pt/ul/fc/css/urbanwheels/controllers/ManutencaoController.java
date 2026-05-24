package pt.ul.fc.css.urbanwheels.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ul.fc.css.urbanwheels.dto.CriarManutencaoDTO;
import pt.ul.fc.css.urbanwheels.dto.ManutencaoDTO;
import pt.ul.fc.css.urbanwheels.services.ManutencaoService;

import java.util.List;

@RestController
@RequestMapping("/api/manutencoes")
@Tag(name = "Manutenções", description = "Gestão de manutenções de bicicletas")
public class ManutencaoController {

    private final ManutencaoService manutencaoService;

    public ManutencaoController(ManutencaoService manutencaoService) {
        this.manutencaoService = manutencaoService;
    }

    @PostMapping
    @Operation(
        summary = "Registar nova manutenção",
        description = "Registra uma nova operação de manutenção para uma bicicleta. A bicicleta passa automaticamente para o estado EM_MANUTENCAO.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Manutenção registada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Bicicleta ou administrador não encontrado")
        }
    )
    public ResponseEntity<ManutencaoDTO> registar(@Valid @RequestBody CriarManutencaoDTO dto) {
        ManutencaoDTO created = manutencaoService.registarManutencao(dto);
        return ResponseEntity.status(201).body(created);
    }

    @GetMapping
    @Operation(
        summary = "Listar todas as manutenções",
        description = "Retorna uma lista de todas as manutenções registadas no sistema.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<ManutencaoDTO>> listar() {
        return ResponseEntity.ok(manutencaoService.listarManutencoes());
    }

    @GetMapping("/bicicleta/{bicicletaId}")
    @Operation(
        summary = "Listar manutenções por bicicleta",
        description = "Retorna todas as manutenções realizadas numa bicicleta específica.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<ManutencaoDTO>> listarPorBicicleta(@PathVariable Long bicicletaId) {
        return ResponseEntity.ok(manutencaoService.listarManutencoesPorBicicleta(bicicletaId));
    }

    @GetMapping("/administrador/{adminId}")
    @Operation(
        summary = "Listar manutenções por administrador",
        description = "Retorna todas as manutenções registadas por um administrador específico.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<ManutencaoDTO>> listarPorAdministrador(@PathVariable Long adminId) {
        return ResponseEntity.ok(manutencaoService.listarManutencoesPorAdministrador(adminId));
    }

    @PutMapping("/{id}/terminar")
    @Operation(
        summary = "Terminar manutenção",
        description = "Marca uma manutenção como terminada e coloca a bicicleta disponível novamente.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Manutenção terminada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Manutenção não encontrada"),
            @ApiResponse(responseCode = "409", description = "Manutenção já terminada")
        }
    )
    public ResponseEntity<ManutencaoDTO> terminar(@PathVariable Long id) {
        ManutencaoDTO updated = manutencaoService.terminarManutencao(id);
        return ResponseEntity.ok(updated);
    }

    // =============================================================
    // QUERIES DE NEGÓCIO
    // =============================================================
    
    @GetMapping("/bicicleta-mais-tempo-manutencao")
    @Operation(
        summary = "Bicicleta com mais tempo em manutenção",
        description = "Retorna a(s) bicicleta(s) que estiveram mais tempo em manutenção no último ano.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<Object[]>> bicicletaMaisTempoManutencao() {
        return ResponseEntity.ok(manutencaoService.bicicletaMaisTempoManutencao());
    }
}