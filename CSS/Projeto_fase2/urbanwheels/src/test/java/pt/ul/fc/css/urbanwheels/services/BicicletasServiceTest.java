package pt.ul.fc.css.urbanwheels.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.ul.fc.css.urbanwheels.dto.BicicletasDto;
import pt.ul.fc.css.urbanwheels.dto.CriarBicicletaDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicletas;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.repositories.BicicletasRepository;
import pt.ul.fc.css.urbanwheels.repositories.EstacaoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BicicletasServiceTest {

    @Mock
    private BicicletasRepository repo;

    @Mock
    private EstacaoRepository estacaoRepo;

    @InjectMocks
    private BicicletasService service;

    private Estacao estacaoTeste;
    private Bicicletas bicicletaTeste;
    private CriarBicicletaDto criarDto;

    @BeforeEach
    void setUp() {
        estacaoTeste = new Estacao("Estação Central", null, null, 2);
        estacaoTeste.setIdEstacao(1L);

        bicicletaTeste = new Bicicletas("Mountain Bike", EstadoBicicleta.DISPONIVEL, estacaoTeste);
        bicicletaTeste.setIdBicicleta(1L);

        estacaoTeste.getBicicletas().add(bicicletaTeste);

        criarDto = new CriarBicicletaDto("Speed Bike", EstadoBicicleta.DISPONIVEL, 1L);
    }

    // ============================
    // CREATE TESTS
    // ============================

    @Test
    void testCriarBicicleta_Success() {
        when(estacaoRepo.findById(1L)).thenReturn(Optional.of(estacaoTeste));
        when(repo.save(any(Bicicletas.class))).thenAnswer(i -> i.getArgument(0));
        when(estacaoRepo.save(any(Estacao.class))).thenAnswer(i -> i.getArgument(0));

        BicicletasDto result = service.criar(criarDto);

        assertNotNull(result);
        assertEquals("Speed Bike", result.modelo());
        assertEquals(1L, result.estacaoId());
        assertEquals(EstadoBicicleta.DISPONIVEL.name(), result.estadoBicicleta());
    }

    @Test
    void testCriarBicicleta_EstacaoCheia() {
        // estação com maxDocas = 1, já possui 1 bicicleta
        estacaoTeste.setMaxDocas(1);

        when(estacaoRepo.findById(1L)).thenReturn(Optional.of(estacaoTeste));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.criar(criarDto));
        assertEquals("Estação cheia: não é possível adicionar mais bicicletas.", exception.getMessage());
    }

    // ============================
    // READ TESTS
    // ============================

    @Test
    void testObterBicicleta_Success() {
        when(repo.findById(1L)).thenReturn(Optional.of(bicicletaTeste));

        BicicletasDto result = service.obter(1L);

        assertEquals(1L, result.id());       
        assertEquals("Mountain Bike", result.modelo());
        assertEquals(EstadoBicicleta.DISPONIVEL.name(), result.estadoBicicleta());
        assertEquals(1L, result.estacaoId());
    }

    // ============================
    // LIST TESTS
    // ============================

    @Test
    void testListarTodasBicicletas() {
        List<Bicicletas> bicicletas = new ArrayList<>();
        bicicletas.add(bicicletaTeste);

        when(repo.findAll()).thenReturn(bicicletas);

        List<BicicletasDto> result = service.listar(Optional.empty());

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Mountain Bike", result.get(0).modelo());
    }

    @Test
    void testListarBicicletasPorEstado() {
        List<Bicicletas> bicicletas = new ArrayList<>();
        bicicletas.add(bicicletaTeste);

        when(repo.findByEstadoBicicleta(EstadoBicicleta.DISPONIVEL)).thenReturn(bicicletas);

        List<BicicletasDto> result = service.listar(Optional.of(EstadoBicicleta.DISPONIVEL));

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(EstadoBicicleta.DISPONIVEL.name(), result.get(0).estadoBicicleta());
    }

    // ============================
    // UPDATE TESTS
    // ============================

    @Test
    void testAtualizarBicicleta_Success() {
        CriarBicicletaDto updateDto = new CriarBicicletaDto("Road Bike", EstadoBicicleta.DISPONIVEL, 1L);

        when(repo.findById(1L)).thenReturn(Optional.of(bicicletaTeste));
        when(estacaoRepo.findById(1L)).thenReturn(Optional.of(estacaoTeste));
        when(repo.save(any(Bicicletas.class))).thenAnswer(i -> i.getArgument(0));

        BicicletasDto result = service.atualizar(1L, updateDto);

        assertNotNull(result);
        assertEquals("Road Bike", result.modelo());
        assertEquals(EstadoBicicleta.DISPONIVEL.name(), result.estadoBicicleta());
    }

    // ============================
    // DELETE TESTS
    // ============================

    @Test
    void testApagarBicicleta_Success() {
        when(repo.existsById(1L)).thenReturn(true);
        doNothing().when(repo).deleteById(1L);

        assertDoesNotThrow(() -> service.apagar(1L));
        verify(repo, times(1)).deleteById(1L);
    }

    @Test
    void testApagarBicicleta_NotFound() {
        when(repo.existsById(1L)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.apagar(1L));
        assertEquals("Bicicleta não encontrada", exception.getMessage());
    }

    // ============================
    // ALTERAR ESTADO TESTS
    // ============================

    @Test
    void testAlterarEstado_Success() {
        when(repo.findById(1L)).thenReturn(Optional.of(bicicletaTeste));
        when(repo.save(any(Bicicletas.class))).thenAnswer(i -> i.getArgument(0));

        BicicletasDto result = service.alterarEstado(1L, EstadoBicicleta.EM_MANUTENCAO);

        assertEquals(EstadoBicicleta.EM_MANUTENCAO.name(), result.estadoBicicleta());
        assertEquals("Mountain Bike", result.modelo());
    }

    @Test
    void testAlterarEstado_NotFound() {
        when(repo.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.alterarEstado(1L, EstadoBicicleta.EM_MANUTENCAO));
        assertEquals("Bicicleta não encontrada", exception.getMessage());
    }
}
