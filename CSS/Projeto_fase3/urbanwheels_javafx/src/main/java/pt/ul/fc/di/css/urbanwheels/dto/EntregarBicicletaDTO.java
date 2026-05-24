package pt.ul.fc.di.css.urbanwheels.dto;
import jakarta.validation.constraints.NotNull;

public record EntregarBicicletaDTO(
    
    @NotNull(message = "O ID da viagem não pode ser nulo.")
    Long viagemId,
    
    
    @NotNull(message = "O ID da estação não pode ser nulo.")
    Long estacaoDestinoId
) {}