package pt.ul.fc.di.css.urbanwheels.dto;

import java.time.LocalDateTime;

public record ManutencaoDTO(
    Long idManutencao,
    Long bicicletaId,
    Long administradorId,
    LocalDateTime dataInicio,
    LocalDateTime dataFim,
    String descricao,
    Double custo
) {}