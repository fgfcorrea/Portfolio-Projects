package pt.ul.fc.css.urbanwheels.services;
import org.springframework.stereotype.Service;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import pt.ul.fc.css.urbanwheels.repositories.AdministradorRepository;
import pt.ul.fc.css.urbanwheels.repositories.ClienteRepository;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.TodosUtilizadoresDTO;
import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.UserLogin.LoginUserDTO;
import pt.ul.fc.css.urbanwheels.mappers.ClienteMapper;
import pt.ul.fc.css.urbanwheels.mappers.AdministradorMapper;
import pt.ul.fc.css.urbanwheels.entities.Administrador;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.Utilizador;
import pt.ul.fc.css.urbanwheels.exceptions.EmailAlreadyExistsException;
import pt.ul.fc.css.urbanwheels.exceptions.InvalidCredentialsException;
import pt.ul.fc.css.urbanwheels.exceptions.InvalidSubscriptionTypeException;
import pt.ul.fc.css.urbanwheels.exceptions.UserNotFoundException;
import pt.ul.fc.css.urbanwheels.repositories.UtilizadorRepository;
import pt.ul.fc.css.urbanwheels.repositories.ViagemRepository;
import pt.ul.fc.css.urbanwheels.repositories.ManutencaoRepository;

/**
 * Serviço responsável pela gestão de utilizadores (Clientes e Administradores).
 * 
 * <p>Este serviço centraliza operações como:
 * <ul>
 *   <li>Criação de clientes e administradores</li>
 *   <li>Verificação de email duplicado</li>
 *   <li>Obtenção de detalhes completos de um utilizador</li>
 *   <li>Listagem de todos os utilizadores</li>
 *   <li>Cálculo dos clientes com mais viagens num mês</li>
 *   <li>Cálculo dos administradores com mais manutenções num mês</li>
 * </ul>
 *
 * <p>Utiliza múltiplos repositórios e mapeadores DTO para devolver respostas
 * adequadas ao consumidor da API.
 * @author Gabriel fc56948
 * @version 1.0
 */
@Service
public class UtilizadorService {

    // -------------------------------------------------------------------------
    // DEPENDÊNCIAS
    // -------------------------------------------------------------------------

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private AdministradorRepository administradorRepository;

    @Autowired
    private UtilizadorRepository utilizadorRepository;
    
    @Autowired
    private ViagemRepository viagemRepository;

    @Autowired
    private ManutencaoRepository manutencaoRepository;


    // -------------------------------------------------------------------------
    // MÉTODOS AUXILIARES
    // -------------------------------------------------------------------------

    /**
     * Verifica se já existe um utilizador com o email fornecido.
     *
     * @param email Email a verificar.
     * @return {@code true} se o email já estiver registado.
     */
    public boolean emailExists(String email) {
        return utilizadorRepository.existsByEmail(email);
    }


    // -------------------------------------------------------------------------
    // CRIAÇÃO DE UTILIZADORES
    // -------------------------------------------------------------------------

    /**
     * Cria um novo Administrador no sistema.
     *
     * <p>Antes de persistir os dados, valida:
     * <ul>
     *   <li>Se o email já está registado</li>
     * </ul>
     *
     * @param dto Dados necessários para criar um administrador.
     * @return DTO do administrador criado.
     * @throws EmailAlreadyExistsException caso o email já esteja registado.
     */
    public AdministradorDTO.GetAdministradorDTO adduser(AdministradorDTO.CriarAdministradorDTO dto) {

        if (emailExists(dto.email())) {
            throw new EmailAlreadyExistsException(dto.email());
        }

        Administrador adm = AdministradorMapper.fromCreateDTO(dto);
        adm = administradorRepository.save(adm);

        return AdministradorMapper.toDTO(adm);
    }

    /**
     * Cria um novo Cliente no sistema.
     *
     * <p>Antes de persistir os dados, valida:
     * <ul>
     *   <li>Email duplicado</li>
     *   <li>Tipo de subscrição nulo</li>
     * </ul>
     *
     * @param dto Dados do cliente a criar.
     * @return DTO do cliente criado.
     * @throws EmailAlreadyExistsException caso o email já esteja registado.
     * @throws InvalidSubscriptionTypeException caso o tipo de subscrição seja nulo.
     */
    public ClienteDTO.GetClienteDTO adduser(ClienteDTO.CriarClienteDTO dto) {

        if (emailExists(dto.email())) {
            throw new EmailAlreadyExistsException(dto.email());
        }

        if (dto.tipoSubscricao() == null) {
            throw new InvalidSubscriptionTypeException("null");
        }

        Cliente cliente = ClienteMapper.fromCreateDTO(dto);
        cliente = clienteRepository.save(cliente);

        return ClienteMapper.toDTO(cliente);
    }


    // -------------------------------------------------------------------------
    // OBTENÇÃO DE DETALHES
    // -------------------------------------------------------------------------

