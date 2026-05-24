package pt.ul.fc.css.urbanwheels.utils;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.GetAdministradorDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.GetClienteDTO;

public class LoggerUser {
    private final GetAdministradorDTO administrador;
    private final GetClienteDTO cliente;

    public LoggerUser(GetAdministradorDTO administrador) {
        this.administrador = administrador;
        this.cliente = null;
    }
     public LoggerUser(GetClienteDTO cliente) {
        this.cliente = cliente;
        this.administrador = null;

    }
    
    public static LoggerUser fromAdministrador(GetAdministradorDTO administrador) {
        return new LoggerUser(administrador);
    }
    public static LoggerUser fromCiente(GetClienteDTO cliente) {
        return new LoggerUser(cliente);
    }

    public boolean isAdm() {
        return this.administrador != null;
    }
    public boolean isCliente() {
        return this.cliente != null;
    }

    public GetAdministradorDTO getAdin() {
        return this.administrador;
    }

    public GetClienteDTO getCliente() {
        return this.cliente;
    }

    public String routeUser() {
        if(this.isAdm()) {
            return "redirect:/web/users/administradores/detalhes/" + this.getAdin().id();
            }
            return "redirect:/web/users/clientes/detalhes/" + this.getCliente().id();
            
    }

}
