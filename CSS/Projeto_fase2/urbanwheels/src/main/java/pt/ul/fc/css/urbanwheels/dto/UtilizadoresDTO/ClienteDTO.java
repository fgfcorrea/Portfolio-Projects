package pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO;
import pt.ul.fc.css.urbanwheels.entities.TipoSubscricao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import pt.ul.fc.css.urbanwheels.dto.ViagemDTO;
/**
 * @author Gabriel fc56048
 * @version 1.0
 * Contém todos os Data Transfer Objects (DTOs) relacionados ao Cliente.
 *
 * <p>Esta classe serve como um agrupador lógico para todos os DTOs referentes
 * à entidade {@code Cliente}, organizando melhor o código e seguindo boas práticas
 * de modularização e clareza.
 *
 * <p>Inclui DTOs para:
 * <ul>
 *     <li>Criação de cliente</li>
 *     <li>Listagem simplificada</li>
 *     <li>Detalhes completos</li>
 *     <li>Clientes com mais viagens num mês</li>
 * </ul>
 */
public class ClienteDTO {

    // -------------------------------------------------------------------------
    // DTO: GET CLIENTE
    // -------------------------------------------------------------------------

   


    /**
     * DTO utilizado para devolver informações resumidas de um cliente.
     *
     * <p>Inclui dados básicos e o número total de viagens do cliente.
     *
     * @param id ID do cliente.
     * @param nome Nome completo do cliente.
     * @param email Email único do cliente.
     * @param tipoSubscricao Tipo de subscrição ({@link TipoSubscricao}).
     * @param numeroViagens Número total de viagens realizadas.
     */
    public record GetClienteDTO(
            Long id,
            String nome,
            String email,
            TipoSubscricao tipoSubscricao,
            String tipo,
            int numeroViagens
    ){}


    // -------------------------------------------------------------------------
    // DTO: CRIAR CLIENTE
    // -------------------------------------------------------------------------

    /**
     * DTO utilizado na criação de um cliente através da API.
     *
     * <p>Validações automáticas são aplicadas através de anotações do Bean Validation,
     * garantindo que dados obrigatórios sejam preenchidos corretamente.
     *
     * @param nome Nome completo do cliente. Não pode estar vazio.
     * @param email Email único e válido. Não pode estar vazio.
     * @param password Password do cliente. Não pode estar vazia.
     * @param tipoSubscricao Tipo de subscrição, obrigatório.
     */
    public record CriarClienteDTO(
            @Schema(description = "Nome completo do cliente", example = "Gabriel")
            @NotBlank(message = "O nome não pode estar vazio.")
            String nome,

            @Schema(description = "Email único do cliente", example = "gabriel@gmail.com")
            @NotBlank(message = "O email não pode estar vazio.")
            @Email(message = "O email informado é inválido.")
            String email,

            @Schema(description = "Password do cliente", example = "senha123")
            @NotBlank(message = "A password não pode estar vazia.")
            String password,

            @Schema(description = "Tipo de subscrição do cliente", example = "OCASIONAL")
            @NotNull(message = "O tipo de subscrição é obrigatório.")
            TipoSubscricao tipoSubscricao
    ) {}


    // -------------------------------------------------------------------------
    // DTO: CLIENTES COM MAIS VIAGENS
    // -------------------------------------------------------------------------

    /**
     * DTO que representa o resultado da consulta de clientes com mais viagens num mês.
     *
     * <p>Este DTO é usado para devolver uma lista de clientes empatados em primeiro lugar
     * com o maior número de viagens, além do valor máximo correspondente.
     *
     * @param clientes Lista de clientes que atingiram o número máximo de viagens.
     * @param numeroViagens Número total de viagens do(s) cliente(s) no mês analisado.
     */
    public record ClientesMaisViagensDTO(
            List<ClienteDTO.GetClienteDTO> clientes,
            int numeroViagens
    ) {}


    // -------------------------------------------------------------------------
    // DTO: DETALHES COMPLETOS DO CLIENTE
    // -------------------------------------------------------------------------

    /**
     * DTO contendo os detalhes completos de um cliente.
     *
     * <p>Inclui informações básicas do cliente e todo o histórico de viagens
     * associado a ele.
     *
     * @param id ID do cliente.
     * @param nome Nome completo.
     * @param email Email do cliente.
     * @param tipoSubscricao Tipo de subscrição.
     * @param historico Lista completa de viagens realizadas pelo cliente.
     */
    public record ClienteDetalhesDTO(
            Long id,
            String nome,
            String email,
            TipoSubscricao tipoSubscricao,
            String tipo,
            List<ViagemDTO> historico
          
    ) {}
}

