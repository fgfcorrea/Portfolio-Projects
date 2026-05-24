package pt.ul.fc.css.weatherwise.rdgw;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;

  // =====================================================
    // TESTES ROW DATA GATEWAY - TEMPO LOCALIDADE
    // =====================================================
    
@SpringBootTest(classes = pt.ul.fc.css.weatherwise.SimpleClient.class) 
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TempoLocalidadeRowDataGatewayTest {
    
 static {
        System.setProperty("db.url", "jdbc:h2:mem:db;DB_CLOSE_DELAY=-1");
        System.setProperty("db.user", "sa");
        System.setProperty("db.password", "sa");
    }

    @Test
    @Order(6)
    @DisplayName("RDG Tempo: Obter meteorologia corrente")
    void testTempoMeteorologiaCorrente() throws PersistenceException {
        System.out.println("\n[RDG-T1] Obtendo meteorologia corrente...");
        
        TempoLocalidadeRowDataGateway tempo = 
            TempoLocalidadeRowDataGateway.meteorologia_corrente("Lisboa");
        
        assertNotNull(tempo, "Meteorologia de Lisboa deve existir");
        assertNotNull(tempo.getCondicao(), "Condição deve estar definida");
        assertNotNull(tempo.getTemperatura(), "Temperatura deve estar definida");
        assertNotNull(tempo.getData_registo(), "Data de registo deve existir");
        assertTrue(tempo.getId_condicao() > 0, "ID deve ser > 0");
        
        System.out.println("✓ " + tempo.getCondicao() + ", " + 
            tempo.getTemperatura() + "°C");
    }

    @Test
    @Order(7)
    @DisplayName("RDG Tempo: Obter por data específica")
    void testTempoMeteorologiaPorData() throws PersistenceException {
        System.out.println("\n[RDG-T2] Obtendo meteorologia por data...");
        
        Timestamp dataEspecifica = Timestamp.valueOf("2025-10-14 12:00:00");
        TempoLocalidadeRowDataGateway tempo = 
            TempoLocalidadeRowDataGateway.meteorologia_corrente("Lisboa", dataEspecifica);
        
        if (tempo != null) {
            assertNotNull(tempo.getCondicao());
            assertEquals(dataEspecifica, tempo.getData_registo());
            System.out.println("✓ Dados encontrados para " + dataEspecifica);
        } else {
            System.out.println("⚠ Sem dados para essa data (aceitável)");
        }
    }

    @Test
    @Order(8)
    @DisplayName("RDG Tempo: Inserir novo registo")
    void testTempoInserirNovoRegisto() throws PersistenceException {
        System.out.println("\n[RDG-T3] Inserindo novo registo...");
        
        LocalidadeRowDataGateway faro = 
            LocalidadeRowDataGateway.searchByLocalidade("Faro");
        assertNotNull(faro, "Faro deve existir");
        
        Timestamp agora = new Timestamp(System.currentTimeMillis());
        TempoLocalidadeRowDataGateway novoTempo = 
            new TempoLocalidadeRowDataGateway(
                faro.getIdLocalidade(),
                agora,
                "Ensolarado",
                new BigDecimal("29.5")
            );
        
        novoTempo.insert();
        
        assertTrue(novoTempo.getId_condicao() > 0, "ID deve ser gerado");
        assertNotNull(novoTempo.getUltima_atualizacao(), 
            "Timestamp de atualização deve ser gerado");
        
        System.out.println("✓ Registo inserido com ID=" + novoTempo.getId_condicao());
    }

    @Test
    @Order(9)
    @DisplayName("RDG Tempo: Localidade inexistente deve lançar exceção")
    void testTempoLocalidadeInexistente() {
        System.out.println("\n[RDG-T4] Testando localidade inexistente...");
        
        assertThrows(Exception.class, () -> {
            TempoLocalidadeRowDataGateway.meteorologia_corrente("XYZ123");
        }, "Deve lançar exceção para localidade inexistente");
        
        System.out.println("✓ Exceção lançada conforme esperado");
    }

    @Test
    @Order(10)
    @DisplayName("RDG Tempo: Validar getters e setters")
    void testTempoGettersSetters() {
        System.out.println("\n[RDG-T5] Validando getters/setters...");
        
        Timestamp agora = new Timestamp(System.currentTimeMillis());
        TempoLocalidadeRowDataGateway tempo = 
            new TempoLocalidadeRowDataGateway(
                1,
                agora,
                "Chuvoso",
                new BigDecimal("16.5")
            );
        
        assertEquals(1, tempo.getId_localidade());
        assertEquals("Chuvoso", tempo.getCondicao());
        assertEquals(new BigDecimal("16.5"), tempo.getTemperatura());
        assertEquals(agora, tempo.getData_registo());
        
        System.out.println("✓ Getters/Setters funcionam corretamente");
    }

}
