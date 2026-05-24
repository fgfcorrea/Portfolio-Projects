package pt.ul.fc.css.weatherwise;
import java.math.BigDecimal;
import java.sql.Timestamp;


import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import pt.ul.fc.css.weatherwise.dataaccess.DataSource;
import pt.ul.fc.css.weatherwise.dbutils.SetupDatabase;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.business.VerAlterarWeatherTransactionScripts;
import pt.ul.fc.css.weatherwise.business.AuditoriaTransactionScripts;
//novo
import pt.ul.fc.css.weatherwise.business.EstimacaoTransactionScripts;


@SpringBootApplication
public class SimpleClient {

    public static void main(String[] args) {
        SpringApplication.run(SimpleClient.class, args);
    }

    @Bean
    public CommandLineRunner demo() {
        return (args) -> {
            System.out.println("Iniciando aplicação...");

            //  Setup da base de dados
            try {
                System.out.println("A configurar a base de dados...");
                SetupDatabase.run("/schema-postgres.sql");
                SetupDatabase.run("/data.sql");
                System.out.println("Base de dados configurada com sucesso!");
            } catch (PersistenceException e) {
                System.err.println("Erro ao configurar a base de dados: " + e.getMessage());
                e.printStackTrace();
                return;
            }
            System.out.println("Aplicação pronta!");
            

            try {
                DataSource.INSTANCE.connect(); // <- this initializes the connection 
                System.out.println("Database connection established.");
            } catch (PersistenceException e) {
                System.err.println("Failed to connect to DB: " + e.getMessage());
                return;
            }

            String testLocationName = "Lisboa"; // Name of the location

            System.out.println("\nTestando o checkWeatherCondition para location " + testLocationName + "...");
            VerAlterarWeatherTransactionScripts.checkWeatherCondition(testLocationName);
            

            Timestamp specificDate1 = Timestamp.valueOf("2025-10-14 12:00:00");

            System.out.println("\nTestando o checkWeatherCondition para location " + testLocationName + " na data " + specificDate1 + "...");
            VerAlterarWeatherTransactionScripts.checkWeatherCondition(testLocationName, specificDate1);


            System.out.println("\nTestando criação de novo registro de clima...");
            BigDecimal newTemperature1 = new BigDecimal("26.5");
            String newCondition1 = "Sol";

            VerAlterarWeatherTransactionScripts.createWeatherCondition(testLocationName, newCondition1, newTemperature1);
            System.out.println("Novo registro de clima criado com sucesso.");

            VerAlterarWeatherTransactionScripts.checkWeatherCondition(testLocationName);

            Timestamp specificDate2 = Timestamp.valueOf("2023-04-17 09:30:00");
            BigDecimal newTemperature2 = new BigDecimal("9.5");
            String newCondition2 = "Trovoada";

            System.out.println("\nTestando criação de novo registro de clima para data específica...");


            VerAlterarWeatherTransactionScripts.createWeatherCondition(testLocationName, newCondition2, newTemperature2,specificDate2);
            System.out.println("Novo registro de clima criado com sucesso.");

            VerAlterarWeatherTransactionScripts.checkWeatherCondition(testLocationName, specificDate2);

            System.out.println("\nTestando atualização de registro de clima existente...");
            BigDecimal updatedTemperature = new BigDecimal("28.0");
            String updatedCondition = "Nublado";

            VerAlterarWeatherTransactionScripts.updateWeatherCondition(testLocationName, updatedCondition, updatedTemperature);
            System.out.println("Registro de clima atualizado com sucesso.");
            
            VerAlterarWeatherTransactionScripts.checkWeatherCondition(testLocationName);

            System.out.println("\nTestando atualização de registro de clima existente com data específica...");

            VerAlterarWeatherTransactionScripts.updateWeatherCondition(testLocationName, updatedCondition, updatedTemperature,specificDate2);
            System.out.println("Registro de clima atualizado com sucesso.");

            
            VerAlterarWeatherTransactionScripts.checkWeatherCondition(testLocationName, specificDate2);

            // Lista de consultas
            AuditoriaTransactionScripts.showAuditHistory();
            
            
            AuditoriaTransactionScripts.showConsultaCountByLocalidade("Lisboa");

            AuditoriaTransactionScripts.addauditoria(1,1, true);

             AuditoriaTransactionScripts.showConsultaCountByLocalidadeUser("Coimbra");
             AuditoriaTransactionScripts.showConsultaCountByLocalidadeUser("Braga");
             AuditoriaTransactionScripts.showConsultaCountByLocalidadeUser("Faro");

             // ADICIONE ESTAS LINHAS AQUI - TESTE DO CASO DE USO D
             System.out.println("\n========================================");
             System.out.println("TESTE CASO DE USO D: Estimação Previsão Futura");
             System.out.println("========================================");
             
             try {
                 System.out.println("\n1. Estimando previsão para Faro (últimos 15 dias):");
                 String estimativa1 = EstimacaoTransactionScripts.estimarPrevisaoFutura("Faro", 15, 1, true);
                 System.out.println(">>> Resultado final: " + (estimativa1 != null ? estimativa1 : "Sem dados suficientes"));
                 
                 System.out.println("\n2. Estimando previsão para Lisboa (últimos 30 dias):");
                 String estimativa2 = EstimacaoTransactionScripts.estimarPrevisaoFutura("Lisboa", 30, 2, true);
                 System.out.println(">>> Resultado final: " + (estimativa2 != null ? estimativa2 : "Sem dados suficientes"));
                 
                 System.out.println("\n3. Estimando previsão para Porto (últimos 7 dias):");
                 String estimativa3 = EstimacaoTransactionScripts.estimarPrevisaoFutura("Porto", 7, 2, true);
                 System.out.println(">>> Resultado final: " + (estimativa3 != null ? estimativa3 : "Sem dados suficientes"));
                 
             } catch (Exception e) {
                 System.err.println("Erro ao testar estimação: " + e.getMessage());
                 e.printStackTrace();
             }
             
             System.out.println("\n========================================");
             AuditoriaTransactionScripts.showAuditHistory();
            
    

        };
    }
}