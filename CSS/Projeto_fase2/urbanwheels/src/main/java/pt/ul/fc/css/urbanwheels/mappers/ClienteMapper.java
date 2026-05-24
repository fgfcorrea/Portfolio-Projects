package pt.ul.fc.css.urbanwheels.mappers;
import java.util.stream.Collectors;

import org.mindrot.jbcrypt.BCrypt;

import pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO;
import pt.ul.fc.css.urbanwheels.entities.Cliente;

/**
 * @author Gabriel fc56948
 * @version 1.0
 * Classe responsável por converter objetos entre a entidade {@link Cliente}
 * e os diferentes Data Transfer Objects (DTOs) associados ao cliente.
 *
 * <p>Os mappers são essenciais para desacoplar as entidades do domínio
 * das representações expostas pela API, garantindo segurança, encapsulamento
 * e clareza no transporte de dados.
 *
 * <p>Inclui:
 * <ul>
 *     <li>Conversão de {@code Cliente} para DTO simplificado</li>
 *     <li>Conversão de DTO de criação para a entidade {@code Cliente}</li>
 *     <li>Conversão de {@code Cliente} para DTO detalhado com histórico</li>
 * </ul>
 */
public class ClienteMapper {

    /**
     * Converte a entidade {@link Cliente} para o DTO {@link ClienteDTO.GetClienteDTO},
     * utilizado para devoluções simples, listagens ou respostas compactas.
     *
     * <p>Inclui apenas informações essenciais, como:
     * <ul>
     *     <li>ID</li>
     *     <li>Nome</li>
     *     <li>Email</li>
     *     <li>Tipo de subscrição</li>
     *     <li>Número total de viagens realizadas</li>
     * </ul>
     *
     * @param cliente entidade {@code Cliente} a ser convertida.
     * @return uma instância de {@code GetClienteDTO} com os dados essenciais do cliente.
     */
    public static ClienteDTO.GetClienteDTO toDTO(Cliente cliente) {
        return new ClienteDTO.GetClienteDTO(
                cliente.getId(),
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getTipoSubscricao(),
                "cliente",
                cliente.getViagens() != null ? cliente.getViagens().size() : 0
        );
    }

    /**
     * Converte o DTO {@link ClienteDTO.CriarClienteDTO} para uma nova instância
     * da entidade {@link Cliente}.
     *
     * <p>Responsável por:
     * <ul>
     *     <li>Gerar e aplicar o hash seguro da password usando BCrypt</li>
     *     <li>Construir corretamente o objeto de domínio</li>
     * </ul>
     *
     * @param dto DTO contendo os dados necessários para criação de um cliente.
     * @return um novo objeto {@code Cliente} pronto para ser persistido.
     */
    public static Cliente fromCreateDTO(ClienteDTO.CriarClienteDTO dto) {
        String hash = BCrypt.hashpw(dto.password(), BCrypt.gensalt());
        return new Cliente(
                dto.nome(),
                dto.email(),
                hash,
                dto.tipoSubscricao()
        );
    }

    /**
     * Converte a entidade {@link Cliente} para um DTO detalhado
     * {@link ClienteDTO.ClienteDetalhesDTO}, contendo todas as informações relevantes,
     * incluindo o histórico completo de viagens do cliente.
     *
     * <p>Usado principalmente nas páginas de perfil ou endpoints de detalhes do cliente.</p>
     *
     * @param cliente entidade {@code Cliente} a ser convertida.
     * @return DTO completo com dados do cliente e sua lista de viagens.
     */
    public static ClienteDTO.ClienteDetalhesDTO detalhesDTO(Cliente cliente) {
        return new ClienteDTO.ClienteDetalhesDTO(
                cliente.getId(),
                cliente.getNome(),
                cliente.getEmail(),
                cliente.getTipoSubscricao(),
                "Cliente",
                cliente.getViagens().stream()
                        .map(ViagemMapper::toDTO)
                        .collect(Collectors.toList()
     
                      )
        );
    }
}
