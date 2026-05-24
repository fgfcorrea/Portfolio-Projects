package pt.ul.fc.css.urbanwheels.mappers;

import pt.ul.fc.css.urbanwheels.dto.ManutencaoDTO;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;

public class ManutencaoMapper {
    public static ManutencaoDTO toDTO(Manutencao m) {
        return new ManutencaoDTO(
            m.getIdManutencao(),
            m.getBicicleta().getIdBicicleta(),
            m.getAdministrador().getId(),
            m.getDataInicio(),
            m.getDataFim(),
            m.getDescricao(),
            m.getCusto()
        );
    }
}