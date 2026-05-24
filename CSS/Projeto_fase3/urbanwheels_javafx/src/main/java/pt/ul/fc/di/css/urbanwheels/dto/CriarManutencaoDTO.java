package pt.ul.fc.di.css.urbanwheels.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CriarManutencaoDTO(
    
    @NotNull(message = "O ID da bicicleta não pode ser nulo.")
    Long bicicletaId,
    
    
    @NotNull(message = "O ID do administrador não pode ser nulo.")
    Long administradorId,
    
    
    @NotBlank(message = "A descrição não pode estar vazia.")
    String descricao,
    
    
    @NotNull(message = "O custo não pode ser nulo.")
    @Positive(message = "O custo deve ser positivo.")
    Double custo
) {}