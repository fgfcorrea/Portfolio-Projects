package pt.ul.fc.di.css.urbanwheels.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pt.ul.fc.di.css.urbanwheels.entities.EstadoBicicleta;

public record CriarBicicletaDto(
    @NotBlank(message = "O modelo não pode estar vazio.")
    String modelo,
    
    @NotNull(message = "O estado da bicicleta não pode ser nulo.")
    EstadoBicicleta estadoBicicleta,
    
    @NotNull(message = "O ID da estação não pode ser nulo.")
    Long estacaoId
) {}
