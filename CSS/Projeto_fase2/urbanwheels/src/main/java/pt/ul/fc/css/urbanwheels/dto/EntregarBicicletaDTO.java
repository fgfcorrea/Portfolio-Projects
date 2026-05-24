package pt.ul.fc.css.urbanwheels.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record EntregarBicicletaDTO(
    @Schema(description = "ID da viagem a terminar", example = "1")
    @NotNull(message = "O ID da viagem não pode ser nulo.")
    Long viagemId,
    
    @Schema(description = "ID da estação de destino", example = "2")
    @NotNull(message = "O ID da estação não pode ser nulo.")
    Long estacaoDestinoId
) {}