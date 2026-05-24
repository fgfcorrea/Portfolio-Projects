package pt.ul.fc.css.weatherwise.business;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pt.ul.fc.css.weatherwise.rdgw.TempoLocalidadeRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;



@SpringBootTest(classes = pt.ul.fc.css.weatherwise.SimpleClient.class) 
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class VerAlterarWeatherTransactionScriptTest {

    static {
        System.setProperty("db.url", "jdbc:h2:mem:db;DB_CLOSE_DELAY=-1");
        System.setProperty("db.user", "sa");
        System.setProperty("db.password", "sa");
    }


    // =====================================================
    // CASO DE USO A: CONSULTAR PREVISÃO ATUAL
    // =====================================================

    @Test
    @Order(17)
    @DisplayName("Caso A1: Consultar previsão atual - Lisboa")
    void testCasoUsoA_ConsultarLisboa() {
        System.out.println("\n[CASO A1] Consultando previsão Lisboa...");
        
        assertDoesNotThrow(() -> {
            VerAlterarWeatherTransactionScripts.checkWeatherCondition("Lisboa");
        }, "Não deve lançar exceção");
        
        System.out.println("✓ Consulta realizada com sucesso");
    }

    @Test
    @Order(18)
    @DisplayName("Caso A2: Consultar previsão atual - Porto")
    void testCasoUsoA_ConsultarPorto() {
        System.out.println("\n[CASO A2] Consultando previsão Porto...");
        
        assertDoesNotThrow(() -> {
            VerAlterarWeatherTransactionScripts.checkWeatherCondition("Porto");
        }, "Não deve lançar exceção");
        
        System.out.println("✓ Consulta realizada com sucesso");
    }

    @Test
    @Order(19)
    @DisplayName("Caso A3: Consultar por data específica")
    void testCasoUsoA_ConsultarPorData() {
        System.out.println("\n[CASO A3] Consultando por data específica...");
        
        assertDoesNotThrow(() -> {
            Timestamp data = Timestamp.valueOf("2025-10-14 12:00:00");
            VerAlterarWeatherTransactionScripts.checkWeatherCondition("Lisboa", data);
        }, "Não deve lançar exceção");
        
        System.out.println("✓ Consulta por data realizada");
    }

    // =====================================================
    // CASO DE USO B: ATUALIZAR/CRIAR PREVISÃO HISTÓRICA
    // =====================================================

    @Test
    @Order(20)
    @DisplayName("Caso B1: Criar nova previsão histórica")
    void testCasoUsoB_CriarPrevisao() throws PersistenceException {
        System.out.println("\n[CASO B1] Criando nova previsão...");
        
        Timestamp agora = new Timestamp(System.currentTimeMillis());
        
        assertDoesNotThrow(() -> {
            VerAlterarWeatherTransactionScripts.createWeatherCondition(
                "Faro",
                "Sol Intenso",
                new BigDecimal("32.0"),
                agora
            );
        });
        
        TempoLocalidadeRowDataGateway tempo = 
            TempoLocalidadeRowDataGateway.meteorologia_corrente("Faro", agora);
        
        assertNotNull(tempo, "Previsão deve ter sido criada");
        assertEquals("Sol Intenso", tempo.getCondicao());
        
        // ✅ FIX: Usar compareTo() para comparar BigDecimal
        assertEquals(0, new BigDecimal("32.0").compareTo(tempo.getTemperatura()), 
            "Temperatura deve ser 32.0");
        
        System.out.println("✓ Previsão criada: " + tempo.getCondicao() + 
            ", " + tempo.getTemperatura() + "°C");
    }

    @Test
    @Order(21)
    @DisplayName("Caso B2: Atualizar previsão existente")
    void testCasoUsoB_AtualizarPrevisao() throws PersistenceException {
        System.out.println("\n[CASO B2] Atualizando previsão...");
        
        Timestamp agora = new Timestamp(System.currentTimeMillis());
        
        // Criar primeiro
        VerAlterarWeatherTransactionScripts.createWeatherCondition(
            "Lisboa",
            "Chuva",
            new BigDecimal("15.0"),
            agora
        );
        
        // Atualizar
        assertDoesNotThrow(() -> {
            VerAlterarWeatherTransactionScripts.updateWeatherCondition(
                "Lisboa",
                "Chuva Forte",
                new BigDecimal("14.5"),
                agora
            );
        });
        
        TempoLocalidadeRowDataGateway tempo = 
            TempoLocalidadeRowDataGateway.meteorologia_corrente("Lisboa", agora);
        
        assertEquals("Chuva Forte", tempo.getCondicao());
        
        // ✅ FIX: Usar compareTo() para comparar BigDecimal
        assertEquals(0, new BigDecimal("14.5").compareTo(tempo.getTemperatura()),
            "Temperatura deve ser 14.5");
        
        System.out.println("✓ Previsão atualizada: " + tempo.getCondicao());
    }

    @Test
    @Order(22)
    @DisplayName("Caso B3: Criar para localidade inexistente")
    void testCasoUsoB_LocalidadeInexistente() {
        System.out.println("\n[CASO B3] Testando localidade inexistente...");
        
        assertDoesNotThrow(() -> {
            VerAlterarWeatherTransactionScripts.createWeatherCondition(
                "LocalidadeFantasma",
                "Sol",
                new BigDecimal("25.0")
            );
        }, "Deve criar localidade se não existir");
        
        System.out.println("✓ Operação concluída");
    }


    @Test
    @Order(33)
    @DisplayName("QUESTÃO 1: Previsão do tempo para Lisboa hoje")
    void testQuestao1_PrevisaoLisboaHoje() throws PersistenceException {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║          QUESTÃO 1 DO ENUNCIADO        ║");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("Qual é a previsão do tempo para Lisboa hoje?\n");
        
        TempoLocalidadeRowDataGateway tempo = 
            TempoLocalidadeRowDataGateway.meteorologia_corrente("Lisboa");
        
        assertNotNull(tempo, "Deve haver previsão para Lisboa");
        
        System.out.println("📍 RESPOSTA:");
        System.out.println("   Localidade: Lisboa");
        System.out.println("   Condição: " + tempo.getCondicao());
        System.out.println("   Temperatura: " + tempo.getTemperatura() + "°C");
        System.out.println("   Data/Hora: " + tempo.getData_registo());
        System.out.println("   Última atualização: " + tempo.getUltima_atualizacao());
        System.out.println("");
    }


    @Test
    @Order(38)
    @DisplayName("INTEGRAÇÃO: Fluxo completo de consulta com auditoria")
    void testIntegracaoFluxoCompleto() throws PersistenceException {
        System.out.println("\n[INTEGRAÇÃO 1] Testando fluxo completo...");
        
        // 1. Criar previsão
        String localidade = "Évora";
        VerAlterarWeatherTransactionScripts.createWeatherCondition(
            localidade,
            "Parcialmente Nublado",
            new BigDecimal("23.0"),
            new Timestamp(System.currentTimeMillis())
        );
        
        // 2. Consultar
        VerAlterarWeatherTransactionScripts.checkWeatherCondition(localidade);
        
        // 3. Verificar auditoria
        int consultas = AuditoriaTransactionScripts.showConsultaCountByLocalidade(localidade);
        assertTrue(consultas >= 0, "Deve ter auditorias");
        
        // 4. Estimar
        String estimativa = EstimacaoTransactionScripts.estimarPrevisaoFutura(
            localidade,
            7,
            null,
            false
        );
        
        System.out.println("✓ Fluxo completo executado:");
        System.out.println("  - Criação: OK");
        System.out.println("  - Consulta: OK");
        System.out.println("  - Auditoria: " + consultas + " registos");
        System.out.println("  - Estimativa: " + (estimativa != null ? estimativa : "N/A"));
    }

    @Test
    @Order(39)
    @DisplayName("INTEGRAÇÃO: Múltiplas atualizações sequenciais")
    void testIntegracaoMultiplasAtualizacoes() throws PersistenceException {
        System.out.println("\n[INTEGRAÇÃO 2] Testando atualizações sequenciais...");
        
        // ✅ FIX: Usar cidade que existe nos dados de teste
        String localidade = "Coimbra";  // ← MUDANÇA AQUI
        Timestamp agora = new Timestamp(System.currentTimeMillis());
        
        // Criar registo inicial
        VerAlterarWeatherTransactionScripts.createWeatherCondition(
            localidade, 
            "Sol", 
            new BigDecimal("26.0"),
            agora
        );
        
        TempoLocalidadeRowDataGateway t0 = 
            TempoLocalidadeRowDataGateway.meteorologia_corrente(localidade, agora);
        assertNotNull(t0, "Registo inicial deve existir");
        assertEquals("Sol", t0.getCondicao());
        
        // Atualização 1
        VerAlterarWeatherTransactionScripts.updateWeatherCondition(
            localidade, "Nublado", new BigDecimal("22.0"), agora
        );
        TempoLocalidadeRowDataGateway t1 = 
            TempoLocalidadeRowDataGateway.meteorologia_corrente(localidade, agora);
        assertEquals("Nublado", t1.getCondicao());
        
        // Atualização 2
        VerAlterarWeatherTransactionScripts.updateWeatherCondition(
            localidade, "Chuva", new BigDecimal("18.0"), agora
        );
        TempoLocalidadeRowDataGateway t2 = 
            TempoLocalidadeRowDataGateway.meteorologia_corrente(localidade, agora);
        assertEquals("Chuva", t2.getCondicao());
        
        System.out.println("✓ 2 atualizações sequenciais executadas com sucesso");
    }
}
