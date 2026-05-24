package pt.ul.fc.css.urbanwheels.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.BicicletasDto;
import pt.ul.fc.css.urbanwheels.dto.CriarBicicletaDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicletas;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.mappers.BicicletasMapper;
import pt.ul.fc.css.urbanwheels.repositories.BicicletasRepository;
import pt.ul.fc.css.urbanwheels.repositories.EstacaoRepository;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BicicletasService {

    private final BicicletasRepository repo;
    private final EstacaoRepository estacaoRepo;

    public BicicletasService(BicicletasRepository repo, EstacaoRepository estacaoRepo) {
        this.repo = repo;
        this.estacaoRepo = estacaoRepo;
    }

    public BicicletasDto criar(CriarBicicletaDto dto) {

        Estacao estacao = null;

        if (dto.estacaoId() != null) {
            estacao = estacaoRepo.findById(dto.estacaoId())
                    .orElseThrow(() -> new RuntimeException("Estação não encontrada"));
        }

        // Verificar se há espaço na estação
        if (estacao.getBicicletas().size() >= estacao.getMaxDocas()) {
            throw new RuntimeException("Estação cheia: não é possível adicionar mais bicicletas.");
        }

        Bicicletas bicicleta = BicicletasMapper.toEntity(dto, estacao);
        
        // Adicionar bicicleta à estação (associação bidirecional)
        estacao.addBicicleta(bicicleta);
        
        Bicicletas saved = repo.save(bicicleta);
        estacaoRepo.save(estacao);

        return BicicletasMapper.toDto(saved);
    }

    public BicicletasDto obter(Long id) {
        Bicicletas bicicleta = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Bicicleta não encontrada"));

        return BicicletasMapper.toDto(bicicleta);
    }

    public List<BicicletasDto> listar(Optional<EstadoBicicleta> estadoOpt) {
        List<Bicicletas> bicicletas;

        if (estadoOpt.isPresent()) {
            bicicletas = repo.findByEstadoBicicleta(estadoOpt.get());
        } else {
            bicicletas = repo.findAll();
        }

        return bicicletas.stream()
                .map(BicicletasMapper::toDto)
                .toList();
    }

    public BicicletasDto atualizar(Long id, CriarBicicletaDto dto) {

        Bicicletas bicicleta = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Bicicleta não encontrada"));

        Estacao estacao = null;

        if (dto.estacaoId() != null) {
            estacao = estacaoRepo.findById(dto.estacaoId())
                    .orElseThrow(() -> new RuntimeException("Estação não encontrada"));
        }

        BicicletasMapper.updateEntity(bicicleta, dto, estacao);

        return BicicletasMapper.toDto(repo.save(bicicleta));
    }

    public void apagar(Long id) {
        if (!repo.existsById(id))
            throw new RuntimeException("Bicicleta não encontrada");

        repo.deleteById(id);
    }

    public BicicletasDto alterarEstado(Long id, EstadoBicicleta novoEstado) {
        Bicicletas bicicleta = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Bicicleta não encontrada"));

        bicicleta.setEstadoBicicleta(novoEstado);
        return BicicletasMapper.toDto(repo.save(bicicleta));
    }
}