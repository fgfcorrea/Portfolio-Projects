package pt.ul.fc.css.weatherwise.business;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.rdgw.LocalidadeRowDataGateway;

/**
 * Transaction scripts para estimativa de previsão futura.
 *
 * Estimação: moda das condições registadas nos últimos N dias para a localidade.
 */
public class EstimacaoTransactionScripts {

    /**
     * Estima a condição mais provável para a localidade usando os últimos 'dias' dias.
     *
     * @param localidadeNome nome da localidade (ex: "Faro")
     * @param dias número de dias históricos a considerar
     * @param idUser opcional: se não-null, adiciona uma auditoria com este utilizador
     * @param debug se true imprime informação adicional
     * @return condição estimada (ex: "Sol","Chuva") ou null se não houver dados
     * @throws PersistenceException em erros de acesso à BD
     */
    public static String estimarPrevisaoFutura(String localidadeNome, int dias, Integer idUser, boolean debug) 
            throws PersistenceException {
        if (dias <= 0) throw new IllegalArgumentException("dias must be > 0");
        
        DataSource.INSTANCE.connect();
        try {
            // Calcular timestamp limiar
            long millisBack = (long) dias * 24 * 60 * 60 * 1000;
            Timestamp threshold = new Timestamp(System.currentTimeMillis() - millisBack);

            String sql =
                "SELECT tl.condicao, COUNT(*) AS cnt " +
                "FROM Tempo_localidade tl " +
                "JOIN Localidade l ON tl.id_localidade = l.id_localidade " +
                "WHERE l.nome = ? AND tl.data_registo >= ? " +
                "GROUP BY tl.condicao " +
                "ORDER BY cnt DESC " +
                "LIMIT 1";

            try (PreparedStatement stmt = DataSource.INSTANCE.prepare(sql)) {
                stmt.setString(1, localidadeNome);
                stmt.setTimestamp(2, threshold);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        String condicao = rs.getString("condicao");
                        int cnt = rs.getInt("cnt");
                        if (debug) {
                            System.out.println("Estimativa para '" + localidadeNome + "' com base em " + dias + " dias:");
                            System.out.println("Condição estimada: " + condicao + " (ocorrências = " + cnt + ")");
                        }

                        // Registar auditoria opcionalmente
                        if (idUser != null) {
                            try {
                                LocalidadeRowDataGateway local = LocalidadeRowDataGateway.searchByLocalidade(localidadeNome);
                                if (local != null) {
                                    AuditoriaTransactionScripts.addauditoria(idUser, local.getIdLocalidade(), false);
                                    if (debug) System.out.println("Auditoria registada para userId=" + idUser);
                                } else if (debug) {
                                    System.out.println("Localidade não encontrada para registar auditoria.");
                                }
                            } catch (PersistenceException pe) {
                                if (debug) System.err.println("Falha ao registar auditoria: " + pe.getMessage());
                            }
                        }

                        return condicao;
                    } else {
                        if (debug) System.out.println("Sem dados históricos suficientes para '" + localidadeNome + "' nos últimos " + dias + " dias.");
                        return null;
                    }
                }
            } catch (SQLException e) {
                throw new PersistenceException("Erro ao estimar previsão: " + e.getMessage(), e);
            }
        } finally {
            //DataSource.INSTANCE.close();
        }
    }

    /**
     * Pequena CLI para testes rápidos:
     * java -cp /app/app.jar pt.ul.fc.css.weatherwise.business.EstimacaoTransactionScripts Lisboa 15 [userId]
     */
    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Uso: EstimacaoTransactionScripts <localidade> <dias> [idUser]");
            System.exit(1);
        }
        String local = args[0];
        int dias = Integer.parseInt(args[1]);
        Integer user = null;
        if (args.length >= 3) {
            user = Integer.valueOf(args[2]);
        }

        try {
            String estimativa = estimarPrevisaoFutura(local, dias, user, true);
            System.out.println("Resultado final: " + (estimativa != null ? estimativa : "Nenhuma estimativa (dados insuficientes)"));
        } catch (Exception e) {
            System.err.println("Erro ao estimar previsão: " + e.getMessage());
            e.printStackTrace();
            System.exit(2);
        }
    }
}