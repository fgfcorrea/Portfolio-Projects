package pt.ul.fc.css.urbanwheels;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import pt.ul.fc.css.urbanwheels.services.UtilizadorService;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.CriarAdministradorDTO;

@SpringBootApplication
public class SaleSysApplication implements CommandLineRunner {

    @Autowired
    private UtilizadorService utilizadorService;

    public static void main(String[] args) {
        SpringApplication.run(SaleSysApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        //CriarClienteDTO c = new CriarClienteDTO("Gabe", "gabe@teste.com","abc123" ,TipoSubscricao.ANUAL);
        //utilizadorController.criarCliente(c);
        //System.out.println("Clitente novo");

        CriarAdministradorDTO a = new CriarAdministradorDTO("admin" , "admin@teste.com" , "admin");
        utilizadorService.adduser(a);
        System.out.println("Administrador novo");
}
}
