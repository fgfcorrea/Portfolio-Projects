package pt.ul.fc.css.urbanwheels.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.CriarManutencaoDTO;
import pt.ul.fc.css.urbanwheels.dto.ManutencaoDTO;
import pt.ul.fc.css.urbanwheels.entities.Administrador;
import pt.ul.fc.css.urbanwheels.entities.Bicicletas;
import pt.ul.fc.css.urbanwheels.entities.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;
import pt.ul.fc.css.urbanwheels.mappers.ManutencaoMapper;
import pt.ul.fc.css.urbanwheels.repositories.AdministradorRepository;
import pt.ul.fc.css.urbanwheels.repositories.BicicletasRepository;
import pt.ul.fc.css.urbanwheels.repositories.ManutencaoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ManutencaoService {

    private final ManutencaoRepository manutencaoRepository;
    private final BicicletasRepository bicicletasRepository;
    private final AdministradorRepository administradorRepository;

    public ManutencaoService(ManutencaoRepository manutencaoRepository,
                            BicicletasRepository bicicletasRepository,
                            AdministradorRepository administradorRepository) {
        this.manutencaoRepository = manutencaoRepository;
        this.bicicletasRepository = bicicletasRepository;
        this.administradorRepository = administradorRepository;
    }

    public ManutencaoDTO registarManutencao(CriarManutencaoDTO dto) {
        // Validar bicicleta
        Bicicletas bicicleta = bicicletasRepository.findById(dto.bicicletaId())
                .orElseThrow(() -> new RuntimeException("Bicicleta não encontrada"));

        // Validar administrador
        Administrador admin = administradorRepository.findById(dto.administradorId())
                .orElseThrow(() -> new RuntimeException("Administrador não encontrado"));

        // Criar manutenção
        Manutencao manutencao = new Manutencao();
        manutencao.setBicicleta(bicicleta);
        manutencao.setAdministrador(admin);
        manutencao.setDescricao(dto.descricao());
        manutencao.setCusto(dto.custo());
        manutencao.setDataInicio(LocalDateTime.now());
        // dataFim será preenchido quando a manutenção terminar

        // Alterar estado da bicicleta para EM_MANUTENCAO
        bicicleta.setEstadoBicicleta(EstadoBicicleta.EM_MANUTENCAO);
        
        // Associações bidirecionais
        admin.addManutencao(manutencao);

        // Guardar
        Manutencao saved = manutencaoRepository.save(manutencao);
        bicicletasRepository.save(bicicleta);

        return ManutencaoMapper.toDTO(saved);
    }

    public ManutencaoDTO terminarManutencao(Long manutencaoId) {
        Manutencao manutencao = manutencaoRepository.findById(manutencaoId)
                .orElseThrow(() -> new RuntimeException("Manutenção não encontrada"));

        if (manutencao.getDataFim() != null) {
            throw new RuntimeException("Esta manutenção já foi terminada");
        }

        manutencao.setDataFim(LocalDateTime.now());
        
        // Bicicleta volta a estar disponível
        Bicicletas bicicleta = manutencao.getBicicleta();
        bicicleta.setEstadoBicicleta(EstadoBicicleta.DISPONIVEL);

        Manutencao saved = manutencaoRepository.save(manutencao);
        bicicletasRepository.save(bicicleta);

        return ManutencaoMapper.toDTO(saved);
    }

    public List<ManutencaoDTO> listarManutencoes() {
        return manutencaoRepository.findAll().stream()
                .map(ManutencaoMapper::toDTO)
                .toList();
    }

    public List<ManutencaoDTO> listarManutencoesPorBicicleta(Long bicicletaId) {
        return manutencaoRepository.findByBicicletaIdBicicleta(bicicletaId).stream()
                .map(ManutencaoMapper::toDTO)
                .toList();
    }

    public List<ManutencaoDTO> listarManutencoesPorAdministrador(Long adminId) {
        return manutencaoRepository.findByAdministradorId(adminId).stream()
                .map(ManutencaoMapper::toDTO)
                .toList();
    }


    
    // =============================================================
    // QUERIES DE NEGÓCIO
    // =============================================================
    
    public List<Object[]> bicicletaMaisTempoManutencao() {
        return manutencaoRepository.bicicletaMaisTempoManutencao();
    }
}