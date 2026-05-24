package pt.ul.fc.css.urbanwheels.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.*;
import pt.ul.fc.css.urbanwheels.entities.TipoSubscricao;
import pt.ul.fc.css.urbanwheels.exceptions.*;
import pt.ul.fc.css.urbanwheels.services.UtilizadorService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UtilizadorController.class)
class UtilizadorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UtilizadorService utilizadorService;

    private ClienteDTO.GetClienteDTO clienteDTO;
    private AdministradorDTO.GetAdministradorDTO administradorDTO;

    @BeforeEach
    void setUp() {
        clienteDTO = new ClienteDTO.GetClienteDTO(
                1L,
                "Gabriel Cordeiro",
                "gabe@test.com",
                TipoSubscricao.OCASIONAL,
                "cliente",
                5
        );

        administradorDTO = new AdministradorDTO.GetAdministradorDTO(
                2L,
                "Admin Test",
                "admin@test.com",
                "admin",
                10
        );
    }

    // ==========================================
    // TESTES PARA CRIAR CLIENTE
    // ==========================================

    @Test
    void testCriarCliente_Success() throws Exception {
        // Arrange
        ClienteDTO.CriarClienteDTO createDTO = new ClienteDTO.CriarClienteDTO(
                "Gabriel Cordeiro",
                "gabe@test.com",
                "password123",
                TipoSubscricao.OCASIONAL
        );

        when(utilizadorService.adduser(any(ClienteDTO.CriarClienteDTO.class)))
                .thenReturn(clienteDTO);

        // Act & Assert
        mockMvc.perform(post("/api/users/addCliente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Gabriel Cordeiro"))
                .andExpect(jsonPath("$.email").value("gabe@test.com"))
                .andExpect(jsonPath("$.tipoSubscricao").value("OCASIONAL"))
                .andExpect(jsonPath("$.numeroViagens").value(5));
    }

    @Test
    void testCriarCliente_EmailAlreadyExists() throws Exception {
        // Arrange
        ClienteDTO.CriarClienteDTO createDTO = new ClienteDTO.CriarClienteDTO(
                "Gabriel Cordeiro",
                "gabe@test.com",
                "password123",
                TipoSubscricao.OCASIONAL
        );

        when(utilizadorService.adduser(any(ClienteDTO.CriarClienteDTO.class)))
                .thenThrow(new EmailAlreadyExistsException("gabe@test.com"));

        // Act & Assert
        mockMvc.perform(post("/api/users/addCliente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void testCriarCliente_ValidationError_EmptyName() throws Exception {
        // Arrange
        ClienteDTO.CriarClienteDTO createDTO = new ClienteDTO.CriarClienteDTO(
                "",
                "gabe@test.com",
                "password123",
                TipoSubscricao.OCASIONAL
        );

        // Act & Assert
        mockMvc.perform(post("/api/users/addCliente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCriarCliente_ValidationError_InvalidEmail() throws Exception {
        // Arrange
        ClienteDTO.CriarClienteDTO createDTO = new ClienteDTO.CriarClienteDTO(
                "Gabriel Cordeiro",
                "invalid-email",
                "password123",
                TipoSubscricao.OCASIONAL
        );

        // Act & Assert
        mockMvc.perform(post("/api/users/addCliente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCriarCliente_ValidationError_NullSubscription() throws Exception {
        // Arrange
        String jsonWithNull = """
                {
                    "nome": "Gabriel Cordeiro",
                    "email": "gabe@test.com",
                    "password": "password123",
                    "tipoSubscricao": null
                }
                """;

        // Act & Assert
        mockMvc.perform(post("/api/users/addCliente")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonWithNull))
                .andExpect(status().isBadRequest());
    }

    // ==========================================
    // TESTES PARA CRIAR ADMINISTRADOR
    // ==========================================

    @Test
    void testCriarAdministrador_Success() throws Exception {
        // Arrange
        AdministradorDTO.CriarAdministradorDTO createDTO = new AdministradorDTO.CriarAdministradorDTO(
                "Admin Test",
                "admin@test.com",
                "password123"
        );

        when(utilizadorService.adduser(any(AdministradorDTO.CriarAdministradorDTO.class)))
                .thenReturn(administradorDTO);

        // Act & Assert
        mockMvc.perform(post("/api/users/addAdministrador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nome").value("Admin Test"))
                .andExpect(jsonPath("$.email").value("admin@test.com"))
                .andExpect(jsonPath("$.numeroManutencoes").value(10));
    }

    @Test
    void testCriarAdministrador_EmailAlreadyExists() throws Exception {
        // Arrange
        AdministradorDTO.CriarAdministradorDTO createDTO = new AdministradorDTO.CriarAdministradorDTO(
                "Admin Test",
                "admin@test.com",
                "password123"
        );

        when(utilizadorService.adduser(any(AdministradorDTO.CriarAdministradorDTO.class)))
                .thenThrow(new EmailAlreadyExistsException("admin@test.com"));

        // Act & Assert
        mockMvc.perform(post("/api/users/addAdministrador")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isConflict());
    }

    // ==========================================
    // TESTES PARA GET DETALHES
    // ==========================================

    @Test
    void testDetalhes_ClienteFound() throws Exception {
        // Arrange
        ClienteDTO.ClienteDetalhesDTO detalhesDTO = new ClienteDTO.ClienteDetalhesDTO(
                1L,
                "Gabriel Cordeiro",
                "gabe@test.com",
                TipoSubscricao.OCASIONAL,
                "Cliente",
                List.of()
        );

        when(utilizadorService.getDetalhes(1L)).thenReturn(detalhesDTO);

        // Act & Assert
        mockMvc.perform(get("/api/users/detalhes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Gabriel Cordeiro"))
                .andExpect(jsonPath("$.email").value("gabe@test.com"));
    }

    @Test
    void testDetalhes_AdminFound() throws Exception {
        // Arrange
        AdministradorDTO.AdministradorDetalhesDTO detalhesDTO = new AdministradorDTO.AdministradorDetalhesDTO(
                2L,
                "Admin Test",
                "admin@test.com",
                "Administrador",
                List.of()
        );

        when(utilizadorService.getDetalhes(2L)).thenReturn(detalhesDTO);

        // Act & Assert
        mockMvc.perform(get("/api/users/detalhes/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.nome").value("Admin Test"))
                .andExpect(jsonPath("$.email").value("admin@test.com"));
    }

    @Test
    void testDetalhes_UserNotFound() throws Exception {
        // Arrange
        when(utilizadorService.getDetalhes(999L))
                .thenThrow(new UserNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/api/users/detalhes/999"))
                .andExpect(status().isNotFound());
    }

    // ==========================================
    // TESTES PARA GET TODOS
    // ==========================================

    @Test
    void testObterTodos_Success() throws Exception {
        // Arrange
        TodosUtilizadoresDTO todosDTO = new TodosUtilizadoresDTO(
                List.of(clienteDTO),
                List.of(administradorDTO)
        );

        when(utilizadorService.getTodos()).thenReturn(todosDTO);

        // Act & Assert
        mockMvc.perform(get("/api/users/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientes").isArray())
                .andExpect(jsonPath("$.clientes[0].nome").value("Gabriel Cordeiro"))
                .andExpect(jsonPath("$.administradores").isArray())
                .andExpect(jsonPath("$.administradores[0].nome").value("Admin Test"));
    }

    // ==========================================
    // TESTES PARA MAIS VIAGENS
    // ==========================================

    @Test
    void testClientesMaisViagens_Success() throws Exception {
        // Arrange
        ClienteDTO.ClientesMaisViagensDTO resultDTO = new ClienteDTO.ClientesMaisViagensDTO(
                List.of(clienteDTO),
                15
        );

        when(utilizadorService.clientesComMaisViagens(5)).thenReturn(resultDTO);

        // Act & Assert
        mockMvc.perform(get("/api/users/mais-viagens/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroViagens").value(15))
                .andExpect(jsonPath("$.clientes").isArray())
                .andExpect(jsonPath("$.clientes[0].nome").value("Gabriel Cordeiro"));
    }

    @Test
    void testClientesMaisViagens_InvalidMonth() throws Exception {
        // Act & Assert - Mês inválido (0)
        mockMvc.perform(get("/api/users/mais-viagens/0"))
                .andExpect(status().isBadRequest());

        // Act & Assert - Mês inválido (13)
        mockMvc.perform(get("/api/users/mais-viagens/13"))
                .andExpect(status().isBadRequest());
    }

    // ==========================================
    // TESTES PARA MAIS MANUTENÇÕES
    // ==========================================

    @Test
    void testAdministradoresMaisManotencoes_Success() throws Exception {
        // Arrange
        AdministradorDTO.AdminMaisManotencoesDTO resultDTO = new AdministradorDTO.AdminMaisManotencoesDTO(
                List.of(administradorDTO),
                20
        );

        when(utilizadorService.AdminComMaisManotencoes(6)).thenReturn(resultDTO);

        // Act & Assert
        mockMvc.perform(get("/api/users/mais-manotencoes/6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroManotencoes").value(20))
                .andExpect(jsonPath("$.administradores").isArray())
                .andExpect(jsonPath("$.administradores[0].nome").value("Admin Test"));
    }

    @Test
    void testAdministradoresMaisManotencoes_InvalidMonth() throws Exception {
        // Act & Assert - Mês inválido (-1)
        mockMvc.perform(get("/api/users/mais-manotencoes/-1"))
                .andExpect(status().isBadRequest());

        // Act & Assert - Mês inválido (14)
        mockMvc.perform(get("/api/users/mais-manotencoes/14"))
                .andExpect(status().isBadRequest());
    }
}
