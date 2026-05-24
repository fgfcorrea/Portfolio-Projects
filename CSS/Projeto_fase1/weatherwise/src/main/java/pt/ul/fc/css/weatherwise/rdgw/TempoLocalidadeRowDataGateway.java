package pt.ul.fc.css.weatherwise.rdgw;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dataaccess.exception.RecordNotFoundException;
import pt.ul.fc.css.weatherwise.rdgw.LocalidadeRowDataGateway;

public class TempoLocalidadeRowDataGateway {
    private int id_condicao;
    private int id_localidade;
    private Timestamp data_registo;
    private String condicao;
    private BigDecimal temperatura;
    private Timestamp ultima_atualizacao;

    private static final String GET_LATEST_WEATHER_BY_LOCALIDADE_NAME =
        "SELECT tl.id_condicao, tl.id_localidade, tl.data_registo, tl.condicao, tl.temperatura, tl.ultima_atualizacao " +
        "FROM Tempo_localidade tl " +
        "JOIN Localidade l ON tl.id_localidade = l.id_localidade " +
        "WHERE l.nome = ? " +
        "ORDER BY tl.data_registo DESC " +
        "LIMIT 1";

    private static final String GET_WEATHER_BY_LOCALIDADE_NAME_AND_DATE =
        "SELECT tl.id_condicao, tl.id_localidade, tl.data_registo, tl.condicao, tl.temperatura, tl.ultima_atualizacao " +
        "FROM Tempo_localidade tl " +
        "JOIN Localidade l ON tl.id_localidade = l.id_localidade " +
        "WHERE l.nome = ? AND tl.data_registo = ?";

    // ✅ REMOVIDO "RETURNING" - agora compatível com H2
    private static final String INSERT_TEMPO_LOCALIDADE =
        "INSERT INTO Tempo_localidade (id_localidade, data_registo, condicao, temperatura) " +
        "VALUES (?, ?, ?, ?)";

    // ✅ REMOVIDO "RETURNING" - agora compatível com H2
    private static final String UPDATE_TEMPO_LOCALIDADE =
        "UPDATE Tempo_localidade " +
        "SET condicao = ?, temperatura = ?, ultima_atualizacao = CURRENT_TIMESTAMP " +
        "WHERE id_localidade = ? AND data_registo = ?";

    // ✅ NOVO: Query para buscar dados após UPDATE
    private static final String SELECT_AFTER_UPDATE =
        "SELECT id_condicao, ultima_atualizacao " +
        "FROM Tempo_localidade " +
        "WHERE id_localidade = ? AND data_registo = ?";


   private static final String GET_TODAY_WEATHER_BY_COORDS =
    "SELECT tl.id_condicao, tl.id_localidade, tl.data_registo, tl.condicao, tl.temperatura, tl.ultima_atualizacao " +
    "FROM Tempo_localidade tl " +
    "JOIN Localidade l ON tl.id_localidade = l.id_localidade " +
    "WHERE l.latitude = ? AND l.longitude = ? " +
    "AND DATE(tl.data_registo) = CURRENT_DATE " +
    "ORDER BY tl.data_registo ASC";

    // Constructors
    public TempoLocalidadeRowDataGateway() {}

    public TempoLocalidadeRowDataGateway(int id_localidade, Timestamp data_registo, String condicao, BigDecimal temperatura) {
        this.id_localidade = id_localidade;
        this.data_registo = data_registo;
        this.condicao = condicao;
        this.temperatura = temperatura;
    }

    // Getters and Setters
    public int getId_condicao() { return id_condicao; }
    public void setId_condicao(int id_condicao) { this.id_condicao = id_condicao; }
    public int getId_localidade() { return id_localidade; }
    public void setId_localidade(int id_localidade) { this.id_localidade = id_localidade; }
    public Timestamp getData_registo() { return data_registo; }
    public void setData_registo(Timestamp data_registo) { this.data_registo = data_registo; }
    public String getCondicao() { return condicao; }
    public void setCondicao(String condicao) { this.condicao = condicao; }
    public BigDecimal getTemperatura() { return temperatura; }
    public void setTemperatura(BigDecimal temperatura) { this.temperatura = temperatura; }
    public Timestamp getUltima_atualizacao() { return ultima_atualizacao; }
    public void setUltima_atualizacao(Timestamp ultima_atualizacao) { this.ultima_atualizacao = ultima_atualizacao; }

    // Fetch latest weather by location name
    public static TempoLocalidadeRowDataGateway meteorologia_corrente(String localidade_nome, Timestamp date) throws PersistenceException {
        String sql;
        boolean specificDate = date != null;

        if (specificDate) {
            sql = GET_WEATHER_BY_LOCALIDADE_NAME_AND_DATE;
        } else {
            sql = GET_LATEST_WEATHER_BY_LOCALIDADE_NAME;
        }

        try (PreparedStatement stmt = DataSource.INSTANCE.prepare(sql)) {
            stmt.setString(1, localidade_nome);
            if (specificDate) {
                stmt.setTimestamp(2, date);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                return loadWeather(rs);
            }
        } catch (SQLException e) {
            throw new PersistenceException("Internal error getting weather data for localidade " + localidade_nome, e);
        }
    }

