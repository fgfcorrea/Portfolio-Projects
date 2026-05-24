package pt.ul.fc.css.urbanwheels.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.EntregarBicicletaDTO;
import pt.ul.fc.css.urbanwheels.dto.LevantarBicicletaDTO;
import pt.ul.fc.css.urbanwheels.dto.ViagemDTO;
import pt.ul.fc.css.urbanwheels.entities.*;
import pt.ul.fc.css.urbanwheels.exceptions.*;
import pt.ul.fc.css.urbanwheels.mappers.ViagemMapper;
import pt.ul.fc.css.urbanwheels.repositories.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.LongStream.LongMapMultiConsumer;

@Service
@Transactional(isolation = Isolation.SERIALIZABLE)
public class ViagemService {

    private final ViagemRepository viagemRepository;
    private final ClienteRepository clienteRepository;
    private final BicicletasRepository bicicletasRepository;
    private final EstacaoRepository estacaoRepository;

    public ViagemService(ViagemRepository viagemRepository,
                        ClienteRepository clienteRepository,
                        BicicletasRepository bicicletasRepository,
                        EstacaoRepository estacaoRepository) {
        this.viagemRepository = viagemRepository;
        this.clienteRepository = clienteRepository;
        this.bicicletasRepository = bicicletasRepository;
        this.estacaoRepository = estacaoRepository;
    }

    public ViagemDTO levantarBicicleta(LevantarBicicletaDTO dto) {
        // Validar cliente
        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new UserNotFoundException("Cliente não encontrado"));

        // Validar bicicleta
        Bicicletas bicicleta = bicicletasRepository.findById(dto.bicicletaId())
                .orElseThrow(() -> new BicicletaNotFoundException("Bicicleta não encontrada"));

        // Validar estação
        Estacao estacaoOrigem = estacaoRepository.findById(dto.estacaoOrigemId())
                .orElseThrow(() -> new EstacaoNotFoundException("Estação não encontrada"));

        // Verificar se a bicicleta está disponível
        if (bicicleta.getEstadoBicicleta() != EstadoBicicleta.DISPONIVEL) {
            throw new BicicletaNaoDisponivelException(
                "Bicicleta não está disponível. Estado atual: " + bicicleta.getEstadoBicicleta()
            );
        }

        // Verificar se a bicicleta está na estação indicada
        if (!bicicleta.getEstacao().getIdEstacao().equals(estacaoOrigem.getIdEstacao())) {
            throw new BicicletaNaoDisponivelException("Bicicleta não se encontra na estação indicada");
        }

        // Criar viagem
        Viagem viagem = new Viagem();
        viagem.setCliente(cliente);
        viagem.setBicicleta(bicicleta);
        viagem.setEstacaoOrigem(estacaoOrigem);
        viagem.setDataInicio(LocalDateTime.now());

        // Alterar estado da bicicleta
        bicicleta.setEstadoBicicleta(EstadoBicicleta.EM_USO);

        // Remover bicicleta da estação
        estacaoOrigem.removeBicicleta(bicicleta);

        // Associações bidirecionais
        cliente.addViagem(viagem);

        // Guardar
        Viagem saved = viagemRepository.save(viagem);
        bicicletasRepository.save(bicicleta);
        estacaoRepository.save(estacaoOrigem);

