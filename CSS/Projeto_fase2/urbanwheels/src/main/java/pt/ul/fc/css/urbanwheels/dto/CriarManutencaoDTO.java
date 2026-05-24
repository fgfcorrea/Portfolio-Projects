package pt.ul.fc.css.urbanwheels.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CriarManutencaoDTO(
    @Schema(description = "ID da bicicleta a ser mantida", example = "1")
    @NotNull(message = "O ID da bicicleta não pode ser nulo.")
    Long bicicletaId,
    
    @Schema(description = "ID do administrador responsável", example = "1")
    @NotNull(message = "O ID do administrador não pode ser nulo.")
    Long administradorId,
    
    @Schema(description = "Descrição da manutenção realizada", example = "Troca de pneus e calibração dos travões")
    @NotBlank(message = "A descrição não pode estar vazia.")
    String descricao,
    
    @Schema(description = "Custo da manutenção em euros", example = "45.50")
    @NotNull(message = "O custo não pode ser nulo.")
    @Positive(message = "O custo deve ser positivo.")
    Double custo
) {}