package pt.ul.fc.css.urbanwheels.utils;

import jakarta.servlet.http.HttpSession;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.GetAdministradorDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.GetClienteDTO;

public class SessionUtils {

public static  GetAdministradorDTO getAdmin(HttpSession session) {
    Object adminSessao = session.getAttribute("admin");
    if(adminSessao == null) {
        return null;
    }
    GetAdministradorDTO adminLogado = (GetAdministradorDTO) adminSessao;
    return adminLogado;
        
}
public static GetClienteDTO getCliente(HttpSession session) {
Object clienteSessao = session.getAttribute("cliente");
if (clienteSessao == null) {
    return null;

}
 GetClienteDTO clienteLogado = (GetClienteDTO) clienteSessao;
 return clienteLogado;
    
}

public static LoggerUser isLog(HttpSession session) {
    if (getAdmin(session) != null) {
        System.out.println("ADMIN");
        return LoggerUser.fromAdministrador(getAdmin(session));
    }
    else if(getCliente(session) != null) {
        return LoggerUser.fromCiente(getCliente(session));
    }
    System.out.println("NOT ADMIN");
    return null;
}

public static LoggerUser createSession(HttpSession session, String tipo, Object obj) {
        session.setAttribute(tipo, obj);
        return isLog(session);
}

}
