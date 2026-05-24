package pt.ul.fc.css.urbanwheels.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record LevantarBicicletaDTO(
    @Schema(description = "ID do cliente", example = "1")
    @NotNull(message = "O ID do cliente não pode ser nulo.")
    Long clienteId,
    
    @Schema(description = "ID da bicicleta a levantar", example = "1")
    @NotNull(message = "O ID da bicicleta não pode ser nulo.")
    Long bicicletaId,
    
    @Schema(description = "ID da estação de origem", example = "1")
    @NotNull(message = "O ID da estação não pode ser nulo.")
    Long estacaoOrigemId
) {}