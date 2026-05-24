package pt.ul.fc.css.urbanwheels.mappers;

import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO;
import pt.ul.fc.css.urbanwheels.entities.Administrador;

import static org.junit.jupiter.api.Assertions.*;

class AdministradorMapperTest {

    // ==========================================
    // TESTES PARA CONVERSÃO DE DTO PARA ENTIDADE
    // ==========================================

    @Test
    void testFromCreateDTO_PasswordIsEncryptedWithBCrypt() {
        // Arrange
        String plainPassword = "adminPassword789";
        AdministradorDTO.CriarAdministradorDTO dto = new AdministradorDTO.CriarAdministradorDTO(
                "Admin User",
                "admin@test.com",
                plainPassword
        );

        // Act
        Administrador admin = AdministradorMapper.fromCreateDTO(dto);

        // Assert
        assertNotNull(admin);
        assertEquals("Admin User", admin.getNome());
        assertEquals("admin@test.com", admin.getEmail());
        
        // Verifica que a senha NÃO é a senha em texto plano
        assertNotEquals(plainPassword, admin.getPassword(),
                "A senha não deve estar em texto plano");
        
        // Verifica que a senha original pode ser validada com BCrypt
        assertTrue(BCrypt.checkpw(plainPassword, admin.getPassword()),
                "A senha original deve validar com o hash BCrypt");
        
        // Verifica que uma senha incorreta NÃO valida
        assertFalse(BCrypt.checkpw("wrongPassword", admin.getPassword()),
                "Uma senha incorreta não deve validar");
    }

    @Test
    void testFromCreateDTO_BCryptHashFormat() {
        // Arrange
        AdministradorDTO.CriarAdministradorDTO dto = new AdministradorDTO.CriarAdministradorDTO(
                "Super Admin",
                "superadmin@test.com",
                "superSecret123"
        );

        // Act
        Administrador admin = AdministradorMapper.fromCreateDTO(dto);

        // Assert
        String hashedPassword = admin.getPassword();
        
        // BCrypt hash sempre começa com $2a$, $2b$ ou $2y$
        assertTrue(hashedPassword.startsWith("$2a$") || 
                   hashedPassword.startsWith("$2b$") || 
                   hashedPassword.startsWith("$2y$"),
                "O hash deve começar com o identificador BCrypt ($2a$, $2b$ ou $2y$)");
        
        // BCrypt hash tem sempre 60 caracteres
        assertEquals(60, hashedPassword.length(),
                "O hash BCrypt deve ter exatamente 60 caracteres");
        
        // Verifica o formato completo do BCrypt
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
        AdministradorDTO.CriarAdministradorDTO dto1 = new AdministradorDTO.CriarAdministradorDTO(
                "Admin 1", "admin1@test.com", "password123"
        );
        AdministradorDTO.CriarAdministradorDTO dto2 = new AdministradorDTO.CriarAdministradorDTO(
                "Admin 2", "admin2@test.com", "password456"
        );

        // Act
        Administrador admin1 = AdministradorMapper.fromCreateDTO(dto1);
        Administrador admin2 = AdministradorMapper.fromCreateDTO(dto2);

        // Assert
        assertNotEquals(admin1.getPassword(), admin2.getPassword(),
                "Senhas diferentes devem produzir hashes diferentes");
        
        // Cada senha deve validar apenas com seu respectivo hash
        assertTrue(BCrypt.checkpw("password123", admin1.getPassword()));
        assertFalse(BCrypt.checkpw("password123", admin2.getPassword()));
        
        assertTrue(BCrypt.checkpw("password456", admin2.getPassword()));
        assertFalse(BCrypt.checkpw("password456", admin1.getPassword()));
    }

    @Test
    void testFromCreateDTO_SamePasswordProducesDifferentHashesDueToSalt() {
        // Arrange - Mesma senha, mas hashes devem ser diferentes devido ao salt aleatório
        AdministradorDTO.CriarAdministradorDTO dto1 = new AdministradorDTO.CriarAdministradorDTO(
                "Admin 1", "admin1@test.com", "commonPassword"
        );
        AdministradorDTO.CriarAdministradorDTO dto2 = new AdministradorDTO.CriarAdministradorDTO(
                "Admin 2", "admin2@test.com", "commonPassword"
        );

        // Act
        Administrador admin1 = AdministradorMapper.fromCreateDTO(dto1);
        Administrador admin2 = AdministradorMapper.fromCreateDTO(dto2);

        // Assert
        assertNotEquals(admin1.getPassword(), admin2.getPassword(),
                "Mesma senha deve produzir hashes diferentes devido ao salt aleatório do BCrypt");
        
        // Mas ambas devem validar corretamente com a senha original
        assertTrue(BCrypt.checkpw("commonPassword", admin1.getPassword()),
                "Admin 1 deve validar com a senha comum");
        assertTrue(BCrypt.checkpw("commonPassword", admin2.getPassword()),
                "Admin 2 deve validar com a senha comum");
    }

