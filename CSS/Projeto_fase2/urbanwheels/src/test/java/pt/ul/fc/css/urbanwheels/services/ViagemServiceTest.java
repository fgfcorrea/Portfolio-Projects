package pt.ul.fc.css.urbanwheels.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.ul.fc.css.urbanwheels.dto.EntregarBicicletaDTO;
import pt.ul.fc.css.urbanwheels.dto.LevantarBicicletaDTO;
import pt.ul.fc.css.urbanwheels.dto.ViagemDTO;
import pt.ul.fc.css.urbanwheels.entities.*;
import pt.ul.fc.css.urbanwheels.exceptions.*;
import pt.ul.fc.css.urbanwheels.repositories.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ViagemServiceTest {

    @Mock
    private ViagemRepository viagemRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private BicicletasRepository bicicletasRepository;

    @Mock
    private EstacaoRepository estacaoRepository;

    @InjectMocks
    private ViagemService viagemService;

    private Cliente clienteTeste;
    private Bicicletas bicicletaTeste;
    private Estacao estacaoOrigemTeste;
    private Estacao estacaoDestinoTeste;
    private Viagem viagemTeste;
    private LevantarBicicletaDTO levantarDTO;
    private EntregarBicicletaDTO entregarDTO;

    @BeforeEach
    void setUp() {
        // Setup Cliente
        clienteTeste = new Cliente("Gabriel Cordeiro", "gabe@test.com", "hashedPassword", TipoSubscricao.OCASIONAL);
        clienteTeste.setId(1L);
        clienteTeste.setViagens(new ArrayList<>());

        // Setup Bicicleta
        bicicletaTeste = new Bicicletas();
        bicicletaTeste.setIdBicicleta(1L);
        bicicletaTeste.setModelo("Mountain Bike");
        bicicletaTeste.setEstadoBicicleta(EstadoBicicleta.DISPONIVEL);

        // Setup Estação Origem
        estacaoOrigemTeste = new Estacao();
        estacaoOrigemTeste.setIdEstacao(1L);
        estacaoOrigemTeste.setNome("Estação Central");
        estacaoOrigemTeste.setMaxDocas(20);
        estacaoOrigemTeste.setBicicletas(new ArrayList<>(List.of(bicicletaTeste)));

        // Setup Estação Destino
        estacaoDestinoTeste = new Estacao();
        estacaoDestinoTeste.setIdEstacao(2L);
        estacaoDestinoTeste.setNome("Estação Norte");
        estacaoDestinoTeste.setMaxDocas(15);
        estacaoDestinoTeste.setBicicletas(new ArrayList<>());

        // Associar bicicleta à estação origem
        bicicletaTeste.setEstacao(estacaoOrigemTeste);

        // Setup Viagem
        viagemTeste = new Viagem();
        viagemTeste.setIdViagem(1L);
        viagemTeste.setCliente(clienteTeste);
        viagemTeste.setBicicleta(bicicletaTeste);
        viagemTeste.setEstacaoOrigem(estacaoOrigemTeste);
        viagemTeste.setDataInicio(LocalDateTime.now().minusHours(1));

        // Setup DTOs
        levantarDTO = new LevantarBicicletaDTO(1L, 1L, 1L);
        entregarDTO = new EntregarBicicletaDTO(1L, 2L);
    }

    // ==========================================
    // TESTES PARA LEVANTAR BICICLETA
    // ==========================================

    @Test
    void testLevantarBicicleta_Success() {
        // Arrange
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTeste));
        when(bicicletasRepository.findById(1L)).thenReturn(Optional.of(bicicletaTeste));
        when(estacaoRepository.findById(1L)).thenReturn(Optional.of(estacaoOrigemTeste));
        when(viagemRepository.save(any(Viagem.class))).thenReturn(viagemTeste);

        // Act
        ViagemDTO result = viagemService.levantarBicicleta(levantarDTO);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.idViagem());
        assertEquals(1L, result.clienteId());
        assertEquals(1L, result.bicicletaId());
        assertEquals(1L, result.estacaoOrigemId());
        
        // Verificar que a bicicleta mudou para EM_USO
        assertEquals(EstadoBicicleta.EM_USO, bicicletaTeste.getEstadoBicicleta());
        
        verify(viagemRepository, times(1)).save(any(Viagem.class));
        verify(bicicletasRepository, times(1)).save(bicicletaTeste);
        verify(estacaoRepository, times(1)).save(estacaoOrigemTeste);
    }

    @Test
    void testLevantarBicicleta_ClienteNotFound() {
        // Arrange
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> viagemService.levantarBicicleta(levantarDTO));
        
        assertEquals("Cliente não encontrado", exception.getMessage());
        verify(viagemRepository, never()).save(any());
    }

    @Test
    void testLevantarBicicleta_BicicletaNotFound() {
        // Arrange
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTeste));
        when(bicicletasRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        BicicletaNotFoundException exception = assertThrows(BicicletaNotFoundException.class,
                () -> viagemService.levantarBicicleta(levantarDTO));
        
        assertEquals("Bicicleta não encontrada", exception.getMessage());
        verify(viagemRepository, never()).save(any());
    }

    @Test
    void testLevantarBicicleta_EstacaoNotFound() {
        // Arrange
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTeste));
        when(bicicletasRepository.findById(1L)).thenReturn(Optional.of(bicicletaTeste));
        when(estacaoRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        EstacaoNotFoundException exception = assertThrows(EstacaoNotFoundException.class,
                () -> viagemService.levantarBicicleta(levantarDTO));
        
        assertEquals("Estação não encontrada", exception.getMessage());
        verify(viagemRepository, never()).save(any());
    }

    @Test
    void testLevantarBicicleta_BicicletaNaoDisponivel() {
        // Arrange
        bicicletaTeste.setEstadoBicicleta(EstadoBicicleta.EM_USO);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTeste));
        when(bicicletasRepository.findById(1L)).thenReturn(Optional.of(bicicletaTeste));
        when(estacaoRepository.findById(1L)).thenReturn(Optional.of(estacaoOrigemTeste));

        // Act & Assert
        BicicletaNaoDisponivelException exception = assertThrows(BicicletaNaoDisponivelException.class,
                () -> viagemService.levantarBicicleta(levantarDTO));
        
        assertTrue(exception.getMessage().contains("Bicicleta não está disponível"));
        verify(viagemRepository, never()).save(any());
    }

    @Test
    void testLevantarBicicleta_BicicletaNaoEstaNestaEstacao() {
        // Arrange
        Estacao outraEstacao = new Estacao();
        outraEstacao.setIdEstacao(3L);
        bicicletaTeste.setEstacao(outraEstacao);
        
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteTeste));
        when(bicicletasRepository.findById(1L)).thenReturn(Optional.of(bicicletaTeste));
        when(estacaoRepository.findById(1L)).thenReturn(Optional.of(estacaoOrigemTeste));

        // Act & Assert
        BicicletaNaoDisponivelException exception = assertThrows(BicicletaNaoDisponivelException.class,
                () -> viagemService.levantarBicicleta(levantarDTO));
        
        assertEquals("Bicicleta não se encontra na estação indicada", exception.getMessage());
        verify(viagemRepository, never()).save(any());
    }

    // ==========================================
    // TESTES PARA ENTREGAR BICICLETA
    // ==========================================

    @Test
    void testEntregarBicicleta_Success() {
        // Arrange
        when(viagemRepository.findById(1L)).thenReturn(Optional.of(viagemTeste));
        when(estacaoRepository.findById(2L)).thenReturn(Optional.of(estacaoDestinoTeste));
        when(viagemRepository.save(any(Viagem.class))).thenReturn(viagemTeste);

        // Act
        ViagemDTO result = viagemService.entregarBicicleta(entregarDTO);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.idViagem());
        assertNotNull(viagemTeste.getDataFim());
        assertEquals(estacaoDestinoTeste, viagemTeste.getEstacaoDestino());
        assertEquals(EstadoBicicleta.DISPONIVEL, bicicletaTeste.getEstadoBicicleta());
        
        verify(viagemRepository, times(1)).save(viagemTeste);
        verify(bicicletasRepository, times(1)).save(bicicletaTeste);
        verify(estacaoRepository, times(1)).save(estacaoDestinoTeste);
    }

    @Test
    void testEntregarBicicleta_ViagemNotFound() {
        // Arrange
        when(viagemRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ViagemNotFoundException exception = assertThrows(ViagemNotFoundException.class,
                () -> viagemService.entregarBicicleta(entregarDTO));
        
        assertEquals("Viagem não encontrada", exception.getMessage());
        verify(estacaoRepository, never()).save(any());
    }

    @Test
    void testEntregarBicicleta_ViagemJaTerminada() {
        // Arrange
        viagemTeste.setDataFim(LocalDateTime.now());
        when(viagemRepository.findById(1L)).thenReturn(Optional.of(viagemTeste));

        // Act & Assert
        ViagemJaTerminadaException exception = assertThrows(ViagemJaTerminadaException.class,
                () -> viagemService.entregarBicicleta(entregarDTO));
        
        assertEquals("Esta viagem já foi terminada", exception.getMessage());
        verify(estacaoRepository, never()).save(any());
    }

    @Test
    void testEntregarBicicleta_EstacaoDestinoNotFound() {
        // Arrange
        when(viagemRepository.findById(1L)).thenReturn(Optional.of(viagemTeste));
        when(estacaoRepository.findById(2L)).thenReturn(Optional.empty());

        // Act & Assert
        EstacaoNotFoundException exception = assertThrows(EstacaoNotFoundException.class,
                () -> viagemService.entregarBicicleta(entregarDTO));
        
        assertEquals("Estação de destino não encontrada", exception.getMessage());
        verify(viagemRepository, never()).save(any());
    }

    @Test
    void testEntregarBicicleta_EstacaoCheia() {
        // Arrange
        // Simular estação cheia
        estacaoDestinoTeste.setMaxDocas(1);
        estacaoDestinoTeste.setBicicletas(new ArrayList<>(List.of(new Bicicletas())));
        
        when(viagemRepository.findById(1L)).thenReturn(Optional.of(viagemTeste));
        when(estacaoRepository.findById(2L)).thenReturn(Optional.of(estacaoDestinoTeste));

        // Act & Assert
        EstacaoCheiaException exception = assertThrows(EstacaoCheiaException.class,
                () -> viagemService.entregarBicicleta(entregarDTO));
        
        assertEquals("Estação de destino está cheia", exception.getMessage());
        verify(viagemRepository, never()).save(any());
    }

    // ==========================================
    // TESTES PARA LISTAGENS
    // ==========================================

    @Test
    void testListarViagens_Success() {
        // Arrange
        List<Viagem> viagens = List.of(viagemTeste);
        when(viagemRepository.findAll()).thenReturn(viagens);

        // Act
        List<ViagemDTO> result = viagemService.listarViagens();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).idViagem());
    }

    @Test
    void testListarViagensPorCliente_Success() {
        // Arrange
        List<Viagem> viagens = List.of(viagemTeste);
        when(viagemRepository.findByClienteId(1L)).thenReturn(viagens);

        // Act
        List<ViagemDTO> result = viagemService.listarViagensPorCliente(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).clienteId());
    }

    @Test
    void testObterViagem_Success() {
        // Arrange
        when(viagemRepository.findById(1L)).thenReturn(Optional.of(viagemTeste));

        // Act
        ViagemDTO result = viagemService.obterViagem(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.idViagem());
        assertEquals(1L, result.clienteId());
    }

    @Test
    void testObterViagem_NotFound() {
        // Arrange
        when(viagemRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ViagemNotFoundException exception = assertThrows(ViagemNotFoundException.class,
                () -> viagemService.obterViagem(1L));
        
        assertEquals("Viagem não encontrada", exception.getMessage());
    }

    // ==========================================
    // TESTES PARA QUERIES DE NEGÓCIO
    // ==========================================

    @Test
    void testEstacaoMaisUtilizadaPorCliente_Success() {
        // Arrange
        Object[] resultadoQuery = {1L, "Estação Central", 5L};
        List<Object[]> resultados = new ArrayList<>();
        resultados.add(resultadoQuery);
        when(viagemRepository.estacaoMaisUtilizadaPorCliente(1L)).thenReturn(resultados);

        // Act
        List<Object[]> result = viagemService.estacaoMaisUtilizadaPorCliente(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0)[0]); // ID da estação
        assertEquals("Estação Central", result.get(0)[1]); // Nome
        assertEquals(5L, result.get(0)[2]); // Contagem
    }

    @Test
    void testViagensEntreEstacoes_Success() {
        // Arrange
        viagemTeste.setEstacaoDestino(estacaoDestinoTeste);
        List<Viagem> viagens = List.of(viagemTeste);
        when(viagemRepository.viagensEntreEstacoes(1L, 2L)).thenReturn(viagens);

        // Act
        List<ViagemDTO> result = viagemService.viagensEntreEstacoes(1L, 2L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).estacaoOrigemId());
        assertEquals(2L, result.get(0).estacaoDestinoId());
    }

    @Test
    void testViagensEntreEstacoes_EmptyResult() {
        // Arrange
        when(viagemRepository.viagensEntreEstacoes(1L, 2L)).thenReturn(List.of());

        // Act
        List<ViagemDTO> result = viagemService.viagensEntreEstacoes(1L, 2L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}