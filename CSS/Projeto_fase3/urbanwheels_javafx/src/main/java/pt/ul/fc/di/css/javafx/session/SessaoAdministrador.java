package pt.ul.fc.di.css.javafx.session;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.GetAdministradorDTO;

/**
 * Gerencia a sessão do Administrador logado na aplicação JavaFX
 */
public class SessaoAdministrador {
    
    private static SessaoAdministrador instancia;
    private GetAdministradorDTO utilizadorLogado;
    
    private SessaoAdministrador() {}
    
    public static SessaoAdministrador getInstancia() {
        if (instancia == null) {
            instancia = new SessaoAdministrador();
        }
        return instancia;
    }
    
    public void iniciarSessao(GetAdministradorDTO administrador) {
        this.utilizadorLogado = administrador;
    }
    
    public void encerrarSessao() {
        this.utilizadorLogado = null;
    }
    
    public GetAdministradorDTO getUtilizadorLogado() {
        return utilizadorLogado;
    }
    
    public boolean estaLogado() {
        return utilizadorLogado != null;
    }
}