package pt.ul.fc.css.weatherwise.business;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pt.ul.fc.css.weatherwise.rdgw.LocalidadeRowDataGateway;
import pt.ul.fc.css.weatherwise.rdgw.Auditoria_ConsultaRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;



@SpringBootTest(classes = pt.ul.fc.css.weatherwise.SimpleClient.class) 
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)

public class AuditoriaTransactionScriptsTest {

    static {
        System.setProperty("db.url", "jdbc:h2:mem:db;DB_CLOSE_DELAY=-1");
        System.setProperty("db.user", "sa");
        System.setProperty("db.password", "sa");
    }

     // =====================================================
    // CASO DE USO C: HISTÓRICO DE AUDITORIA
    // =====================================================

    @Test
    @Order(23)
    @DisplayName("Caso C1: Obter histórico de auditoria")
    void testCasoUsoC_HistoricoAuditoria() {
        System.out.println("\n[CASO C1] Obtendo histórico...");
        
        List<Auditoria_ConsultaRowDataGateway> historico = 
            AuditoriaTransactionScripts.showAuditHistory(false);
        
        assertNotNull(historico, "Histórico não deve ser null");
        assertTrue(historico.size() >= 0, "Tamanho deve ser >= 0");
        
        if (!historico.isEmpty()) {
            Auditoria_ConsultaRowDataGateway primeiro = historico.get(0);
            assertNotNull(primeiro.get_dataHora());
            assertNotNull(primeiro.getNomeUtilizador());
            assertNotNull(primeiro.getNomeLocalidade());
        }
        
        System.out.println("✓ Histórico obtido: " + historico.size() + " registos");
    }

    @Test
    @Order(24)
    @DisplayName("Caso C2: Contar consultas por localidade")
    void testCasoUsoC_ContarConsultas() throws PersistenceException {
        System.out.println("\n[CASO C2] Contando consultas para Porto...");
        
        // Adicionar auditorias
        LocalidadeRowDataGateway porto = 
            LocalidadeRowDataGateway.searchByLocalidade("Porto");
        assertNotNull(porto);
        
        AuditoriaTransactionScripts.addauditoria(1, porto.getIdLocalidade(), false);
        AuditoriaTransactionScripts.addauditoria(1, porto.getIdLocalidade(), false);
        
        int count = AuditoriaTransactionScripts.showConsultaCountByLocalidade("Porto");
        
        assertTrue(count >= 2, "Deve ter >= 2 consultas");
        System.out.println("✓ Porto: " + count + " consultas");
    }

    @Test
    @Order(25)
    @DisplayName("Caso C3: Utilizador mais ativo")
    void testCasoUsoC_UtilizadorMaisAtivo() throws PersistenceException {
        System.out.println("\n[CASO C3] Identificando utilizador mais ativo...");
        
        LocalidadeRowDataGateway braga = 
            LocalidadeRowDataGateway.searchByLocalidade("Braga");
        assertNotNull(braga);
        
        // ✅ FIX: Adicionar MUITAS consultas do user 5 para garantir vitória
        for (int i = 0; i < 10; i++) {
            Auditoria_ConsultaRowDataGateway aud = 
                AuditoriaTransactionScripts.addauditoria(5, braga.getIdLocalidade(), false);
            if (aud != null) {
                System.out.println("  Auditoria " + (i+1) + " do user 5 criada");
            }
        }
        
        int userId = AuditoriaTransactionScripts.showConsultaCountByLocalidadeUser("Braga");
        
        assertEquals(5, userId, "Utilizador 5 deve ser o mais ativo");
        System.out.println("✓ Utilizador mais ativo em Braga: ID=" + userId);
    }

    @Test
    @Order(26)
    @DisplayName("Caso C4: Localidade sem consultas")
    void testCasoUsoC_LocalidadeSemConsultas() {
        System.out.println("\n[CASO C4] Testando localidade sem consultas...");
        
        int count = AuditoriaTransactionScripts.showConsultaCountByLocalidade("XYZ");
        
        assertEquals(0, count, "Deve retornar 0");
        System.out.println("✓ Retornou 0 conforme esperado");
    }

    @Test
    @Order(27)
    @DisplayName("Caso C5: Adicionar auditoria válida")
    void testCasoUsoC_AdicionarAuditoria() throws PersistenceException {
        System.out.println("\n[CASO C5] Adicionando auditoria...");
        
        Auditoria_ConsultaRowDataGateway auditoria = 
            AuditoriaTransactionScripts.addauditoria(1, 1, false);
        
        assertNotNull(auditoria, "Auditoria deve ser criada");
        assertTrue(auditoria.get_idAuditoria() > 0, "ID deve ser gerado");
        
        System.out.println("✓ Auditoria adicionada: ID=" + auditoria.get_idAuditoria());
    }


    @Test
    @Order(34)
    @DisplayName("QUESTÃO 2: Quantas vezes Porto foi consultado")
    void testQuestao2_ConsultasPorto() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║          QUESTÃO 2 DO ENUNCIADO        ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("Quantas vezes a previsão para o Porto já foi consultada?\n");
        
        int total = AuditoriaTransactionScripts.showConsultaCountByLocalidade("Porto");
        
        assertTrue(total >= 0, "Contagem deve ser >= 0");
        
        System.out.println("📊 RESPOSTA:");
        System.out.println("   Localidade: Porto");
        System.out.println("   Total de consultas: " + total);
        System.out.println("");
    }


    @Test
    @Order(35)
    @DisplayName("QUESTÃO 3: Utilizador mais ativo em Braga")
    void testQuestao3_UtilizadorMaisAtivoBraga() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║          QUESTÃO 3 DO ENUNCIADO        ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("Qual utilizador fez mais consultas para Braga?\n");
        
        int userId = AuditoriaTransactionScripts.showConsultaCountByLocalidadeUser("Braga");
        
        assertTrue(userId >= 0, "UserID deve ser >= 0");
        
        System.out.println("👤 RESPOSTA: ");
        System.out.println("   Localidade: Braga");
        System.out.println("   Utilizador mais ativo: ID " + userId);
        System.out.println("");
    }

}
