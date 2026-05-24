package pt.ul.fc.di.css.javafx.session;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.GetClienteDTO;

public class SessaoCliente {
    private static SessaoCliente instancia = new SessaoCliente();
    
    private GetClienteDTO utilizadorLogado;
    private String tipo; 

    private SessaoCliente() {}

    public static SessaoCliente getInstancia() {
        return instancia;
    }

    public void iniciarSessao(GetClienteDTO cliente) {
        this.utilizadorLogado = cliente;
        this.tipo = "cliente";
    }

    public void encerrarSessao() {
        this.utilizadorLogado = null;
        this.tipo = null;
    }

    public boolean estaLogado() {
        return utilizadorLogado != null;
    }

    public GetClienteDTO getUtilizadorLogado() {
        return utilizadorLogado;
    }

    public String getTipo() {
        return tipo;
    }
}
