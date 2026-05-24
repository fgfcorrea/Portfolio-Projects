package pt.ul.fc.css.weatherwise.business;

import java.util.ArrayList;
import java.util.List;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.rdgw.Auditoria_ConsultaRowDataGateway;
import pt.ul.fc.css.weatherwise.rdgw.LocalidadeRowDataGateway;

/**
 * Classe de scripts de transação responsável pela lógica de negócio
 * relacionada às auditorias de consultas meteorológicas.
 *
 * <p>Esta classe atua como camada de orquestração entre os Row Data Gateways
 * {@link Auditoria_ConsultaRowDataGateway} e {@link LocalidadeRowDataGateway},
 * permitindo executar operações como:
 * <ul>
 *     <li>Visualizar o histórico completo de auditorias;</li>
 *     <li>Contar o número de consultas por localidade;</li>
 *     <li>Registar novas auditorias de consultas;</li>
 *     <li>Identificar o utilizador que mais consultou uma localidade.</li>
 * </ul>
 *
 * <p>Os métodos desta classe seguem o padrão <b>Transaction Script</b>,
 * encapsulando regras de negócio e interações entre diferentes objetos de acesso a dados.
 */
public class AuditoriaTransactionScripts {

    /**
     * Obtém o histórico completo de auditorias e imprime os resultados formatados
     * no terminal (modo de debug ativado por padrão).
     *
     * @return lista contendo todas as auditorias registadas no sistema.
     */
    public static List<Auditoria_ConsultaRowDataGateway> showAuditHistory() {
        return showAuditHistory(true); // Chama a versão com parâmetro
    }

