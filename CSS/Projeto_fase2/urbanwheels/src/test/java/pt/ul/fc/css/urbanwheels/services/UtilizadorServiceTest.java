package pt.ul.fc.css.urbanwheels.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.*;
import pt.ul.fc.css.urbanwheels.entities.*;
import pt.ul.fc.css.urbanwheels.exceptions.*;
import pt.ul.fc.css.urbanwheels.repositories.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UtilizadorServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private AdministradorRepository administradorRepository;

    @Mock
    private UtilizadorRepository utilizadorRepository;

    @Mock
    private ViagemRepository viagemRepository;

    @Mock
    private ManutencaoRepository manutencaoRepository;

    @InjectMocks
    private UtilizadorService utilizadorService;

    private Cliente clienteTeste;
    private Administrador administradorTeste;

    @BeforeEach
    void setUp() {
        clienteTeste = new Cliente("Gabriel Cordeiro", "gabe@test.com", "hashedPassword", TipoSubscricao.OCASIONAL);
        clienteTeste.setId(1L);

        administradorTeste = new Administrador("Admin Test", "admin@test.com", "hashedPassword");
        administradorTeste.setId(2L);
    }

    // ==========================================
    // TESTES PARA CRIAR CLIENTE
    // ==========================================

    @Test
    void testAddCliente_Success() {
        // Arrange
        ClienteDTO.CriarClienteDTO dto = new ClienteDTO.CriarClienteDTO(
                "Gabriel Cordeiro",
                "gabe@test.com",
                "password123",
                TipoSubscricao.OCASIONAL
        );

        when(utilizadorRepository.existsByEmail(dto.email())).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenReturn(clienteTeste);

        // Act
        ClienteDTO.GetClienteDTO result = utilizadorService.adduser(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Gabriel Cordeiro", result.nome());
        assertEquals("gabe@test.com", result.email());
        assertEquals(TipoSubscricao.OCASIONAL, result.tipoSubscricao());
        verify(clienteRepository, times(1)).save(any(Cliente.class));
    }

    @Test
    void testAddCliente_EmailAlreadyExists() {
        // Arrange
        ClienteDTO.CriarClienteDTO dto = new ClienteDTO.CriarClienteDTO(
                "Gabriel Cordeiro",
                "gabe@test.com",
                "password123",
                TipoSubscricao.OCASIONAL
        );

        when(utilizadorRepository.existsByEmail(dto.email())).thenReturn(true);

        // Act & Assert
        assertThrows(EmailAlreadyExistsException.class, () -> utilizadorService.adduser(dto));
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void testAddCliente_InvalidSubscriptionType() {
        // Arrange
        ClienteDTO.CriarClienteDTO dto = new ClienteDTO.CriarClienteDTO(
                "Gabriel Cordeiro",
                "gabe@test.com",
                "password123",
                null
        );

        when(utilizadorRepository.existsByEmail(dto.email())).thenReturn(false);

        // Act & Assert
        assertThrows(InvalidSubscriptionTypeException.class, () -> utilizadorService.adduser(dto));
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    // ==========================================
    // TESTES PARA CRIAR ADMINISTRADOR
    // ==========================================

    @Test
    void testAddAdministrador_Success() {
        // Arrange
        AdministradorDTO.CriarAdministradorDTO dto = new AdministradorDTO.CriarAdministradorDTO(
                "Admin Test",
                "admin@test.com",
                "password123"
        );

        when(utilizadorRepository.existsByEmail(dto.email())).thenReturn(false);
        when(administradorRepository.save(any(Administrador.class))).thenReturn(administradorTeste);

        // Act
        AdministradorDTO.GetAdministradorDTO result = utilizadorService.adduser(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Admin Test", result.nome());
        assertEquals("admin@test.com", result.email());
        verify(administradorRepository, times(1)).save(any(Administrador.class));
    }

    @Test
    void testAddAdministrador_EmailAlreadyExists() {
        // Arrange
        AdministradorDTO.CriarAdministradorDTO dto = new AdministradorDTO.CriarAdministradorDTO(
                "Admin Test",
                "admin@test.com",
                "password123"
        );

        when(utilizadorRepository.existsByEmail(dto.email())).thenReturn(true);

        // Act & Assert
        assertThrows(EmailAlreadyExistsException.class, () -> utilizadorService.adduser(dto));
        verify(administradorRepository, never()).save(any(Administrador.class));
    }

    // ==========================================
    // TESTES PARA GET DETALHES
    // ==========================================

    @Test
    void testGetDetalhes_Cliente() {
        // Arrange
        when(utilizadorRepository.findById(1L)).thenReturn(Optional.of(clienteTeste));

        // Act
        Object result = utilizadorService.getDetalhes(1L);

        // Assert
        assertNotNull(result);
        assertInstanceOf(ClienteDTO.ClienteDetalhesDTO.class, result);
        ClienteDTO.ClienteDetalhesDTO dto = (ClienteDTO.ClienteDetalhesDTO) result;
        assertEquals("Gabriel Cordeiro", dto.nome());
    }

    @Test
    void testGetDetalhes_Administrador() {
        // Arrange
        when(utilizadorRepository.findById(2L)).thenReturn(Optional.of(administradorTeste));

        // Act
        Object result = utilizadorService.getDetalhes(2L);

        // Assert
        assertNotNull(result);
        assertInstanceOf(AdministradorDTO.AdministradorDetalhesDTO.class, result);
        AdministradorDTO.AdministradorDetalhesDTO dto = (AdministradorDTO.AdministradorDetalhesDTO) result;
        assertEquals("Admin Test", dto.nome());
    }

    @Test
    void testGetDetalhes_UserNotFound() {
        // Arrange
        when(utilizadorRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> utilizadorService.getDetalhes(999L));
    }

    // ==========================================
    // TESTES PARA GET TODOS
    // ==========================================

    @Test
    void testGetTodos_Success() {
        // Arrange
        List<Cliente> clientes = List.of(clienteTeste);
        List<Administrador> administradores = List.of(administradorTeste);

        when(clienteRepository.findAll()).thenReturn(clientes);
        when(administradorRepository.findAll()).thenReturn(administradores);

        // Act
        TodosUtilizadoresDTO result = utilizadorService.getTodos();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.clientes().size());
        assertEquals(1, result.administradores().size());
        assertEquals("Gabriel Cordeiro", result.clientes().get(0).nome());
        assertEquals("Admin Test", result.administradores().get(0).nome());
    }

    @Test
    void testGetTodos_EmptyLists() {
        // Arrange
        when(clienteRepository.findAll()).thenReturn(List.of());
        when(administradorRepository.findAll()).thenReturn(List.of());

        // Act
        TodosUtilizadoresDTO result = utilizadorService.getTodos();

        // Assert
        assertNotNull(result);
        assertTrue(result.clientes().isEmpty());
        assertTrue(result.administradores().isEmpty());
    }

    // ==========================================
    // TESTES PARA CLIENTES COM MAIS VIAGENS
    // ==========================================

    @Test
    void testClientesComMaisViagens_Success() {
        // Arrange
        int mes = 5;
        List<Object[]> resultados = new ArrayList<>();
        resultados.add(new Object[]{1L, 10L});
        resultados.add(new Object[]{3L, 10L});

        Cliente cliente2 = new Cliente("Maria", "maria@test.com", "pass", TipoSubscricao.ANUAL);
        cliente2.setId(3L);

        when(viagemRepository.countViagensPorClienteNoMes(mes)).thenReturn(resultados);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTeste));
        when(clienteRepository.findById(3L)).thenReturn(Optional.of(cliente2));

        // Act
        ClienteDTO.ClientesMaisViagensDTO result = utilizadorService.clientesComMaisViagens(mes);

        // Assert
        assertNotNull(result);
        assertEquals(10, result.numeroViagens());
        assertEquals(2, result.clientes().size());
    }

    @Test
    void testClientesComMaisViagens_EmptyResult() {
        // Arrange
        int mes = 12;
        when(viagemRepository.countViagensPorClienteNoMes(mes)).thenReturn(List.of());

        // Act
        ClienteDTO.ClientesMaisViagensDTO result = utilizadorService.clientesComMaisViagens(mes);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.numeroViagens());
        assertTrue(result.clientes().isEmpty());
    }

    // ==========================================
    // TESTES PARA ADMINS COM MAIS MANUTENÇÕES
    // ==========================================

    @Test
    void testAdminComMaisManotencoes_Success() {
        // Arrange
        int mes = 6;
        List<Object[]> resultados = new ArrayList<>();
        resultados.add(new Object[]{2L, 15L});

        when(manutencaoRepository.countManotencoesNoMes(mes)).thenReturn(resultados);
        when(administradorRepository.findById(2L)).thenReturn(Optional.of(administradorTeste));

        // Act
        AdministradorDTO.AdminMaisManotencoesDTO result = utilizadorService.AdminComMaisManotencoes(mes);

        // Assert
        assertNotNull(result);
        assertEquals(15, result.numeroManotencoes());
        assertEquals(1, result.administradores().size());
        assertEquals("Admin Test", result.administradores().get(0).nome());
    }

    @Test
    void testAdminComMaisManotencoes_EmptyResult() {
        // Arrange
        int mes = 1;
        when(manutencaoRepository.countManotencoesNoMes(mes)).thenReturn(List.of());

        // Act
        AdministradorDTO.AdminMaisManotencoesDTO result = utilizadorService.AdminComMaisManotencoes(mes);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.numeroManotencoes());
        assertTrue(result.administradores().isEmpty());
    }

    // ==========================================
    // TESTE PARA EMAIL EXISTS
    // ==========================================

    @Test
    void testEmailExists_True() {
        // Arrange
        when(utilizadorRepository.existsByEmail("test@email.com")).thenReturn(true);

        // Act
        boolean result = utilizadorService.emailExists("test@email.com");

        // Assert
        assertTrue(result);
    }

    @Test
    void testEmailExists_False() {
        // Arrange
        when(utilizadorRepository.existsByEmail("novo@email.com")).thenReturn(false);

        // Act
        boolean result = utilizadorService.emailExists("novo@email.com");

        // Assert
        assertFalse(result);
    }
}