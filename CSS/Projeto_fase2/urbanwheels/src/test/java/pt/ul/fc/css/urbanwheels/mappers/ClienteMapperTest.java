package pt.ul.fc.css.urbanwheels.mappers;

import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.TipoSubscricao;

import static org.junit.jupiter.api.Assertions.*;

class ClienteMapperTest {

    // ==========================================
    // TESTES PARA CONVERSÃO DE DTO PARA ENTIDADE
    // ==========================================

    @Test
    void testFromCreateDTO_PasswordIsEncryptedWithBCrypt() {
        // Arrange
        String plainPassword = "mySecretPassword123";
        ClienteDTO.CriarClienteDTO dto = new ClienteDTO.CriarClienteDTO(
                "Gabriel Cordeiro",
                "gabe@test.com",
                plainPassword,
                TipoSubscricao.OCASIONAL
        );

        // Act
        Cliente cliente = ClienteMapper.fromCreateDTO(dto);

        // Assert
        assertNotNull(cliente);
        assertEquals("Gabriel Cordeiro", cliente.getNome());
        assertEquals("gabe@test.com", cliente.getEmail());
        assertEquals(TipoSubscricao.OCASIONAL, cliente.getTipoSubscricao());
        
        // Verifica que a senha NÃO é a senha em texto plano
        assertNotEquals(plainPassword, cliente.getPassword(),
                "A senha não deve estar em texto plano");
        
        // Verifica que a senha original pode ser validada com BCrypt
        assertTrue(BCrypt.checkpw(plainPassword, cliente.getPassword()),
                "A senha original deve validar com o hash BCrypt");
        
        // Verifica que uma senha incorreta NÃO valida
        assertFalse(BCrypt.checkpw("wrongPassword", cliente.getPassword()),
                "Uma senha incorreta não deve validar");
    }

    @Test
    void testFromCreateDTO_BCryptHashFormat() {
        // Arrange
        ClienteDTO.CriarClienteDTO dto = new ClienteDTO.CriarClienteDTO(
                "Maria Santos",
                "maria@test.com",
                "password456",
                TipoSubscricao.ANUAL
        );

        // Act
        Cliente cliente = ClienteMapper.fromCreateDTO(dto);

        // Assert
        String hashedPassword = cliente.getPassword();
        
        // BCrypt hash sempre começa com $2a$, $2b$ ou $2y$
        assertTrue(hashedPassword.startsWith("$2a$") || 
                   hashedPassword.startsWith("$2b$") || 
                   hashedPassword.startsWith("$2y$"),
                "O hash deve começar com o identificador BCrypt ($2a$, $2b$ ou $2y$)");
        
        // BCrypt hash tem sempre 60 caracteres
        assertEquals(60, hashedPassword.length(),
                "O hash BCrypt deve ter exatamente 60 caracteres");
        
        // Verifica o formato: $2a$10$[22 caracteres de salt][31 caracteres de hash]
        String[] parts = hashedPassword.split("\\$");
        assertEquals(4, parts.length, "O hash BCrypt deve ter 4 partes separadas por $");
        assertEquals("", parts[0], "Primeira parte deve ser vazia");
        assertTrue(parts[1].matches("2[aby]"), "Segunda parte deve ser 2a, 2b ou 2y");
        assertTrue(parts[2].matches("\\d{2}"), "Terceira parte deve ser o cost factor (2 dígitos)");
        assertEquals(53, parts[3].length(), "Quarta parte deve ter 53 caracteres (salt + hash)");
    }

    @Test
    void testFromCreateDTO_DifferentPasswordsProduceDifferentHashes() {
        // Arrange
        ClienteDTO.CriarClienteDTO dto1 = new ClienteDTO.CriarClienteDTO(
                "User 1", "user1@test.com", "password123", TipoSubscricao.OCASIONAL
        );
        ClienteDTO.CriarClienteDTO dto2 = new ClienteDTO.CriarClienteDTO(
                "User 2", "user2@test.com", "password456", TipoSubscricao.ANUAL
        );

        // Act
        Cliente cliente1 = ClienteMapper.fromCreateDTO(dto1);
        Cliente cliente2 = ClienteMapper.fromCreateDTO(dto2);

        // Assert
        assertNotEquals(cliente1.getPassword(), cliente2.getPassword(),
                "Senhas diferentes devem produzir hashes diferentes");
    }

