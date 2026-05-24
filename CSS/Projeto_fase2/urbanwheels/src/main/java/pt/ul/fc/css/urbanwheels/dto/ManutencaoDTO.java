package pt.ul.fc.css.urbanwheels.dto;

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