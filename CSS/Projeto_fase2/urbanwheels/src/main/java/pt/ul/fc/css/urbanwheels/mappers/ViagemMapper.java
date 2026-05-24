package pt.ul.fc.css.urbanwheels.mappers;

import pt.ul.fc.css.urbanwheels.dto.ViagemDTO;
import pt.ul.fc.css.urbanwheels.entities.Viagem;

public class ViagemMapper {

    public static ViagemDTO toDTO(Viagem v) {
        return new ViagemDTO(
            v.getIdViagem(),
            v.getCliente().getId(),
            v.getBicicleta().getIdBicicleta(),
            v.getEstacaoOrigem() != null ? v.getEstacaoOrigem().getIdEstacao() : null,
            v.getEstacaoDestino() != null ? v.getEstacaoDestino().getIdEstacao() : null,
            v.getDataInicio(),
            v.getDataFim()
        );
    }
}