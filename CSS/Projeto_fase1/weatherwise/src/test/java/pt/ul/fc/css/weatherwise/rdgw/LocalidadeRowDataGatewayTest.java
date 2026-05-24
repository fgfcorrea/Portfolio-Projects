package pt.ul.fc.css.weatherwise.rdgw;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;

 // =====================================================
    // TESTES ROW DATA GATEWAY - LOCALIDADE
    // =====================================================

@SpringBootTest(classes = pt.ul.fc.css.weatherwise.SimpleClient.class) 
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LocalidadeRowDataGatewayTest {

 static {
        System.setProperty("db.url", "jdbc:h2:mem:db;DB_CLOSE_DELAY=-1");
        System.setProperty("db.user", "sa");
        System.setProperty("db.password", "sa");
    }


     @Test
    @Order(1)
    @DisplayName("RDG Localidade: Buscar por ID existente")
    void testLocalidadeSearchById_Existente() throws PersistenceException {
        System.out.println("\n[RDG-L1] Testando busca por ID...");
        
        LocalidadeRowDataGateway localidade = 
            LocalidadeRowDataGateway.searchByid(1);
        
        assertNotNull(localidade, "Localidade ID=1 deve existir");
        assertEquals("Lisboa", localidade.getNome());
        assertNotNull(localidade.getLatitude());
        assertNotNull(localidade.getLongitude());
        assertTrue(localidade.getIdLocalidade() > 0);
        
        System.out.println("✓ Lisboa encontrada: " + localidade.getLatitude() + 
            ", " + localidade.getLongitude());
    }

    @Test
    @Order(2)
    @DisplayName("RDG Localidade: Buscar por ID inexistente")
    void testLocalidadeSearchById_Inexistente() throws PersistenceException {
        System.out.println("\n[RDG-L2] Testando ID inexistente...");
        
        LocalidadeRowDataGateway localidade = 
            LocalidadeRowDataGateway.searchByid(99999);
        
        assertNull(localidade, "ID inexistente deve retornar null");
        System.out.println("✓ Retornou null conforme esperado");
    }

    @Test
    @Order(3)
    @DisplayName("RDG Localidade: Buscar por nome existente")
    void testLocalidadeSearchByName_Existente() throws PersistenceException {
        System.out.println("\n[RDG-L3] Testando busca por nome...");
        
        LocalidadeRowDataGateway localidade = 
            LocalidadeRowDataGateway.searchByLocalidade("Porto");
        
        assertNotNull(localidade, "Porto deve existir");
        assertEquals("Porto", localidade.getNome());
        assertTrue(localidade.getIdLocalidade() > 0);
        
        System.out.println("✓ Porto: ID=" + localidade.getIdLocalidade());
    }

    @Test
    @Order(4)
    @DisplayName("RDG Localidade: Buscar por nome inexistente")
    void testLocalidadeSearchByName_Inexistente() throws PersistenceException {
        System.out.println("\n[RDG-L4] Testando nome inexistente...");
        
        LocalidadeRowDataGateway localidade = 
            LocalidadeRowDataGateway.searchByLocalidade("CidadeFantasma");
        
        assertNull(localidade, "Nome inexistente deve retornar null");
        System.out.println("✓ Retornou null conforme esperado");
    }

    @Test
    @Order(5)
    @DisplayName("RDG Localidade: Validar getters e setters")
    void testLocalidadeGettersSetters() {
        System.out.println("\n[RDG-L5] Validando getters/setters...");
        
        LocalidadeRowDataGateway loc = new LocalidadeRowDataGateway(
            "Setúbal",
            new BigDecimal("38.5244"),
            new BigDecimal("-8.8882")
        );
        
        assertEquals("Setúbal", loc.getNome());
        assertEquals(new BigDecimal("38.5244"), loc.getLatitude());
        assertEquals(new BigDecimal("-8.8882"), loc.getLongitude());
        
        loc.setNome("Setúbal Modificado");
        assertEquals("Setúbal Modificado", loc.getNome());
        
        System.out.println("✓ Getters/Setters funcionam corretamente");
    }


}