    public static TempoLocalidadeRowDataGateway meteorologia_corrente(String localidade_nome) throws PersistenceException {
        return meteorologia_corrente(localidade_nome, null);
    }

    // ✅ MÉTODO INSERT MODIFICADO - Usa getGeneratedKeys()
    public void insert() throws PersistenceException {
        // ✅ FIX: Adicionar Statement.RETURN_GENERATED_KEYS
        Connection conn = null;
        PreparedStatement stmt = null;
        
        try {
            conn = DataSource.INSTANCE.getConnection();
            stmt = conn.prepareStatement(INSERT_TEMPO_LOCALIDADE, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setInt(1, id_localidade);
            stmt.setTimestamp(2, data_registo);
            stmt.setString(3, condicao);
            stmt.setBigDecimal(4, temperatura);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        this.id_condicao = generatedKeys.getInt(1);
                        System.out.println("✓ Registo inserido com ID=" + this.id_condicao);
                    } else {
                        throw new PersistenceException("Insert failed, no ID generated");
                    }
                }

                // Buscar ultima_atualizacao
                String selectQuery = "SELECT ultima_atualizacao FROM Tempo_localidade WHERE id_condicao = ?";
                try (PreparedStatement selectStmt = conn.prepareStatement(selectQuery)) {
                    selectStmt.setInt(1, this.id_condicao);
                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (rs.next()) {
                            this.ultima_atualizacao = rs.getTimestamp("ultima_atualizacao");
                        }
                    }
                }
            } else {
                throw new PersistenceException("Insert failed, no rows affected");
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error inserting weather record", e);
        } finally {
            if (stmt != null) try { stmt.close(); } catch (SQLException e) {}
        }
    }

    // ✅ MÉTODO UPDATE MODIFICADO - Usa SELECT após UPDATE
    public void update() throws PersistenceException {
        try (PreparedStatement stmt = DataSource.INSTANCE.prepare(UPDATE_TEMPO_LOCALIDADE)) {
            // 1. Configurar parâmetros
            stmt.setString(1, condicao);
            stmt.setBigDecimal(2, temperatura);
            // Parâmetro 3 removido (CURRENT_TIMESTAMP é usado diretamente no SQL)
            stmt.setInt(3, id_localidade);
            stmt.setTimestamp(4, data_registo);

            // 2. Executar UPDATE
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                // 3. Buscar id_condicao e ultima_atualizacao com SELECT
                try (PreparedStatement selectStmt = DataSource.INSTANCE.prepare(SELECT_AFTER_UPDATE)) {
                    selectStmt.setInt(1, id_localidade);
                    selectStmt.setTimestamp(2, data_registo);

                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (rs.next()) {
                            this.id_condicao = rs.getInt("id_condicao");
                            this.ultima_atualizacao = rs.getTimestamp("ultima_atualizacao");
                            System.out.println("✓ Registo atualizado: ID=" + this.id_condicao);
                        }
                    }
                }
            } else {
                throw new PersistenceException("Update failed, no rows affected");
            }

        } catch (SQLException e) {
            throw new PersistenceException("Error updating weather record", e);
        }
    }

    // Load from ResultSet
    private static TempoLocalidadeRowDataGateway loadWeather(ResultSet rs) throws RecordNotFoundException {
        try {
            if (!rs.next()) throw new RecordNotFoundException("Weather record not found");

            TempoLocalidadeRowDataGateway weather = new TempoLocalidadeRowDataGateway(
                rs.getInt("id_localidade"),
                rs.getTimestamp("data_registo"),
                rs.getString("condicao"),
                rs.getBigDecimal("temperatura")
            );

            weather.setId_condicao(rs.getInt("id_condicao"));
            weather.setUltima_atualizacao(rs.getTimestamp("ultima_atualizacao"));
            return weather;
        } catch (SQLException e) {
            throw new RecordNotFoundException("Weather record not found", e);
        }
    }

    public static List<TempoLocalidadeRowDataGateway> meteorologia_hoje_coords(
        BigDecimal latitude, BigDecimal longitude) throws PersistenceException {
    
    List<TempoLocalidadeRowDataGateway> lista = new ArrayList<>();

    try (PreparedStatement stmt = DataSource.INSTANCE.prepare(GET_TODAY_WEATHER_BY_COORDS)) {
        stmt.setBigDecimal(1, latitude);
        stmt.setBigDecimal(2, longitude);

        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                TempoLocalidadeRowDataGateway weather = new TempoLocalidadeRowDataGateway(
                    rs.getInt("id_localidade"),
                    rs.getTimestamp("data_registo"),
                    rs.getString("condicao"),
                    rs.getBigDecimal("temperatura")
                );
                weather.setId_condicao(rs.getInt("id_condicao"));
                weather.setUltima_atualizacao(rs.getTimestamp("ultima_atualizacao"));

                lista.add(weather);
            }
        }

    } catch (SQLException e) {
        throw new PersistenceException("Erro interno ao obter meteorologia do dia", e);
    }

    return lista;
}

}