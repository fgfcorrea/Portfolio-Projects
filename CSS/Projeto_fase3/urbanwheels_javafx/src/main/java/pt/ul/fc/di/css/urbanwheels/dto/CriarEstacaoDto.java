package pt.ul.fc.di.css.urbanwheels.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CriarEstacaoDto(
        @NotBlank String nome,
        @NotNull BigDecimal latitude,
        @NotNull BigDecimal longitude,
        @NotNull int maxDocas
) {}