    /**
     * Obtém o histórico completo de auditorias, com opção de visualização detalhada.
     *
     * @param debug se {@code true}, imprime os resultados formatados no terminal;
     *              se {@code false}, apenas devolve a lista.
     * @return lista contendo todas as auditorias registadas no sistema.
     */
    public static List<Auditoria_ConsultaRowDataGateway> showAuditHistory(boolean debug) {
        try {
            List<Auditoria_ConsultaRowDataGateway> auditorias =
                Auditoria_ConsultaRowDataGateway.getAll_auditoria();

            if (debug) {
                if (auditorias.isEmpty()) {
                    System.out.println("Não existem consultas registadas no sistema.");
                    return auditorias;
                }

                // Cabeçalho
                System.out.println("Histórico de Consultas Realizadas:");
                System.out.println("───────────────────────────────────────────────");
                System.out.printf("%-5s | %-20s | %-15s | %s%n",
                                  "ID", "Utilizador", "Localidade", "Data/Hora");
                System.out.println("───────────────────────────────────────────────");

                // Conteúdo
                for (Auditoria_ConsultaRowDataGateway a : auditorias) {
                    System.out.printf("%-5d | %-20s | %-15s | %s%n",
                        a.get_idAuditoria(),
                        a.getNomeUtilizador(),
                        a.getNomeLocalidade(),
                        a.get_dataHora()
                    );
                }

                System.out.println("───────────────────────────────────────────────");
                System.out.println("Total de consultas: " + auditorias.size());
            }

            return auditorias;

        } catch (PersistenceException e) {
            System.err.println("Erro ao obter histórico de auditorias: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Mostra quantas vezes uma determinada localidade foi consultada.
     *
     * @param localidade nome da localidade a pesquisar.
     * @return número total de consultas realizadas para essa localidade,
     *         ou {@code 0} se não existirem registos.
     */
    public static int showConsultaCountByLocalidade(String localidade) {
        try {
            LocalidadeRowDataGateway localidadeob = getbylocal(localidade);
            if (localidadeob != null) {
                int total = Auditoria_ConsultaRowDataGateway.countConsultasByLocalidade(localidadeob.getIdLocalidade());
                System.out.println(localidadeob.getNome() + " foi consultada " + total + " vezes.");
                return total;
            } else {
                System.out.println("Localidade " + localidade + " inexistente.");
            }
        } catch (PersistenceException e) {
            System.err.println("Erro ao obter contagem de consultas: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Regista uma nova auditoria de consulta (modo silencioso por padrão).
     *
     * @param id_utilizador ID do utilizador que efetuou a consulta.
     * @param id_localidade ID da localidade consultada.
     * @return objeto {@link Auditoria_ConsultaRowDataGateway} criado,
     *         ou {@code null} se ocorrer erro.
     * @throws PersistenceException se ocorrer erro de acesso à base de dados.
     */
    public static Auditoria_ConsultaRowDataGateway addauditoria(int id_utilizador, int id_localidade) 
            throws PersistenceException {
        return addauditoria(id_utilizador, id_localidade, false);
    }

    /**
     * Regista uma nova auditoria de consulta, com opção de imprimir o histórico atualizado.
     *
     * @param id_utilizador ID do utilizador que efetuou a consulta.
     * @param id_localidade ID da localidade consultada.
     * @param debug se {@code true}, imprime o histórico após a inserção.
     * @return objeto {@link Auditoria_ConsultaRowDataGateway} criado,
     *         ou {@code null} se a localidade não existir ou ocorrer erro.
     * @throws PersistenceException se ocorrer erro de acesso à base de dados.
     */
    public static Auditoria_ConsultaRowDataGateway addauditoria(int id_utilizador, int id_localidade, boolean debug)
            throws PersistenceException {
        try {
            if (getbyid(id_localidade) != null) {
                Auditoria_ConsultaRowDataGateway audi = new Auditoria_ConsultaRowDataGateway(id_utilizador, id_localidade);
                audi.insert();
                if (debug) {
                    System.out.println("Tabela de auditoria atualizada:");
                    showAuditHistory();
                }
                return audi;
            } else {
                System.out.println("ID: " + id_localidade + " de localidade inexistente.");
            }
        } catch (PersistenceException e) {
            System.err.println("Erro ao inserir uma auditoria: " + e.getMessage());
        }
        return null;
    }

    /**
     * Obtém uma localidade a partir do seu nome.
     *
     * @param local nome da localidade.
     * @return objeto {@link LocalidadeRowDataGateway} correspondente,
     *         ou {@code null} se não existir.
     * @throws PersistenceException se ocorrer erro ao aceder à base de dados.
     */
    public static LocalidadeRowDataGateway getbylocal(String local) throws PersistenceException {
        LocalidadeRowDataGateway localidade = LocalidadeRowDataGateway.searchByLocalidade(local);
        return localidade != null ? localidade : null;
    }

    /**
     * Obtém uma localidade a partir do seu ID.
     *
     * @param id identificador único da localidade.
     * @return objeto {@link LocalidadeRowDataGateway} correspondente,
     *         ou {@code null} se não existir.
     * @throws PersistenceException se ocorrer erro ao aceder à base de dados.
     */
    public static LocalidadeRowDataGateway getbyid(int id) throws PersistenceException {
        LocalidadeRowDataGateway localidade = LocalidadeRowDataGateway.searchByid(id);
        return localidade != null ? localidade : null;
    }

    /**
     * Mostra o utilizador que mais consultou uma determinada localidade.
     *
     * @param localidade nome da localidade.
     * @return ID do utilizador com mais consultas,
     *         ou {@code 0} se a localidade não existir ou não tiver registos.
     */
    public static int showConsultaCountByLocalidadeUser(String localidade) {
        try {
            LocalidadeRowDataGateway localidadeob = getbylocal(localidade);
            if (localidadeob != null) {
                int user = Auditoria_ConsultaRowDataGateway.getUserByLocalidadeUser(localidadeob.getIdLocalidade());
                System.out.println("O utilizador que mais pesquisou a cidade " + localidade + " foi o utilizador: " + user);
                return user;
            } else {
                System.out.println("Localidade " + localidade + " inexistente.");
            }
        } catch (PersistenceException e) {
            System.err.println("Erro ao obter utilizador com mais consultas: " + e.getMessage());
        }
        return 0;
    }
}
