package pt.ul.fc.di.css.javafx.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import pt.ul.fc.di.css.urbanwheels.dto.TempoLocalidadeDTO;
import org.springframework.web.client.RestTemplate;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.List;
import java.util.Properties;


public class ApiWeatherWise {
    
    private static final RestTemplate restTemplate = new RestTemplate();
    private static final ObjectMapper objectMapper = new ObjectMapper();
   
   private static final String weatherApiUrl = "http://localhost:8081"; // URL base da API WeatherWise
    
    static {
        objectMapper.findAndRegisterModules();
    }
    
   
    
    /**
     * Busca informações meteorológicas para uma localização específica
     * Tenta diferentes URLs em caso de falha
     * 
     * @param latitude Latitude da localização
     * @param longitude Longitude da localização
     * @param clienteId ID do cliente logado
     * @return Lista de TempoLocalidadeDTO com previsões do dia
     */
    public static List<TempoLocalidadeDTO> obterPrevisaoTempo(
            BigDecimal latitude,
            BigDecimal longitude,
            Long clienteId) {
        
        try {
            String url = String.format("%s/api/weath/today/%s/%s/%d",
                weatherApiUrl,
                latitude.toPlainString(),
                longitude.toPlainString(),
                clienteId);
            
            System.out.println("Tentando conectar: " + url);
            
            String response = restTemplate.getForObject(url, String.class);
            
            List<TempoLocalidadeDTO> previsoes = objectMapper.readValue(
                response, 
                new TypeReference<List<TempoLocalidadeDTO>>() {}
            );
            
            System.out.println("✓ Conexão bem-sucedida! Previsões recebidas: " + previsoes.size());
            imprimirPrevisoes(previsoes);
            
            return previsoes;
            
        } catch (Exception e) {
            System.err.println("✗ Falha ao conectar com " + weatherApiUrl + ": " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Imprime as previsões no console de forma formatada
     */
    private static void imprimirPrevisoes(List<TempoLocalidadeDTO> previsoes) {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║           PREVISÃO DO TEMPO - HOJE                  ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        
        for (TempoLocalidadeDTO previsao : previsoes) {
            System.out.printf("║ 🌡️  Temperatura: %.1f°C                              ║%n", 
                previsao.temperature());
            System.out.printf("║ ☁️  Condição: %-38s ║%n", 
                previsao.condition());
            System.out.printf("║ 🕐 Horário: %-40s ║%n", 
                previsao.timestamp());
            System.out.println("╠══════════════════════════════════════════════════════╣");
        }
        
        System.out.println("╚══════════════════════════════════════════════════════╝\n");
    }
    
    /**
     * Método para testar a conexão com a API
     * Útil para debug
     */
    public static boolean testarConexao() {
        try {
            // Coordenadas de Lisboa como teste
            BigDecimal lat = new BigDecimal("38.7169");
            BigDecimal lon = new BigDecimal("-9.1399");
            Long clienteId = 1L;
            
            List<TempoLocalidadeDTO> resultado = obterPrevisaoTempo(lat, lon, clienteId);
            return resultado != null && !resultado.isEmpty();
            
        } catch (Exception e) {
            System.err.println("Erro ao testar conexão: " + e.getMessage());
            return false;
        }
    }
}