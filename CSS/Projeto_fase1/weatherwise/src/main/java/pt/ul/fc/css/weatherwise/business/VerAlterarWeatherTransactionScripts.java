package pt.ul.fc.css.weatherwise.business;

import java.math.BigDecimal;
import java.sql.Timestamp;

import pt.ul.fc.css.weatherwise.rdgw.TempoLocalidadeRowDataGateway;
import pt.ul.fc.css.weatherwise.rdgw.LocalidadeRowDataGateway;
import pt.ul.fc.css.weatherwise.dataaccess.exception.PersistenceException;
import pt.ul.fc.css.weatherwise.dto.TempoLocalidadeDTO;


public class VerAlterarWeatherTransactionScripts {

    // Check latest weather by location name
    public static void checkWeatherCondition(String localidadeNome, Timestamp date) {
        try {
            // Fetch weather: latest if date is null, specific date otherwise
            TempoLocalidadeRowDataGateway weather = TempoLocalidadeRowDataGateway.meteorologia_corrente(localidadeNome, date);

            String condition = weather.getCondicao();
            BigDecimal temperature = weather.getTemperatura();
            Timestamp timestamp = weather.getData_registo();

            System.out.println("Weather for location " + localidadeNome + (date != null ? " at " + date : "") + ":");
            System.out.println("Condition: " + condition);
            System.out.println("Temperature: " + temperature + "°C");
            System.out.println("Recorded at: " + timestamp);

            // Example alerts
            if ("Rain".equalsIgnoreCase(condition)) {
                System.out.println("Alert: It's raining at this location!");
            } else if (temperature != null && temperature.compareTo(BigDecimal.valueOf(30)) > 0) {
                System.out.println("Alert: High temperature detected!");
            }

        } catch (PersistenceException e) {
            System.err.println("Failed to retrieve weather data for " + localidadeNome + ": " + e.getMessage());
        }
    }

// Overload for convenience: check latest weather
public static void checkWeatherCondition(String localidadeNome) {
    checkWeatherCondition(localidadeNome, null);
}

    // Create a new weather record using location name
    public static void createWeatherCondition(String localidadeNome, String condition, BigDecimal temperature,Timestamp date) {
        try {
            // Look up the location ID
            LocalidadeRowDataGateway local = LocalidadeRowDataGateway.searchByLocalidade(localidadeNome);
            if (local == null) {
                System.out.println("⚠️ Localidade \"" + localidadeNome + "\" not found. Cannot create weather record.");
                return;
            }

            // Create new weather record
            TempoLocalidadeRowDataGateway newWeather = new TempoLocalidadeRowDataGateway(
                local.getIdLocalidade(),
                date,
                condition,
                temperature
            );

            // Insert into DB
            newWeather.insert();
            System.out.println("✅ New weather record created for location " + localidadeNome);

        } catch (PersistenceException e) {
            System.err.println("❌ Failed to create weather condition for " + localidadeNome + ": " + e.getMessage());
        }
    }

    // Update the latest weather record using location name
    public static void updateWeatherCondition(String localidadeNome, String newCondition, BigDecimal newTemperature, Timestamp date) {
        try {
            // Look up the location ID
            LocalidadeRowDataGateway local = LocalidadeRowDataGateway.searchByLocalidade(localidadeNome);
            if (local == null) {
                System.out.println("⚠️ Localidade \"" + localidadeNome + "\" not found. Cannot update weather record.");
                return;
            }

            // Fetch weather for the specific date if provided, otherwise latest
            TempoLocalidadeRowDataGateway weather = TempoLocalidadeRowDataGateway.meteorologia_corrente(localidadeNome, date);
            if (weather == null) {
                System.out.println("⚠️ No existing weather record found for " + localidadeNome + (date != null ? " at " + date : "") + ". Nothing to update.");
                return;
            }

            // Update fields (keep data_registo unchanged)
            weather.setCondicao(newCondition);
            weather.setTemperatura(newTemperature);
            weather.setUltima_atualizacao(new Timestamp(System.currentTimeMillis())); // update last modified time

            // Persist changes
            weather.update();
            System.out.println("✅ Weather record updated for location " + localidadeNome + (date != null ? " at " + date : ""));

        } catch (PersistenceException e) {
            System.err.println("❌ Failed to update weather condition for " + localidadeNome + ": " + e.getMessage());
        }
    }
    // === Automatic current timestamp ===
    public static void createWeatherCondition(String localidadeNome, String condition, BigDecimal temperature) {
        createWeatherCondition(localidadeNome, condition, temperature, new Timestamp(System.currentTimeMillis()));
    }

    public static void updateWeatherCondition(String localidadeNome, String newCondition, BigDecimal newTemperature) {
        updateWeatherCondition(localidadeNome, newCondition, newTemperature, null);
    }




   

}