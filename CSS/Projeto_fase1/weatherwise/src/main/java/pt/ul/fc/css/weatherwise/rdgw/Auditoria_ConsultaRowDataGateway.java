package pt.ul.fc.css.weatherwise.rdgw;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;

/**
 * Row Data Gateway para a tabela {@code Auditoria_Consulta}.
 * <p>
 * Esta classe fornece acesso direto aos registos da tabela de auditorias,
 * permitindo inserir novas consultas, listar todas as auditorias,
 * contar consultas por localidade e identificar o utilizador mais ativo
 * numa determinada localidade.
 * </p>
 *
 * <p>
 * Cada instância desta classe representa uma linha (row) da tabela
 * {@code Auditoria_Consulta}.
 * </p>
 *
 * @author Gabriel Nº56948 
 * @version 1.0
 */
public class Auditoria_ConsultaRowDataGateway {

    /** Identificador único da auditoria. */
    private int id_auditoria;

    /** Identificador do utilizador associado à consulta. */
    private int id_utilizador;

    /** Identificador da localidade consultada. */
    private int id_localidade;

    /** Data e hora em que a consulta foi registada. */
    private Timestamp data_hora;

    /** Nome do utilizador (obtido por join, não persistido). */
    private String nomeUtilizador;

    /** Nome da localidade (obtido por join, não persistido). */
    private String nomeLocalidade;

    // ===================== QUERIES SQL =====================

    /** Query para obter todas as auditorias com join às tabelas Utilizador e Localidade. */
    private static final String GET_ALL =
        "SELECT a.id_auditoria, u.nome AS utilizador, l.nome AS localidade, a.data_hora " +
        "FROM Auditoria_Consulta a " +
        "JOIN Utilizador u ON a.id_user = u.id_user " +
        "JOIN Localidade l ON a.id_localidade = l.id_localidade " +
        "ORDER BY a.id_auditoria ASC";

    /** Query para contar o número de consultas realizadas a uma localidade específica. */
    private static final String GET_NLOCALIDADE =
        "SELECT COUNT(*) AS total " +
        "FROM Auditoria_Consulta " +
        "WHERE id_localidade = ?;";

    /** Query para obter o utilizador mais ativo numa determinada localidade. */
    private static final String GET_USERLOCALIDADE =
        "SELECT id_user " +
        "FROM Auditoria_Consulta " +
        "WHERE id_localidade = ? " +
        "GROUP BY id_user " +
        "ORDER BY COUNT(*) DESC " +
        "LIMIT 1;";

    /** Query para inserir um novo registo de auditoria e retornar o ID e a data/hora. */
    private static final String INSERT_AUDITORIA =
        "INSERT INTO Auditoria_Consulta (id_user, id_localidade) VALUES (?, ?);";


    // ===================== CONSTRUTORES =====================

    /** Construtor vazio. */
    public Auditoria_ConsultaRowDataGateway() {}

    /**
     * Construtor para inicializar uma nova auditoria antes da inserção.
     *
     * @param id_utilizador  identificador do utilizador
     * @param id_localidade  identificador da localidade consultada
     */
    public Auditoria_ConsultaRowDataGateway(int id_utilizador, int id_localidade) {
        this.id_utilizador = id_utilizador;
        this.id_localidade = id_localidade;
    }

    // ===================== GETTERS E SETTERS =====================

    public int get_idAuditoria() { return id_auditoria; }
    public void set_idAuditoria(int id_auditoria) { this.id_auditoria = id_auditoria; }

    public Timestamp get_dataHora() { return data_hora; }
    public void set_dataHora(Timestamp data_hora) { this.data_hora = data_hora; }

    public String getNomeUtilizador() { return nomeUtilizador; }
    public void setNomeUtilizador(String nomeUtilizador) { this.nomeUtilizador = nomeUtilizador; }

    public String getNomeLocalidade() { return nomeLocalidade; }
    public void setNomeLocalidade(String nomeLocalidade) { this.nomeLocalidade = nomeLocalidade; }

    public int getidUtilizador() { return id_utilizador; }
    public void setidUtilizador(int id_utilizador) { this.id_utilizador = id_utilizador; }

    public int getidLocalidade() { return id_localidade; }
    public void setidLocalidade(int id_localidade) { this.id_localidade = id_localidade; }

    // ===================== MÉTODOS PRINCIPAIS =====================