    @Test
    void testFromCreateDTO_SamePasswordProducesDifferentHashesDueToSalt() {
        // Arrange - Mesma senha, mas hashes devem ser diferentes devido ao salt aleatório
        ClienteDTO.CriarClienteDTO dto1 = new ClienteDTO.CriarClienteDTO(
                "User 1", "user1@test.com", "samePassword", TipoSubscricao.OCASIONAL
        );
        ClienteDTO.CriarClienteDTO dto2 = new ClienteDTO.CriarClienteDTO(
                "User 2", "user2@test.com", "samePassword", TipoSubscricao.ANUAL
        );

        // Act
        Cliente cliente1 = ClienteMapper.fromCreateDTO(dto1);
        Cliente cliente2 = ClienteMapper.fromCreateDTO(dto2);

        // Assert
        assertNotEquals(cliente1.getPassword(), cliente2.getPassword(),
                "Mesma senha deve produzir hashes diferentes devido ao salt aleatório do BCrypt");
        
        // Mas ambas devem validar com a mesma senha original
        assertTrue(BCrypt.checkpw("samePassword", cliente1.getPassword()));
        assertTrue(BCrypt.checkpw("samePassword", cliente2.getPassword()));
    }

    @Test
    void testFromCreateDTO_WithDifferentSubscriptionTypes() {
        // Arrange & Act
        Cliente ocasional = ClienteMapper.fromCreateDTO(new ClienteDTO.CriarClienteDTO(
                "Cliente 1", "cliente1@test.com", "pass1", TipoSubscricao.OCASIONAL
        ));
        
        Cliente regular = ClienteMapper.fromCreateDTO(new ClienteDTO.CriarClienteDTO(
                "Cliente 2", "cliente2@test.com", "pass2", TipoSubscricao.ANUAL
        ));
        
        Cliente frequente = ClienteMapper.fromCreateDTO(new ClienteDTO.CriarClienteDTO(
                "Cliente 3", "cliente3@test.com", "pass3", TipoSubscricao.OCASIONAL
        ));

        // Assert
        assertEquals(TipoSubscricao.OCASIONAL, ocasional.getTipoSubscricao());
        assertEquals(TipoSubscricao.ANUAL, regular.getTipoSubscricao());
        assertEquals(TipoSubscricao.OCASIONAL, frequente.getTipoSubscricao());
        
        // Todas as senhas devem estar encriptadas
        assertTrue(BCrypt.checkpw("pass1", ocasional.getPassword()));
        assertTrue(BCrypt.checkpw("pass2", regular.getPassword()));
        assertTrue(BCrypt.checkpw("pass3", frequente.getPassword()));
    }

    // ==========================================
    // TESTES PARA CONVERSÃO DE ENTIDADE PARA DTO
    // ==========================================

    @Test
    void testToDTO_Success() {
        // Arrange
        Cliente cliente = new Cliente("Gabriel Cordeiro", "gabe@test.com", 
                                     "hashedPassword", TipoSubscricao.OCASIONAL);
        cliente.setId(1L);

        // Act
        ClienteDTO.GetClienteDTO dto = ClienteMapper.toDTO(cliente);

        // Assert
        assertNotNull(dto);
        assertEquals(1L, dto.id());
        assertEquals("Gabriel Cordeiro", dto.nome());
        assertEquals("gabe@test.com", dto.email());
        assertEquals(TipoSubscricao.OCASIONAL, dto.tipoSubscricao());
        assertEquals(0, dto.numeroViagens());
    }

    @Test
    void testToDTO_WithViagens() {
        // Arrange
        Cliente cliente = new Cliente("Maria Santos", "maria@test.com",
                                     "hashedPassword", TipoSubscricao.OCASIONAL);
        cliente.setId(2L);
        // Simula que o cliente tem viagens (getViagens().size() retorna o tamanho)
        // Nota: Como getViagens() retorna new ArrayList<>() por padrão, o size será 0

        // Act
        ClienteDTO.GetClienteDTO dto = ClienteMapper.toDTO(cliente);

        // Assert
        assertNotNull(dto);
        assertEquals(2L, dto.id());
        assertEquals("Maria Santos", dto.nome());
        assertEquals(TipoSubscricao.OCASIONAL, dto.tipoSubscricao());
    }

    @Test
    void testDetalhesDTO_Success() {
        // Arrange
        Cliente cliente = new Cliente("Maria Santos", "maria@test.com",
                                     "hashedPassword", TipoSubscricao.ANUAL);
        cliente.setId(2L);

        // Act
        ClienteDTO.ClienteDetalhesDTO dto = ClienteMapper.detalhesDTO(cliente);

        // Assert
        assertNotNull(dto);
        assertEquals(2L, dto.id());
        assertEquals("Maria Santos", dto.nome());
        assertEquals("maria@test.com", dto.email());
        assertEquals(TipoSubscricao.ANUAL, dto.tipoSubscricao());
        assertNotNull(dto.historico());
        assertTrue(dto.historico().isEmpty());
    }

    @Test
    void testToDTO_NullSafeForViagens() {
        // Arrange
        Cliente cliente = new Cliente("Test User", "test@test.com",
                                     "hashedPassword", TipoSubscricao.ANUAL);
        cliente.setId(3L);
        cliente.setViagens(null); // Testa null safety

        // Act
        ClienteDTO.GetClienteDTO dto = ClienteMapper.toDTO(cliente);

        // Assert
        assertNotNull(dto);
        assertEquals(0, dto.numeroViagens(), "Deve retornar 0 quando viagens é null");
    }
}