    @Test
    void testFromCreateDTO_MultipleCallsProduceDifferentSalts() {
        // Arrange
        AdministradorDTO.CriarAdministradorDTO dto = new AdministradorDTO.CriarAdministradorDTO(
                "Admin Test", "admin@test.com", "testPassword"
        );

        // Act - Criar múltiplos admins com o mesmo DTO
        Administrador admin1 = AdministradorMapper.fromCreateDTO(dto);
        Administrador admin2 = AdministradorMapper.fromCreateDTO(dto);
        Administrador admin3 = AdministradorMapper.fromCreateDTO(dto);

        // Assert - Todos os hashes devem ser diferentes
        assertNotEquals(admin1.getPassword(), admin2.getPassword());
        assertNotEquals(admin2.getPassword(), admin3.getPassword());
        assertNotEquals(admin1.getPassword(), admin3.getPassword());
        
        // Mas todos devem validar com a mesma senha
        assertTrue(BCrypt.checkpw("testPassword", admin1.getPassword()));
        assertTrue(BCrypt.checkpw("testPassword", admin2.getPassword()));
        assertTrue(BCrypt.checkpw("testPassword", admin3.getPassword()));
    }

    @Test
    void testFromCreateDTO_StrongPasswordEncryption() {
        // Arrange - Testa com senha forte
        String strongPassword = "MyStr0ng!P@ssw0rd#2024$%";
        AdministradorDTO.CriarAdministradorDTO dto = new AdministradorDTO.CriarAdministradorDTO(
                "Security Admin", "security@test.com", strongPassword
        );

        // Act
        Administrador admin = AdministradorMapper.fromCreateDTO(dto);

        // Assert
        assertNotEquals(strongPassword, admin.getPassword());
        assertTrue(BCrypt.checkpw(strongPassword, admin.getPassword()));
        
        // Testa que variações da senha não validam
        assertFalse(BCrypt.checkpw("mystr0ng!p@ssw0rd#2024$%", admin.getPassword())); // lowercase
        assertFalse(BCrypt.checkpw("MyStr0ng!P@ssw0rd#2024$", admin.getPassword())); // sem último char
        assertFalse(BCrypt.checkpw("MyStr0ng!P@ssw0rd#2024$% ", admin.getPassword())); // com espaço
    }

    // ==========================================
    // TESTES PARA CONVERSÃO DE ENTIDADE PARA DTO
    // ==========================================

    @Test
    void testToDTO_Success() {
        // Arrange
        Administrador admin = new Administrador("Admin Test", "admin@test.com", "hashedPassword");
        admin.setId(1L);

        // Act
        AdministradorDTO.GetAdministradorDTO dto = AdministradorMapper.toDTO(admin);

        // Assert
        assertNotNull(dto);
        assertEquals(1L, dto.id());
        assertEquals("Admin Test", dto.nome());
        assertEquals("admin@test.com", dto.email());
        assertEquals(0, dto.numeroManutencoes());
    }

    @Test
    void testToDTO_NullSafeForManutencoes() {
        // Arrange
        Administrador admin = new Administrador("Test Admin", "test@test.com", "hashedPassword");
        admin.setId(2L);
        admin.setManutencoesRegistadas(null); // Testa null safety

        // Act
        AdministradorDTO.GetAdministradorDTO dto = AdministradorMapper.toDTO(admin);

        // Assert
        assertNotNull(dto);
        assertEquals(0, dto.numeroManutencoes(), "Deve retornar 0 quando manutenções é null");
    }

    @Test
    void testDetalhesDTO_Success() {
        // Arrange
        Administrador admin = new Administrador("Super Admin", "super@test.com", "hashedPassword");
        admin.setId(2L);

        // Act
        AdministradorDTO.AdministradorDetalhesDTO dto = AdministradorMapper.DetalhestoDTO(admin);

        // Assert
        assertNotNull(dto);
        assertEquals(2L, dto.id());
        assertEquals("Super Admin", dto.nome());
        assertEquals("super@test.com", dto.email());
        assertNotNull(dto.manutencoes());
        assertTrue(dto.manutencoes().isEmpty());
    }

    @Test
    void testDetalhesDTO_WithEmptyManutencoes() {
        // Arrange
        Administrador admin = new Administrador("Maintenance Admin", "maint@test.com", "hashedPassword");
        admin.setId(3L);

        // Act
        AdministradorDTO.AdministradorDetalhesDTO dto = AdministradorMapper.DetalhestoDTO(admin);

        // Assert
        assertNotNull(dto);
        assertEquals(3L, dto.id());
        assertNotNull(dto.manutencoes());
        assertEquals(0, dto.manutencoes().size());
    }

    @Test
    void testToDTO_PreservesAllFields() {
        // Arrange
        Administrador admin = new Administrador("Complete Admin", "complete@test.com", 
                                               "$2a$10$abcdefghijklmnopqrstuv1234567890123456789012345678");
        admin.setId(10L);

        // Act
        AdministradorDTO.GetAdministradorDTO dto = AdministradorMapper.toDTO(admin);

        // Assert - Verifica que todos os campos foram preservados
        assertEquals(10L, dto.id());
        assertEquals("Complete Admin", dto.nome());
        assertEquals("complete@test.com", dto.email());
        // Nota: a senha NÃO deve aparecer no DTO (segurança)
    }
}
