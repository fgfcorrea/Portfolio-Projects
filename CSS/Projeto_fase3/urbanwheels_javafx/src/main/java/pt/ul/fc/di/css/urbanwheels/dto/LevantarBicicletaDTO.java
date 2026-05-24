package pt.ul.fc.di.css.urbanwheels.dto;
import jakarta.validation.constraints.NotNull;

public record LevantarBicicletaDTO(
    @NotNull(message = "O ID do cliente não pode ser nulo.")
    Long clienteId,
    
    @NotNull(message = "O ID da bicicleta não pode ser nulo.")
    Long bicicletaId,
    
    
    @NotNull(message = "O ID da estação não pode ser nulo.")
    Long estacaoOrigemId
) {}