        return ViagemMapper.toDTO(saved);
    }

    public ViagemDTO LevantarReserva(Long id) {
        // Validar viagem
        Viagem viagem = viagemRepository.findById(id)
                .orElseThrow(() -> new ViagemNotFoundException("Viagem não encontrada"));
        if (viagem.getDataInicio() != null || viagem.getDataFim() != null) {
            throw new ViagemJaTerminadaException("Esta bicicleta Não foi reservada");
        }
        viagem.setDataInicio(LocalDateTime.now());
        Bicicletas bicicleta = viagem.getBicicleta();
        bicicleta.setEstadoBicicleta(EstadoBicicleta.EM_USO);
        Viagem saved = viagemRepository.save(viagem);
        bicicletasRepository.save(bicicleta);
        return ViagemMapper.toDTO(saved);

    }

     public void CancelarReserva(Long id) {
        // Validar viagem
        Viagem viagem = viagemRepository.findById(id)
                .orElseThrow(() -> new ViagemNotFoundException("Viagem não encontrada"));
        if (viagem.getDataInicio() != null || viagem.getDataFim() != null) {
            throw new ViagemJaTerminadaException("Esta bicicleta Não foi reservada");
        }
        Estacao estacaoOrigem = estacaoRepository.findById(viagem.getEstacaoOrigem().getIdEstacao())
                .orElseThrow(() -> new EstacaoNotFoundException("Estação de destino não encontrada"));

        
        Bicicletas bicicleta = viagem.getBicicleta();
        Cliente cliente = viagem.getCliente();
        bicicleta.setEstadoBicicleta(EstadoBicicleta.DISPONIVEL);
        estacaoOrigem.addBicicleta(bicicleta);
        bicicletasRepository.save(bicicleta);
        estacaoRepository.save(estacaoOrigem);
        cliente.getViagens().remove(viagem);
        viagemRepository.deleteById(id);
        

    }

    public ViagemDTO entregarBicicleta(EntregarBicicletaDTO dto) {
        // Validar viagem
        Viagem viagem = viagemRepository.findById(dto.viagemId())
                .orElseThrow(() -> new ViagemNotFoundException("Viagem não encontrada"));

        // Verificar se viagem já terminou
        if (viagem.getDataFim() != null) {
            throw new ViagemJaTerminadaException("Esta viagem já foi terminada");
        }

        // Validar estação destino
        Estacao estacaoDestino = estacaoRepository.findById(dto.estacaoDestinoId())
                .orElseThrow(() -> new EstacaoNotFoundException("Estação de destino não encontrada"));

        // Verificar se há espaço na estação
        if (estacaoDestino.getBicicletas().size() >= estacaoDestino.getMaxDocas()) {
            throw new EstacaoCheiaException("Estação de destino está cheia");
        }

        // Terminar viagem
        viagem.setDataFim(LocalDateTime.now());
        viagem.setEstacaoDestino(estacaoDestino);

        // Alterar estado da bicicleta
        Bicicletas bicicleta = viagem.getBicicleta();
        bicicleta.setEstadoBicicleta(EstadoBicicleta.DISPONIVEL);

        // Adicionar bicicleta à estação destino
        estacaoDestino.addBicicleta(bicicleta);

        // Guardar
        Viagem saved = viagemRepository.save(viagem);
        bicicletasRepository.save(bicicleta);
        estacaoRepository.save(estacaoDestino);

        return ViagemMapper.toDTO(saved);
    }

    public List<ViagemDTO> listarViagens() {
        return viagemRepository.findAll().stream()
                .map(ViagemMapper::toDTO)
                .toList();
    }

    public List<ViagemDTO> listarViagensPorCliente(Long clienteId) {
        return viagemRepository.findByClienteId(clienteId).stream()
                .map(ViagemMapper::toDTO)
                .toList();
    }

    public ViagemDTO obterViagem(Long id) {
        Viagem viagem = viagemRepository.findById(id)
                .orElseThrow(() -> new ViagemNotFoundException("Viagem não encontrada"));
        return ViagemMapper.toDTO(viagem);
    }

    // =============================================================
    // QUERIES DE NEGÓCIO
    // =============================================================
    
    public List<Object[]> estacaoMaisUtilizadaPorCliente(Long clienteId) {
        return viagemRepository.estacaoMaisUtilizadaPorCliente(clienteId);
    }

    public List<ViagemDTO> viagensEntreEstacoes(Long origemId, Long destinoId) {
        return viagemRepository.viagensEntreEstacoes(origemId, destinoId)
                .stream()
                .map(ViagemMapper::toDTO)
                .toList();
    }


    public ViagemDTO reservarBicicleta(LevantarBicicletaDTO dto) {
        // Validar cliente
        Cliente cliente = clienteRepository.findById(dto.clienteId())
                .orElseThrow(() -> new UserNotFoundException("Cliente não encontrado"));

        // Validar bicicleta
        Bicicletas bicicleta = bicicletasRepository.findById(dto.bicicletaId())
                .orElseThrow(() -> new BicicletaNotFoundException("Bicicleta não encontrada"));

        // Validar estação
        Estacao estacaoOrigem = estacaoRepository.findById(dto.estacaoOrigemId())
                .orElseThrow(() -> new EstacaoNotFoundException("Estação não encontrada"));

        // Verificar se a bicicleta está disponível
        if (bicicleta.getEstadoBicicleta() != EstadoBicicleta.DISPONIVEL) {
            throw new BicicletaNaoDisponivelException(
                "Bicicleta não está disponível. Estado atual: " + bicicleta.getEstadoBicicleta()
            );
        }

        // Verificar se a bicicleta está na estação indicada
        if (!bicicleta.getEstacao().getIdEstacao().equals(estacaoOrigem.getIdEstacao())) {
            throw new BicicletaNaoDisponivelException("Bicicleta não se encontra na estação indicada");
        }

        // Criar viagem
        Viagem viagem = new Viagem();
        viagem.setCliente(cliente);
        viagem.setBicicleta(bicicleta);
        viagem.setEstacaoOrigem(estacaoOrigem);
       // viagem.setDataInicio(LocalDateTime.now());

        // Alterar estado da bicicleta
        bicicleta.setEstadoBicicleta(EstadoBicicleta.RESERVADA);

        // Remover bicicleta da estação
        estacaoOrigem.removeBicicleta(bicicleta);

        // Associações bidirecionais
        cliente.addViagem(viagem);

        // Guardar
        Viagem saved = viagemRepository.save(viagem);
        bicicletasRepository.save(bicicleta);
        estacaoRepository.save(estacaoOrigem);

        return ViagemMapper.toDTO(saved);
    }

}