package pt.ul.fc.css.urbanwheels.dto.UtilizadoresDTO;

import java.util.List;
import pt.ul.fc.css.urbanwheels.dto.ManutencaoDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * @author Gabriel fc56948
 * @version 1.1
 * Contém todos os Data Transfer Objects (DTOs) relacionados ao Administrador.
 *
 * <p>Esta classe funciona como um agrupador lógico para os diversos DTOs
 * associados à entidade {@code Administrador}, permitindo uma organização
 * mais clara e modular do código.
 *
 * <p>Inclui DTOs para:
 * <ul>
 *     <li>Listagem simplificada de administradores</li>
 *     <li>Criação de administradores</li>
 *     <li>Detalhes completos com histórico de manutenções</li>
 *     <li>Consulta de administradores com mais manutenções num mês</li>
 * </ul>
 */
public class AdministradorDTO {

    // -------------------------------------------------------------------------
    // DTO: GET ADMINISTRADOR
    // -------------------------------------------------------------------------

    /**
     * DTO utilizado para devolver informações resumidas sobre um administrador.
     *
     * <p>Inclui os dados básicos e o número total de manutenções registadas.
     *
     * @param id ID único do administrador.
     * @param nome Nome completo do administrador.
     * @param email Email do administrador.
     * @param numeroManutencoes Número de manutenções realizadas pelo administrador.
     */
    public record GetAdministradorDTO(
            Long id,
            String nome,
            String email,
            String tipo,
            int numeroManutencoes
    ) {}


    // -------------------------------------------------------------------------
    // DTO: DETALHES COMPLETOS DO ADMINISTRADOR
    // -------------------------------------------------------------------------

    /**
     * DTO que representa informações detalhadas sobre um administrador.
     *
     * <p>Inclui todos os dados principais do administrador e a lista completa
     * das manutenções que ele registou.
     *
     * @param id ID do administrador.
     * @param nome Nome completo do administrador.
     * @param email Email do administrador.
     * @param manutencoes Lista das manutenções realizadas ({@link ManutencaoDTO}
     */
    public record AdministradorDetalhesDTO(
            Long id,
            String nome,
            String email,
            String tipo,
            List<ManutencaoDTO> manutencoes

    ) {}


    // -------------------------------------------------------------------------
    // DTO: ADMINISTRADORES COM MAIS MANUTENÇÕES
    // -------------------------------------------------------------------------

    /**
     * DTO utilizado para representar o resultado da consulta de administradores
     * com mais manutenções num determinado mês.
     *
     * <p>É possível que existam empates, por isso o DTO devolve uma lista
     * completa de administradores que atingiram o número máximo.
     *
     * @param administradores Lista dos administradores empatados na primeira posição.
     * @param numeroManutencoes Número total de manutenções realizadas no mês consultado.
     */
    public record AdminMaisManotencoesDTO(
            List<AdministradorDTO.GetAdministradorDTO> administradores,
            int numeroManotencoes
    ) {}


    // -------------------------------------------------------------------------
    // DTO: CRIAÇÃO DE ADMINISTRADOR
    // -------------------------------------------------------------------------

    /**
     * DTO utilizado para a criação de um novo administrador no sistema.
     *
     * <p>Inclui validações automáticas com Bean Validation para garantir
     * integridade dos dados enviados pela API.
     *
     * @param nome Nome completo do administrador. Não pode ser vazio.
     * @param email Email único e válido. Não pode ser vazio.
     * @param password Password do administrador. Não pode estar vazia.
     */
    public record CriarAdministradorDTO(
            @Schema(description = "Nome administrador", example = "Gabriel Admin")
            @NotBlank(message = "O nome não pode estar vazio.")
            String nome,

            @Schema(description = "Email único do administrador", example = "gabeadmin@gmail.com")
            @NotBlank(message = "O email não pode estar vazio.")
            @Email(message = "O email informado é inválido.")
            String email,

            @Schema(description = "Password do administrador", example = "senha123")
            @NotBlank(message = "A password não pode estar vazia.")
            String password
    ) {}

}

