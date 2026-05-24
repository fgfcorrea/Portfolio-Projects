package pt.ul.fc.css.urbanwheels.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.ul.fc.css.urbanwheels.dto.CriarManutencaoDTO;
import pt.ul.fc.css.urbanwheels.dto.ManutencaoDTO;
import pt.ul.fc.css.urbanwheels.entities.*;
import pt.ul.fc.css.urbanwheels.repositories.AdministradorRepository;
import pt.ul.fc.css.urbanwheels.repositories.BicicletasRepository;
import pt.ul.fc.css.urbanwheels.repositories.ManutencaoRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManutencaoServiceTest {

    @Mock
    private ManutencaoRepository manutencaoRepository;

    @Mock
    private BicicletasRepository bicicletasRepository;

    @Mock
    private AdministradorRepository administradorRepository;

    @InjectMocks
    private ManutencaoService manutencaoService;

    private Bicicletas bicicletaTeste;
    private Administrador administradorTeste;
    private Manutencao manutencaoTeste;
    private CriarManutencaoDTO criarManutencaoDTO;

    @BeforeEach
    void setUp() {
        // Setup Bicicleta
        bicicletaTeste = new Bicicletas();
        bicicletaTeste.setIdBicicleta(1L);
        bicicletaTeste.setModelo("Mountain Bike");
        bicicletaTeste.setEstadoBicicleta(EstadoBicicleta.DISPONIVEL);

        // Setup Administrador
        administradorTeste = new Administrador("Admin Test", "admin@test.com", "hashedPassword");
        administradorTeste.setId(1L);
        administradorTeste.setManutencoesRegistadas(new ArrayList<>());

        // Setup Manutenção
        manutencaoTeste = new Manutencao();
        manutencaoTeste.setIdManutencao(1L);
        manutencaoTeste.setBicicleta(bicicletaTeste);
        manutencaoTeste.setAdministrador(administradorTeste);
        manutencaoTeste.setDescricao("Troca de pneus");
        manutencaoTeste.setCusto(45.50);
        manutencaoTeste.setDataInicio(LocalDateTime.now().minusDays(1));

        // Setup DTO
        criarManutencaoDTO = new CriarManutencaoDTO(
                1L,
                1L, 
                "Troca de pneus",
                45.50
        );
    }

    // ==========================================
    // TESTES PARA REGISTAR MANUTENÇÃO
    // ==========================================

    @Test
    void testRegistarManutencao_Success() {
        // Arrange
        when(bicicletasRepository.findById(1L)).thenReturn(Optional.of(bicicletaTeste));
        when(administradorRepository.findById(1L)).thenReturn(Optional.of(administradorTeste));
        when(manutencaoRepository.save(any(Manutencao.class))).thenReturn(manutencaoTeste);

        // Act
        ManutencaoDTO result = manutencaoService.registarManutencao(criarManutencaoDTO);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.idManutencao());
        assertEquals(1L, result.bicicletaId());
        assertEquals(1L, result.administradorId());
        assertEquals("Troca de pneus", result.descricao());
        assertEquals(45.50, result.custo());
        
        // Verificar que a bicicleta mudou para EM_MANUTENCAO
        assertEquals(EstadoBicicleta.EM_MANUTENCAO, bicicletaTeste.getEstadoBicicleta());
        
        verify(manutencaoRepository, times(1)).save(any(Manutencao.class));
        verify(bicicletasRepository, times(1)).save(bicicletaTeste);
    }

    @Test
    void testRegistarManutencao_BicicletaNotFound() {
        // Arrange
        when(bicicletasRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> manutencaoService.registarManutencao(criarManutencaoDTO));
        
        assertEquals("Bicicleta não encontrada", exception.getMessage());
        verify(manutencaoRepository, never()).save(any());
    }

    @Test
    void testRegistarManutencao_AdministradorNotFound() {
        // Arrange
        when(bicicletasRepository.findById(1L)).thenReturn(Optional.of(bicicletaTeste));
        when(administradorRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> manutencaoService.registarManutencao(criarManutencaoDTO));
        
        assertEquals("Administrador não encontrado", exception.getMessage());
        verify(manutencaoRepository, never()).save(any());
    }

    // ==========================================
    // TESTES PARA TERMINAR MANUTENÇÃO
    // ==========================================

    @Test
    void testTerminarManutencao_Success() {
        // Arrange
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencaoTeste));
        when(manutencaoRepository.save(any(Manutencao.class))).thenReturn(manutencaoTeste);

        // Act
        ManutencaoDTO result = manutencaoService.terminarManutencao(1L);

        // Assert
        assertNotNull(result);
        assertNotNull(manutencaoTeste.getDataFim());
        assertEquals(EstadoBicicleta.DISPONIVEL, bicicletaTeste.getEstadoBicicleta());
        
        verify(manutencaoRepository, times(1)).save(manutencaoTeste);
        verify(bicicletasRepository, times(1)).save(bicicletaTeste);
    }

    @Test
    void testTerminarManutencao_ManutencaoNotFound() {
        // Arrange
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> manutencaoService.terminarManutencao(1L));
        
        assertEquals("Manutenção não encontrada", exception.getMessage());
    }

    @Test
    void testTerminarManutencao_JaTerminada() {
        // Arrange
        manutencaoTeste.setDataFim(LocalDateTime.now());
        when(manutencaoRepository.findById(1L)).thenReturn(Optional.of(manutencaoTeste));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, 
                () -> manutencaoService.terminarManutencao(1L));
        
        assertEquals("Esta manutenção já foi terminada", exception.getMessage());
        verify(manutencaoRepository, never()).save(any());
    }

    // ==========================================
    // TESTES PARA LISTAGENS
    // ==========================================

    @Test
    void testListarManutencoes_Success() {
        // Arrange
        List<Manutencao> manutencoes = List.of(manutencaoTeste);
        when(manutencaoRepository.findAll()).thenReturn(manutencoes);

        // Act
        List<ManutencaoDTO> result = manutencaoService.listarManutencoes();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Troca de pneus", result.get(0).descricao());
    }

    @Test
    void testListarManutencoesPorBicicleta_Success() {
        // Arrange
        List<Manutencao> manutencoes = List.of(manutencaoTeste);
        when(manutencaoRepository.findByBicicletaIdBicicleta(1L)).thenReturn(manutencoes);

        // Act
        List<ManutencaoDTO> result = manutencaoService.listarManutencoesPorBicicleta(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).bicicletaId());
    }

    @Test
    void testListarManutencoesPorAdministrador_Success() {
        // Arrange
        List<Manutencao> manutencoes = List.of(manutencaoTeste);
        when(manutencaoRepository.findByAdministradorId(1L)).thenReturn(manutencoes);

        // Act
        List<ManutencaoDTO> result = manutencaoService.listarManutencoesPorAdministrador(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).administradorId());
    }

    @Test
    void testListarManutencoes_EmptyList() {
        // Arrange
        when(manutencaoRepository.findAll()).thenReturn(List.of());

        // Act
        List<ManutencaoDTO> result = manutencaoService.listarManutencoes();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // ==========================================
    // TESTES PARA QUERIES DE NEGÓCIO
    // ==========================================

    @Test
    void testBicicletaMaisTempoManutencao_Success() {
        // Arrange
        Object[] resultadoQuery = {1L, "Mountain Bike", 3600L};
        List<Object[]> resultados = new ArrayList<>();
        resultados.add(resultadoQuery);
        when(manutencaoRepository.bicicletaMaisTempoManutencao()).thenReturn(resultados);
    

        // Act
        List<Object[]> result = manutencaoService.bicicletaMaisTempoManutencao();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0)[0]); // ID da bicicleta
        assertEquals("Mountain Bike", result.get(0)[1]); // Modelo
        assertEquals(3600L, result.get(0)[2]); // Tempo total
    }

    @Test
    void testBicicletaMaisTempoManutencao_EmptyResult() {
        // Arrange
        when(manutencaoRepository.bicicletaMaisTempoManutencao()).thenReturn(List.of());

        // Act
        List<Object[]> result = manutencaoService.bicicletaMaisTempoManutencao();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}