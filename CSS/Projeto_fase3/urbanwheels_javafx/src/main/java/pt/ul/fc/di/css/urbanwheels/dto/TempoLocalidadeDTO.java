package pt.ul.fc.di.css.urbanwheels.dto;

import java.math.BigDecimal;
import java.sql.Timestamp;

public record TempoLocalidadeDTO(
    int idLocalidade,
    BigDecimal temperature,
    String condition,
    Timestamp timestamp
)
{}