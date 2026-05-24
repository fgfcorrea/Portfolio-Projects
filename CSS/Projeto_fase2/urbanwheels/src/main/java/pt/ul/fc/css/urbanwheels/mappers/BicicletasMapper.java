package pt.ul.fc.css.urbanwheels.mappers;

import pt.ul.fc.css.urbanwheels.dto.BicicletasDto;
import pt.ul.fc.css.urbanwheels.dto.CriarBicicletaDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicletas;
import pt.ul.fc.css.urbanwheels.entities.Estacao;

public class BicicletasMapper {

    public static BicicletasDto toDto(Bicicletas b) {
        return new BicicletasDto(
            b.getIdBicicleta(),
            b.getModelo(),
            b.getEstadoBicicleta().name(),
            b.getEstacao() != null ? b.getEstacao().getIdEstacao() : null
        );
    }

    public static Bicicletas toEntity(CriarBicicletaDto dto, Estacao estacao) {
        return new Bicicletas(
            dto.modelo(),
            dto.estadoBicicleta(),
            estacao
        );
    }

    public static void updateEntity(Bicicletas b, CriarBicicletaDto dto, Estacao estacao) {
        b.setModelo(dto.modelo());
        b.setEstadoBicicleta(dto.estadoBicicleta());
        b.setEstacao(estacao);
    }
}