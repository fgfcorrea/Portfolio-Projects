package pt.ul.fc.css.urbanwheels.mappers;
import java.util.stream.Collectors;

import org.mindrot.jbcrypt.BCrypt;

import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO;
import pt.ul.fc.css.urbanwheels.entities.Administrador;

/**
 * @author Gabriel fc56948
 * @version 1.0
 * Classe responsável por converter a entidade {@link Administrador} para os diferentes
 * Data Transfer Objects (DTOs) associados, bem como transformar DTOs de criação
 * em entidades prontas para persistência.
 *
 * <p>O mapper garante a separação entre modelo de domínio e modelo exposto ao cliente,
 * assegurando segurança, isolamento e clareza na API.</p>
 *
 * <p>Operações suportadas:
 * <ul>
 *     <li>Conversão entidade → DTO simples</li>
 *     <li>Conversão DTO de criação → entidade</li>
 *     <li>Conversão entidade → DTO detalhado com lista de manutenções</li>
 * </ul>
 */
public class AdministradorMapper {

    /**
     * Converte um objeto {@link Administrador} para o DTO {@link AdministradorDTO.GetAdministradorDTO},
     * utilizado para listagens e retornos compactos.
     *
     * <p>Inclui:
     * <ul>
     *     <li>ID</li>
     *     <li>Nome</li>
     *     <li>Email</li>
     *     <li>Total de manutenções registradas</li>
     * </ul>
     *
     * @param admin administração a ser convertida.
     * @return instância de {@code GetAdministradorDTO} com dados básicos do administrador.
     */
    public static AdministradorDTO.GetAdministradorDTO toDTO(Administrador admin) {
        return new AdministradorDTO.GetAdministradorDTO(
                admin.getId(),
                admin.getNome(),
                admin.getEmail(),
                "admin",
                admin.getManutencoesRegistadas() != null
                        ? admin.getManutencoesRegistadas().size()
                        : 0
        );
    }

    /**
     * Converte o DTO {@link AdministradorDTO.CriarAdministradorDTO} para uma nova
     * instância da entidade {@link Administrador}.
     *
     * <p>Funções principais:</p>
     * <ul>
     *     <li>Gerar hash seguro da password utilizando BCrypt</li>
     *     <li>Construir objeto {@code Administrador} pronto para salvar na base de dados</li>
     * </ul>
     *
     * @param dto DTO contendo os dados enviados pelo cliente para criação.
     * @return uma instância nova de {@code Administrador}.
     */
    public static Administrador fromCreateDTO(AdministradorDTO.CriarAdministradorDTO dto) {
        String hash = BCrypt.hashpw(dto.password(), BCrypt.gensalt());
        return new Administrador(
                dto.nome(),
                dto.email(),
                hash
        );
    }

    /**
     * Converte a entidade {@link Administrador} para o DTO detalhado
     * {@link AdministradorDTO.AdministradorDetalhesDTO}, incluindo:
     *
     * <ul>
     *     <li>ID</li>
     *     <li>Nome</li>
     *     <li>Email</li>
     *     <li>Lista das manutenções realizadas</li>
     * </ul>
     *
     * <p>Este DTO é utilizado pelos endpoints de detalhe e perfis administrativos.</p>
     *
     * @param admin entidade {@code Administrador} a ser convertida.
     * @return DTO detalhado contendo inclusive a lista de manutenções.
     */
    public static AdministradorDTO.AdministradorDetalhesDTO DetalhestoDTO(Administrador admin) {
        return new AdministradorDTO.AdministradorDetalhesDTO(
                admin.getId(),
                admin.getNome(),
                admin.getEmail(),
                "admin",
                admin.getManutencoesRegistadas().stream()
                        .map(ManutencaoMapper::toDTO)
                        .collect(Collectors.toList())
        );
    }
}