    /**
     * Obtém os detalhes completos de um utilizador (cliente ou administrador).
     *
     * <p>O serviço identifica dinamicamente o subtipo de utilizador:
     * <ul>
     *   <li>Se for Cliente, devolve {@link ClienteDTO.ClienteDetalhesDTO}</li>
     *   <li>Se for Administrador, devolve {@link AdministradorDTO.AdministradorDetalhesDTO}</li>
     * </ul>
     *
     * @param id ID do utilizador.
     * @return DTO específico ao tipo de utilizador.
     * @throws UserNotFoundException caso o utilizador não exista.
     */
    public Object getDetalhes(Long id) {

        Utilizador u = utilizadorRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (u instanceof Cliente cliente) {
            return ClienteMapper.detalhesDTO(cliente);
        }

        if (u instanceof Administrador admin) {
            return AdministradorMapper.DetalhestoDTO(admin);
        }

        throw new RuntimeException("Tipo de utilizador desconhecido.");
    }


    // -------------------------------------------------------------------------
    // LISTAGEM DE UTILIZADORES
    // -------------------------------------------------------------------------

    /**
     * Obtém todas as entidades do sistema separadas por tipo:
     * <ul>
     *   <li>Lista de clientes</li>
     *   <li>Lista de administradores</li>
     * </ul>
     *
     * @return DTO contendo as duas listas.
     */
    public TodosUtilizadoresDTO getTodos() {

        List<ClienteDTO.GetClienteDTO> clientes = clienteRepository.findAll()
                .stream()
                .map(ClienteMapper::toDTO)
                .toList();

        List<AdministradorDTO.GetAdministradorDTO> administradores = administradorRepository.findAll()
                .stream()
                .map(AdministradorMapper::toDTO)
                .toList();

        return new TodosUtilizadoresDTO(clientes, administradores);
    }


    // -------------------------------------------------------------------------
    // ESTATÍSTICAS: CLIENTES COM MAIS VIAGENS
    // -------------------------------------------------------------------------

    /**
     * Obtém os clientes que realizaram mais viagens num dado mês.
     *
     * <p>O método realiza:
     * <ol>
     *   <li>Consulta agregada das viagens por cliente</li>
     *   <li>Identificação do maior número de viagens</li>
     *   <li>Seleção dos clientes que atingiram esse valor (pode haver empate)</li>
     *   <li>Conversão para DTO</li>
     * </ol>
     *
     * @param mes Mês (1-12)
     * @return DTO contendo os clientes empatados em primeiro lugar e nº de viagens.
     */
    public ClienteDTO.ClientesMaisViagensDTO clientesComMaisViagens(int mes) {

        List<Object[]> resultados = viagemRepository.countViagensPorClienteNoMes(mes);

        if (resultados.isEmpty()) {
            return new ClienteDTO.ClientesMaisViagensDTO(List.of(), 0);
        }

        int max = resultados.stream()
                .mapToInt(r -> ((Long) r[1]).intValue())
                .max()
                .orElse(0);

        List<Long> idsTopClientes = resultados.stream()
                .filter(r -> ((Long) r[1]).intValue() == max)
                .map(r -> (Long) r[0])
                .toList();

        List<ClienteDTO.GetClienteDTO> clientes = idsTopClientes.stream()
                .map(id -> clienteRepository.findById(id).orElseThrow())
                .map(ClienteMapper::toDTO)
                .toList();

        return new ClienteDTO.ClientesMaisViagensDTO(clientes, max);
    }


    // -------------------------------------------------------------------------
    // ESTATÍSTICAS: ADMINISTRADORES COM MAIS MANUTENÇÕES
    // -------------------------------------------------------------------------

    /**
     * Obtém os administradores que realizaram mais manutenções num dado mês.
     *
     * <p>O método segue a mesma lógica que o método para clientes:
     * identifica o número máximo de manutenções e devolve todos os administradores
     * que atingiram esse valor.
     *
     * @param mes Mês (1-12)
     * @return DTO contendo os administradores em primeiro lugar e nº de manutenções.
     */
    public AdministradorDTO.AdminMaisManotencoesDTO AdminComMaisManotencoes(int mes) {

        List<Object[]> resultados = manutencaoRepository.countManotencoesNoMes(mes);

        if (resultados.isEmpty()) {
            return new AdministradorDTO.AdminMaisManotencoesDTO(List.of(), 0);
        }

        int max = resultados.stream()
                .mapToInt(r -> ((Long) r[1]).intValue())
                .max()
                .orElse(0);

        List<Long> idsTopAdmin = resultados.stream()
                .filter(r -> ((Long) r[1]).intValue() == max)
                .map(r -> (Long) r[0])
                .toList();

        List<AdministradorDTO.GetAdministradorDTO> administradores = idsTopAdmin.stream()
                .map(id -> administradorRepository.findById(id).orElseThrow())
                .map(AdministradorMapper::toDTO)
                .toList();

        return new AdministradorDTO.AdminMaisManotencoesDTO(administradores, max);
    }

    public Object loginUser(LoginUserDTO dto) {


    Utilizador user = utilizadorRepository.findByEmail(dto.email())
            .orElseThrow(InvalidCredentialsException::new);

    
    if (!BCrypt.checkpw(dto.password(), user.getPassword())) {
        throw new InvalidCredentialsException();
    }
    if(user instanceof Cliente cliente) {
        return ClienteMapper.toDTO(cliente);
    }
      if (user instanceof Administrador administrador) {
        return AdministradorMapper.toDTO(administrador); 
    }
    return null;
    
}
}

