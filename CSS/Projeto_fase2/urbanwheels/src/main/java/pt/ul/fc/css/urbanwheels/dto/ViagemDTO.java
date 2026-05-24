package pt.ul.fc.css.urbanwheels.dto;

import java.time.LocalDateTime;

public record ViagemDTO(
    Long idViagem,
    Long clienteId,
    Long bicicletaId,
    Long estacaoOrigemId,
    Long estacaoDestinoId,
    LocalDateTime dataInicio,
    LocalDateTime dataFim
) {}