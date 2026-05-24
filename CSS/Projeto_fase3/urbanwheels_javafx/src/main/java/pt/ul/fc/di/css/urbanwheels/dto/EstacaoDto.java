package pt.ul.fc.di.css.urbanwheels.dto;



import java.math.BigDecimal;
import java.util.List;

public record EstacaoDto(
        Long idEstacao,        // include ID
        String nome,
        BigDecimal latitude,
        BigDecimal longitude,
        int maxDocas,
        List<BicicletasDto> bicicletas // include list of bikes
) {}
