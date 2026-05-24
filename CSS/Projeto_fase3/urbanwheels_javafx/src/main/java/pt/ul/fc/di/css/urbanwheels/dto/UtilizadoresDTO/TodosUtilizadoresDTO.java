package pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO;

import java.util.List;

public record TodosUtilizadoresDTO(
    List<ClienteDTO.GetClienteDTO> clientes,
    List<AdministradorDTO.GetAdministradorDTO> administradores
) {}
