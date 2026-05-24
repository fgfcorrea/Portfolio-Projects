package pt.ul.fc.css.urbanwheels.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pt.ul.fc.css.urbanwheels.dto.CriarEstacaoDto;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.repositories.EstacaoRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EstacaoServiceTest {

    @Mock
    private EstacaoRepository estacaoRepository;

    @InjectMocks
    private EstacaoService estacaoService;

    private Estacao estacaoTeste;
    private CriarEstacaoDto criarEstacaoDto;

    @BeforeEach
    void setUp() {
        estacaoTeste = new Estacao("Estação Central", BigDecimal.valueOf(40.0), BigDecimal.valueOf(-8.0), 10);
        estacaoTeste.setIdEstacao(1L);

        criarEstacaoDto = new CriarEstacaoDto(
                "Nova Estação",
                BigDecimal.valueOf(41.0),
                BigDecimal.valueOf(-7.0),
                12
        );
    }

    // ==========================================
    // CRUD TESTS
    // ==========================================

    @Test
    void testCriarEstacao_Success() {
        when(estacaoRepository.save(any(Estacao.class))).thenReturn(estacaoTeste);

        EstacaoDto result = estacaoService.criarEstacao(criarEstacaoDto);

        assertNotNull(result);
        assertEquals(1L, result.idEstacao());
        assertEquals("Estação Central", result.nome());
    }

    @Test
    void testObterEstacao_Success() {
        when(estacaoRepository.findById(1L)).thenReturn(Optional.of(estacaoTeste));

        EstacaoDto result = estacaoService.obterEstacao(1L);

        assertNotNull(result);
        assertEquals(1L, result.idEstacao());
        assertEquals("Estação Central", result.nome());
    }

    @Test
    void testAtualizarEstacao_Success() {
        when(estacaoRepository.findById(1L)).thenReturn(Optional.of(estacaoTeste));
        when(estacaoRepository.save(any(Estacao.class))).thenReturn(estacaoTeste);

        EstacaoDto result = estacaoService.atualizarEstacao(1L, criarEstacaoDto);

        assertNotNull(result);
        assertEquals(1L, result.idEstacao());
    }

    @Test
    void testApagarEstacao_Success() {
        when(estacaoRepository.existsById(1L)).thenReturn(true);
        doNothing().when(estacaoRepository).deleteById(1L);

        assertDoesNotThrow(() -> estacaoService.apagarEstacao(1L));
        verify(estacaoRepository, times(1)).deleteById(1L);
    }

    // ==========================================
    // QUERY TESTS
    // ==========================================

    @Test
    void testEstacoesComMaisBicicletasDisponiveis() {
        List<Object[]> fakeQueryResult = new ArrayList<>();
        fakeQueryResult.add(new Object[]{1L, "Estação Central", 5L});

        when(estacaoRepository.estacoesComMaisBicicletasDisponiveis()).thenReturn(fakeQueryResult);

        List<Object[]> result = estacaoService.estacoesComMaisBicicletasDisponiveis();

        assertNotNull(result);
        assertEquals(1, result.size());

        Object[] row = result.get(0);
        assertEquals(1L, row[0]);
        assertEquals("Estação Central", row[1]);
        assertEquals(5L, row[2]);
    }
}
