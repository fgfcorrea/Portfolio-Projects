package pt.ul.fc.css.urbanwheels.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.ul.fc.css.urbanwheels.dto.EntregarBicicletaDTO;
import pt.ul.fc.css.urbanwheels.dto.LevantarBicicletaDTO;
import pt.ul.fc.css.urbanwheels.dto.ViagemDTO;
import pt.ul.fc.css.urbanwheels.services.ViagemService;

import java.util.List;

@RestController
@RequestMapping("/api/viagens")
@Tag(name = "Viagens", description = "Gestão de viagens de bicicletas")
public class ViagemController {

    private final ViagemService viagemService;

    public ViagemController(ViagemService viagemService) {
        this.viagemService = viagemService;
    }

    @PostMapping("/levantar")
    @Operation(
        summary = "Levantar uma bicicleta",
        description = "Inicia uma nova viagem ao levantar uma bicicleta disponível de uma estação. A bicicleta passa para o estado EM_USO.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Viagem iniciada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Cliente, bicicleta ou estação não encontrados"),
            @ApiResponse(responseCode = "409", description = "Bicicleta não disponível ou não está na estação indicada")
        }
    )
    public ResponseEntity<ViagemDTO> levantarBicicleta(@Valid @RequestBody LevantarBicicletaDTO dto) {
        ViagemDTO viagem = viagemService.levantarBicicleta(dto);
        return ResponseEntity.status(201).body(viagem);
    }
     @PostMapping("/reservar")
    @Operation(
        summary = "Reservar uma bicicleta",
        description = "Inicia uma nova viagem ao levantar uma bicicleta disponível de uma estação. A bicicleta passa para o estado EM_USO.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Viagem iniciada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Cliente, bicicleta ou estação não encontrados"),
            @ApiResponse(responseCode = "409", description = "Bicicleta não disponível ou não está na estação indicada")
        }
    )
    public ResponseEntity<ViagemDTO> reservarBicicleta(@Valid @RequestBody LevantarBicicletaDTO dto) {
        ViagemDTO viagem = viagemService.reservarBicicleta(dto);
        return ResponseEntity.status(201).body(viagem);
    }

    @GetMapping("/LevantarReserva/{id}")
     public ResponseEntity<ViagemDTO> reservarBicicleta(@PathVariable Long id) {
        ViagemDTO viagem = viagemService.LevantarReserva(id);
        return ResponseEntity.status(201).body(viagem);
    }
    @DeleteMapping("/CancelarReserva/{id}")
    public ResponseEntity<Void> apagarReserva(@PathVariable Long id) {
        viagemService.CancelarReserva(id);
        return ResponseEntity.noContent().build();
    }


    @PutMapping("/entregar")
    @Operation(
        summary = "Entregar uma bicicleta",
        description = "Termina uma viagem ao entregar uma bicicleta numa estação. A bicicleta volta ao estado DISPONIVEL.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Viagem terminada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Viagem ou estação não encontrada"),
            @ApiResponse(responseCode = "409", description = "Viagem já terminada ou estação cheia")
        }
    )
    public ResponseEntity<ViagemDTO> entregarBicicleta(@Valid @RequestBody EntregarBicicletaDTO dto) {
        ViagemDTO viagem = viagemService.entregarBicicleta(dto);
        return ResponseEntity.ok(viagem);
    }

    @GetMapping
    @Operation(
        summary = "Listar todas as viagens",
        description = "Retorna uma lista de todas as viagens registadas no sistema.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<ViagemDTO>> listar() {
        return ResponseEntity.ok(viagemService.listarViagens());
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Obter viagem por ID",
        description = "Retorna os detalhes de uma viagem específica.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Viagem encontrada"),
            @ApiResponse(responseCode = "404", description = "Viagem não encontrada")
        }
    )
    public ResponseEntity<ViagemDTO> obter(@PathVariable Long id) {
        return ResponseEntity.ok(viagemService.obterViagem(id));
    }

    @GetMapping("/cliente/{clienteId}")
    @Operation(
        summary = "Listar viagens por cliente",
        description = "Retorna todas as viagens realizadas por um cliente específico (histórico de viagens).",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<ViagemDTO>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(viagemService.listarViagensPorCliente(clienteId));
    }

    // =============================================================
    // QUERIES DE NEGÓCIO
    // =============================================================
    @GetMapping("/estacao-mais-utilizada/{clienteId}")
    @Operation(
        summary = "Estação mais utilizada por cliente",
        description = "Retorna a(s) estação(ões) de origem mais utilizadas por um cliente específico.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<Object[]>> estacaoMaisUtilizadaPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(viagemService.estacaoMaisUtilizadaPorCliente(clienteId));
    }

    @GetMapping("/entre-estacoes")
    @Operation(
        summary = "Viagens entre duas estações",
        description = "Retorna todas as viagens que começaram numa estação específica e terminaram noutra.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso")
        }
    )
    public ResponseEntity<List<ViagemDTO>> viagensEntreEstacoes(
            @RequestParam Long origemId,
            @RequestParam Long destinoId
    ) {
        return ResponseEntity.ok(viagemService.viagensEntreEstacoes(origemId, destinoId));
    }
}