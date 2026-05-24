package pt.ul.fc.css.urbanwheels.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.CriarEstacaoDto;
import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.mappers.EstacaoMapper;
import pt.ul.fc.css.urbanwheels.repositories.EstacaoRepository;

import java.util.List;

@Service
@Transactional
public class EstacaoService {

    private final EstacaoRepository estacaoRepository;

    public EstacaoService(EstacaoRepository estacaoRepository) {
        this.estacaoRepository = estacaoRepository;
    }

    // ============================
    // CRUD OPERATIONS
    // ============================

    public EstacaoDto criarEstacao(CriarEstacaoDto dto) {
        Estacao estacao = EstacaoMapper.toEntity(dto);
        Estacao saved = estacaoRepository.save(estacao);
        return EstacaoMapper.toDto(saved);
    }

    public EstacaoDto obterEstacao(Long id) {
        Estacao estacao = estacaoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estação não encontrada"));
        return EstacaoMapper.toDto(estacao);
    }

    public List<EstacaoDto> listarEstacoes() {
        return estacaoRepository.findAll().stream()
                .map(EstacaoMapper::toDtoWithoutBikes)
                .toList();
    }

    public EstacaoDto atualizarEstacao(Long id, CriarEstacaoDto dto) {
        Estacao estacao = estacaoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Estação não encontrada"));
        EstacaoMapper.updateEntity(estacao, dto);
        Estacao updated = estacaoRepository.save(estacao);
        return EstacaoMapper.toDto(updated);
    }

    public void apagarEstacao(Long id) {
        if (!estacaoRepository.existsById(id)) {
            throw new RuntimeException("Estação não encontrada");
        }
        estacaoRepository.deleteById(id);
    }

    public List<Object[]> estacoesComMaisBicicletasDisponiveis() {
    return estacaoRepository.estacoesComMaisBicicletasDisponiveis();
    }

}