    /**
     * Obtém todas as auditorias registadas no sistema, incluindo o nome do
     * utilizador, localidade e data/hora.
     *
     * @return lista de objetos {@link Auditoria_ConsultaRowDataGateway} representando todas as auditorias
     * @throws PersistenceException se ocorrer um erro de acesso à base de dados
     */
    public static List<Auditoria_ConsultaRowDataGateway> getAll_auditoria() throws PersistenceException {
        List<Auditoria_ConsultaRowDataGateway> auditorias = new ArrayList<>();

        try (PreparedStatement statement = DataSource.INSTANCE.prepare(GET_ALL);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                Auditoria_ConsultaRowDataGateway auditoria = load(rs);
                auditorias.add(auditoria);
            }

        } catch (SQLException e) {
            throw new PersistenceException("Erro ao obter registos de auditoria", e);
        }

        return auditorias;
    }

    /**
     * Obtém o ID do utilizador que mais consultou uma determinada localidade.
     *
     * @param idLocalidade identificador da localidade
     * @return o ID do utilizador mais ativo, ou 0 se nenhum registo existir
     * @throws PersistenceException se ocorrer um erro de acesso à base de dados
     */
    public static int getUserByLocalidadeUser(int idLocalidade) throws PersistenceException {
        try (PreparedStatement statement = DataSource.INSTANCE.prepare(GET_USERLOCALIDADE)) {
            statement.setInt(1, idLocalidade);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_user");
                } else {
                    return 0;
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Erro ao encontrar utilizador para a localidade ID " + idLocalidade, e);
        }
    }

    /**
     * Conta quantas vezes uma localidade foi consultada no sistema.
     *
     * @param idLocalidade identificador da localidade
     * @return número total de consultas
     * @throws PersistenceException se ocorrer um erro de acesso à base de dados
     */
    public static int countConsultasByLocalidade(int idLocalidade) throws PersistenceException {
        try (PreparedStatement statement = DataSource.INSTANCE.prepare(GET_NLOCALIDADE)) {
            statement.setInt(1, idLocalidade);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                } else {
                    return 0;
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException("Erro ao contar consultas para a localidade ID " + idLocalidade, e);
        }
    }

    /**
     * Insere uma nova auditoria na base de dados e atualiza o objeto atual
     * com o ID e a data/hora gerados.
     *
     * @return o próprio objeto {@link Auditoria_ConsultaRowDataGateway} atualizado, ou {@code null} em caso de erro
     * @throws PersistenceException se ocorrer um erro de acesso à base de dados
     */
    public Auditoria_ConsultaRowDataGateway insert() throws PersistenceException {
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DataSource.INSTANCE.getConnection();
            stmt = conn.prepareStatement(INSERT_AUDITORIA, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setInt(1, id_utilizador);
            stmt.setInt(2, id_localidade);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        this.id_auditoria = generatedKeys.getInt(1);
                    }
                }

                // Obter data_hora
                String selectQuery = "SELECT data_hora , id_auditoria FROM Auditoria_Consulta WHERE id_auditoria = ?";
                try (PreparedStatement selectStmt = conn.prepareStatement(selectQuery)) {
                    selectStmt.setInt(1, this.id_auditoria);
                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (rs.next()) {
                            this.data_hora = rs.getTimestamp("data_hora");
                            this.id_auditoria = rs.getInt("id_auditoria");
                        }
                    }
                }
            }

            return this;
        } catch (SQLException e) {
            throw new PersistenceException("Error preparing statement", e);
        } finally {
            if (stmt != null) try { stmt.close(); } catch (SQLException e) {}
        }
    }

    /**
     * Carrega um objeto {@link Auditoria_ConsultaRowDataGateway} a partir de um {@link ResultSet}.
     *
     * @param rs ResultSet com os dados da auditoria
     * @return um objeto {@link Auditoria_ConsultaRowDataGateway} completamente populado
     * @throws RecordNotFoundException se ocorrer erro ao processar o ResultSet
     */
    private static Auditoria_ConsultaRowDataGateway load(ResultSet rs) throws RecordNotFoundException {
        try {
            Auditoria_ConsultaRowDataGateway auditoria = new Auditoria_ConsultaRowDataGateway();
            auditoria.set_idAuditoria(rs.getInt("id_auditoria"));
            auditoria.setNomeUtilizador(rs.getString("utilizador"));
            auditoria.setNomeLocalidade(rs.getString("localidade"));
            auditoria.set_dataHora(rs.getTimestamp("data_hora"));
            return auditoria;
        } catch (SQLException e) {
            throw new RecordNotFoundException("Erro ao carregar registo de auditoria", e);
        }
    }
}
