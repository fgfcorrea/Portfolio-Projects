package pt.ul.fc.css.weatherwise.rdgw;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;


 // =====================================================
    // TESTES ROW DATA GATEWAY - AUDITORIA
    // =====================================================

@SpringBootTest(classes = pt.ul.fc.css.weatherwise.SimpleClient.class) 
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class Auditoria_ConsultaRowDataGatewayTest {
    
    static {
        System.setProperty("db.url", "jdbc:h2:mem:db;DB_CLOSE_DELAY=-1");
        System.setProperty("db.user", "sa");
        System.setProperty("db.password", "sa");
    }


     @Test
    @Order(14)
    @DisplayName("RDG Auditoria: Utilizador mais ativo")
    void testAuditoriaUtilizadorMaisAtivo() throws PersistenceException {
        System.out.println("\n[RDG-A4] Identificando utilizador mais ativo...");
        
        // Inserir várias consultas
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(3, 2).insert();
        new Auditoria_ConsultaRowDataGateway(4, 2).insert();
        
        int userId = Auditoria_ConsultaRowDataGateway.getUserByLocalidadeUser(2);
        
        assertEquals(3, userId, "Utilizador 3 deve ser o mais ativo");
        System.out.println("✓ Utilizador mais ativo: ID=" + userId);
    }



    @Test
    @Order(11)
    @DisplayName("RDG Auditoria: Obter todas as auditorias")
    void testAuditoriaGetAll() throws PersistenceException {
        System.out.println("\n[RDG-A1] Obtendo todas as auditorias...");
        
        List<Auditoria_ConsultaRowDataGateway> auditorias = 
            Auditoria_ConsultaRowDataGateway.getAll_auditoria();
        
        assertNotNull(auditorias, "Lista não deve ser null");
        assertTrue(auditorias.size() >= 0, "Tamanho deve ser >= 0");
        
        System.out.println("✓ Total de auditorias: " + auditorias.size());
    }

    @Test
    @Order(12)
    @DisplayName("RDG Auditoria: Inserir nova auditoria")
    void testAuditoriaInserir() throws PersistenceException {
        System.out.println("\n[RDG-A2] Inserindo nova auditoria...");
        
        Auditoria_ConsultaRowDataGateway auditoria = 
            new Auditoria_ConsultaRowDataGateway(1, 1);
        
        Auditoria_ConsultaRowDataGateway resultado = auditoria.insert();
        
        assertNotNull(resultado, "Resultado não deve ser null");
        assertTrue(resultado.get_idAuditoria() > 0, "ID deve ser gerado");
        assertNotNull(resultado.get_dataHora(), "Data/hora deve ser gerada");
        
        System.out.println("✓ Auditoria ID=" + resultado.get_idAuditoria());
    }

    @Test
    @Order(13)
    @DisplayName("RDG Auditoria: Contar consultas por localidade")
    void testAuditoriaCountByLocalidade() throws PersistenceException {
        System.out.println("\n[RDG-A3] Contando consultas...");
        
        // Inserir auditorias de teste
        new Auditoria_ConsultaRowDataGateway(1, 1).insert();
        new Auditoria_ConsultaRowDataGateway(2, 1).insert();
        
        int count = Auditoria_ConsultaRowDataGateway.countConsultasByLocalidade(1);
        
        assertTrue(count >= 2, "Deve contar >= 2 consultas");
        System.out.println("✓ Total de consultas: " + count);
    }

   

    @Test
    @Order(15)
    @DisplayName("RDG Auditoria: Localidade sem registos")
    void testAuditoriaLocalidadeSemRegistos() throws PersistenceException {
        System.out.println("\n[RDG-A5] Testando localidade sem registos...");
        
        int count = Auditoria_ConsultaRowDataGateway.countConsultasByLocalidade(99999);
        
        assertEquals(0, count, "Deve retornar 0");
        System.out.println("✓ Retornou 0 conforme esperado");
    }

    @Test
    @Order(16)
    @DisplayName("RDG Auditoria: Validar getters e setters")
    void testAuditoriaGettersSetters() {
        System.out.println("\n[RDG-A6] Validando getters/setters...");
        
        Auditoria_ConsultaRowDataGateway auditoria = 
            new Auditoria_ConsultaRowDataGateway(5, 3);
        
        assertEquals(5, auditoria.getidUtilizador());
        assertEquals(3, auditoria.getidLocalidade());
        
        auditoria.setNomeUtilizador("João Silva");
        assertEquals("João Silva", auditoria.getNomeUtilizador());
        
        auditoria.setNomeLocalidade("Coimbra");
        assertEquals("Coimbra", auditoria.getNomeLocalidade());
        
        System.out.println("✓ Getters/Setters funcionam corretamente");
    }
}
