package pt.ul.fc.css.urbanwheels.mappers;

import pt.ul.fc.css.urbanwheels.dto.BicicletasDto;
import pt.ul.fc.css.urbanwheels.dto.CriarEstacaoDto;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.entities.Estacao;

import java.util.List;

public class EstacaoMapper {

    // Create entity from creation DTO
    public static Estacao toEntity(CriarEstacaoDto dto) {
        return new Estacao(dto.nome(), dto.latitude(), dto.longitude(), dto.maxDocas());
    }

    // Map entity to output DTO
    public static EstacaoDto toDto(Estacao e) {
        List<BicicletasDto> bikes = e.getBicicletas() == null
                ? List.of()
                : e.getBicicletas().stream()
                .map(BicicletasMapper::toDto)
                .toList();

        return new EstacaoDto(
                e.getIdEstacao(),
                e.getNome(),
                e.getLatitude(),
                e.getLongitude(),
                e.getMaxDocas(),
                bikes
        );
    }

    // Optional: for listing all without bikes
    public static EstacaoDto toDtoWithoutBikes(Estacao e) {
        return new EstacaoDto(
                e.getIdEstacao(),
                e.getNome(),
                e.getLatitude(),
                e.getLongitude(),
                e.getMaxDocas(),
                List.of()
        );
    }

    public static void updateEntity(Estacao e, CriarEstacaoDto dto) {
        e.setNome(dto.nome());
        e.setLatitude(dto.latitude());
        e.setLongitude(dto.longitude());
        e.setMaxDocas(dto.maxDocas());
    }
}