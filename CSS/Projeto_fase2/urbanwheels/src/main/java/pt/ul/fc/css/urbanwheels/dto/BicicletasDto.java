package pt.ul.fc.css.urbanwheels.dto;

public record BicicletasDto(
        Long id,
        String modelo,
        String estadoBicicleta,
        Long estacaoId
) {}
