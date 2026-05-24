package pt.ul.fc.css.urbanwheels.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import pt.ul.fc.css.urbanwheels.dto.BicicletasDto;
import pt.ul.fc.css.urbanwheels.dto.CriarBicicletaDto;
import pt.ul.fc.css.urbanwheels.entities.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.services.BicicletasService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bicicletas")
@Tag(name = "Bicicletas", description = "Gestão de bicicletas do sistema")
public class BicicletasController {

    private final BicicletasService service;

    public BicicletasController(BicicletasService service) {
        this.service = service;
    }

    @PostMapping("/criar")
    @Operation(summary = "Criar bicicleta")
    public ResponseEntity<BicicletasDto> criar(@Valid @RequestBody CriarBicicletaDto dto) {
        return ResponseEntity.ok(service.criar(dto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obter bicicleta por ID")
    public ResponseEntity<BicicletasDto> obter(@PathVariable Long id) {
        return ResponseEntity.ok(service.obter(id));
    }

    @GetMapping("/listar")
    @Operation(summary = "Listar bicicletas com filtro opcional por estado")
    public ResponseEntity<List<BicicletasDto>> listar(
            @RequestParam(required = false) EstadoBicicleta estado) {
        return ResponseEntity.ok(service.listar(Optional.ofNullable(estado)));
    }

    @PutMapping("/atualizar/{id}")
    @Operation(summary = "Atualizar bicicleta")
    public ResponseEntity<BicicletasDto> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CriarBicicletaDto dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/apagar/{id}")
    @Operation(summary = "Apagar bicicleta")
    public ResponseEntity<?> apagar(@PathVariable Long id) {
        service.apagar(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/estado")
    @Operation(
        summary = "Alterar estado de uma bicicleta",
        description = "Altera o estado de uma bicicleta (ex: cliente reporta necessidade de manutenção ou admin finaliza manutenção).",
        responses = {
            @ApiResponse(responseCode = "200", description = "Estado alterado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Bicicleta não encontrada")
        }
    )
    public ResponseEntity<BicicletasDto> alterarEstado(
            @PathVariable Long id,
            @RequestParam EstadoBicicleta novoEstado) {
        BicicletasDto updated = service.alterarEstado(id, novoEstado);
        return ResponseEntity.ok(updated);
    }
}
