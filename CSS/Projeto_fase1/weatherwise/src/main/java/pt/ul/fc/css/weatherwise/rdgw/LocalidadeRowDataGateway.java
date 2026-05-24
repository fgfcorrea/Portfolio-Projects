package pt.ul.fc.css.weatherwise.rdgw;

import java.sql.*;
import java.math.BigDecimal;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;

/**
 * Row Data Gateway para a tabela {@code Localidade}.
 * <p>
 * Esta classe representa o acesso direto aos registos da tabela de localidades,
 * permitindo consultar dados de uma localidade específica por ID ou por nome.
 * </p>
 *
 * <p>
 * Cada instância desta classe representa uma linha (row) da tabela
 * {@code Localidade}, com os respetivos atributos e métodos de acesso.
 * </p>
 *
 * <p>
 * A classe segue o padrão <b>Row Data Gateway</b>, permitindo isolar a lógica
 * de persistência e fornecer uma interface orientada a objetos para o acesso à base de dados.
 * </p>
 *
 * @author Gabriel Cordeiro Nº56948
 * @version 1.0
 */
public class LocalidadeRowDataGateway {

    /** Identificador único da localidade. */
    private int id_localidade;

    /** Nome da localidade (exemplo: Lisboa, Porto, Braga). */
    private String nome;

    /** Latitude geográfica da localidade. */
    private BigDecimal latitude;

    /** Longitude geográfica da localidade. */
    private BigDecimal longitude;

    // ===================== QUERIES SQL =====================

    /** Query para procurar uma localidade pelo seu ID. */
    private static final String GETBYID =
        "SELECT l.id_localidade, l.nome, l.latitude, l.longitude FROM Localidade l " +
        "WHERE id_localidade = ?";

    /** Query para procurar uma localidade pelo seu nome. */
    private static final String GETBYNOME =
        "SELECT l.id_localidade, l.nome, l.latitude, l.longitude FROM Localidade l " +
        "WHERE nome = ?";

    // ===================== CONSTRUTORES =====================

    /** Construtor vazio. */
    public LocalidadeRowDataGateway() {}

    /**
     * Construtor para criar uma nova instância de {@code LocalidadeRowDataGateway}.
     *
     * @param nome nome da localidade
     * @param latitude latitude geográfica
     * @param longitude longitude geográfica
     */
    public LocalidadeRowDataGateway(String nome, BigDecimal latitude, BigDecimal longitude) {
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // ===================== GETTERS E SETTERS =====================

    /** @return o ID da localidade */
    public int getIdLocalidade() { return id_localidade; }

    /** @param id_localidade define o ID da localidade */
    public void setIdLocalidade(int id_localidade) { this.id_localidade = id_localidade; }

    /** @return o nome da localidade */
    public String getNome() { return nome; }

    /** @param nome define o nome da localidade */
    public void setNome(String nome) { this.nome = nome; }

    /** @return a latitude da localidade */
    public BigDecimal getLatitude() { return latitude; }

    /** @param latitude define a latitude da localidade */
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }

    /** @return a longitude da localidade */
    public BigDecimal getLongitude() { return longitude; }

    /** @param longitude define a longitude da localidade */
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }

    // ===================== MÉTODOS PRINCIPAIS =====================

    /**
     * Pesquisa uma localidade com base no seu ID.
     *
     * @param id_localidade identificador da localidade a procurar
     * @return um objeto {@link LocalidadeRowDataGateway} se encontrado, ou {@code null} caso contrário
     * @throws PersistenceException se ocorrer um erro de acesso à base de dados
     */
    public static LocalidadeRowDataGateway searchByid(int id_localidade) throws PersistenceException {
        try (PreparedStatement statement = DataSource.INSTANCE.prepare(GETBYID)) {
            statement.setInt(1, id_localidade);

            try (ResultSet rs = statement.executeQuery()) {
                return load(rs);
            } catch (RecordNotFoundException e) {
                return null; // Nenhum resultado encontrado
            }

        } catch (SQLException e) {
            throw new PersistenceException(
                "Erro interno ao obter dados da localidade ID " + id_localidade, e
            );
        }
    }

    /**
     * Pesquisa uma localidade com base no seu nome.
     *
     * @param localidade nome da localidade (exemplo: "Lisboa")
     * @return um objeto {@link LocalidadeRowDataGateway} se encontrado, ou {@code null} caso contrário
     * @throws PersistenceException se ocorrer um erro de acesso à base de dados
     */
    public static LocalidadeRowDataGateway searchByLocalidade(String localidade) throws PersistenceException {
        try (PreparedStatement statement = DataSource.INSTANCE.prepare(GETBYNOME)) {
            statement.setString(1, localidade);

            try (ResultSet rs = statement.executeQuery()) {
                return load(rs);
            } catch (RecordNotFoundException e) {
                return null; // Nenhum resultado encontrado
            }

        } catch (SQLException e) {
            throw new PersistenceException(
                "Erro interno ao obter dados da localidade: " + localidade, e
            );
        }
    }

    /**
     * Cria e devolve um objeto {@link LocalidadeRowDataGateway} a partir de um {@link ResultSet}.
     * <p>
     * Este método é utilizado internamente pelos métodos de pesquisa para transformar
     * os resultados da base de dados num objeto Java.
     * </p>
     *
     * @param rs o {@link ResultSet} que contém os dados da localidade
     * @return um objeto {@link LocalidadeRowDataGateway} com os dados preenchidos
     * @throws RecordNotFoundException se o {@link ResultSet} estiver vazio ou ocorrer erro ao ler os dados
     */
    public static LocalidadeRowDataGateway load(ResultSet rs) throws RecordNotFoundException {
        try {
            if (!rs.next()) {
                throw new RecordNotFoundException("Localidade não encontrada");
            }

            LocalidadeRowDataGateway localidade = new LocalidadeRowDataGateway(
                rs.getString("nome"),
                rs.getBigDecimal("latitude"),
                rs.getBigDecimal("longitude")
            );

            localidade.setIdLocalidade(rs.getInt("id_localidade"));
            return localidade;

        } catch (SQLException e) {
            throw new RecordNotFoundException("Erro ao carregar dados da localidade", e);
        }
    }
}
