package pt.ul.fc.di.css.javafx.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import pt.ul.fc.di.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.ClienteDetalhesDTO;

import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.HashMap;
import java.util.Map;

public class ApiUserController {
    
    private static final String API_URL = "http://localhost:8080/api/users";
    private static final RestTemplate restTemplate = new RestTemplate();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    static {
        objectMapper.findAndRegisterModules();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        objectMapper.configure(
            com.fasterxml.jackson.databind.DeserializationFeature.READ_ENUMS_USING_TO_STRING,
            false
        );
        objectMapper.configure(
            com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,
            false
        );
    }
    
    // =========================================
    // LOGIN
    // =========================================
    
    /**
     * Realiza login de um usuário (cliente ou admin)
     * @param email Email do usuário
     * @param password Password do usuário
     * @return JSON com dados do usuário logado
     * @throws Exception Se houver erro de autenticação ou validação
     */
    public static String fazerLogin(String email, String password) throws Exception {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // Criar objeto de login
            Map<String, String> loginData = new HashMap<>();
            loginData.put("email", email);
            loginData.put("password", password);
            
            HttpEntity<Map<String, String>> request = new HttpEntity<>(loginData, headers);
            
            // Fazer POST para /login
            String response = restTemplate.postForObject(
                API_URL + "/login", 
                request, 
                String.class
            );
            
            return response;
            
        } catch (HttpClientErrorException e) {
            throw processarErroLogin(e);
        } catch (Exception e) {
            throw new Exception("Erro de sistema: " + e.getMessage());
        }
    }
    
    private static Exception processarErroLogin(HttpClientErrorException e) {
        String responseBody = e.getResponseBodyAsString();
        int statusCode = e.getStatusCode().value();
        
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            
            // Erro 401 - Credenciais inválidas
            if (statusCode == HttpStatus.UNAUTHORIZED.value()) {
                String erro = root.path("erro").asText("Email ou password inválidos.");
                return new Exception(erro);
            }
            
            // Erro 400 - Validação
            if (statusCode == HttpStatus.BAD_REQUEST.value() && root.has("messages")) {
                JsonNode messagesNode = root.path("messages");
                Map<String, String> erros = new HashMap<>();
                
                messagesNode.fields().forEachRemaining(entry -> {
                    erros.put(entry.getKey(), entry.getValue().asText());
                });
                
                StringBuilder mensagem = new StringBuilder("Erros de validação:\n");
                erros.forEach((campo, erro) -> 
                    mensagem.append("- ").append(campo).append(": ").append(erro).append("\n")
                );
                
                return new ValidacaoException(mensagem.toString().trim(), erros);
            }
            
            // Outros erros
            if (root.has("erro")) {
                return new Exception(root.path("erro").asText());
            }
            if (root.has("message")) {
                return new Exception(root.path("message").asText());
            }
            
        } catch (JsonProcessingException jsonEx) {
            // Ignora erro de parse
        }
        
        return new Exception("Erro " + statusCode + ": " + e.getStatusText());
    }
    
    // =========================================
    // CRIAR CLIENTE
    // =========================================
    
    public static ClienteDTO.GetClienteDTO criarCliente(ClienteDTO.CriarClienteDTO dto) throws Exception {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<ClienteDTO.CriarClienteDTO> request = new HttpEntity<>(dto, headers);
            String response = restTemplate.postForObject(API_URL + "/addCliente", request, String.class);
            
            return objectMapper.readValue(response, new TypeReference<ClienteDTO.GetClienteDTO>() {});
        } catch (HttpClientErrorException e) {
            throw processarErroApi(e);
        } catch (Exception e) {
            throw new Exception("Erro de sistema: " + e.getMessage());
        }
    }
    
    private static Exception processarErroApi(HttpClientErrorException e) {
        String responseBody = e.getResponseBodyAsString();
        
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            int status = root.path("status").asInt();
            
            // Caso 1: Erro de validação (400) com múltiplos campos
            if (status == HttpStatus.BAD_REQUEST.value() && root.has("messages")) {
                JsonNode messagesNode = root.path("messages");
                Map<String, String> erros = new HashMap<>();
                
                messagesNode.fields().forEachRemaining(entry -> {
                    erros.put(entry.getKey(), entry.getValue().asText());
                });
                
                StringBuilder mensagem = new StringBuilder("Por favor corrija os seguintes erros:\n");
                erros.forEach((campo, erro) -> mensagem.append("- ").append(campo).append(": ").append(erro).append("\n"));
                
                return new ValidacaoException(mensagem.toString().trim(), erros);
            }
            
            // Caso 2: Conflito (409) - email já registado
            if (status == HttpStatus.CONFLICT.value() && root.has("message")) {
                return new Exception(root.path("message").asText());
            }
            
            // Caso 3: Outros erros
            if (root.has("message")) {
                return new Exception(root.path("message").asText());
            }
            
        } catch (JsonProcessingException jsonEx) {
            // Ignora
        }
        
        return new Exception("Erro " + e.getStatusCode().value() + ": " + e.getStatusText());
    }
    
    // =========================================
    // DETALHES DO CLIENTE
    // =========================================
    
    public static ClienteDetalhesDTO getDetalhesCliente(Long id) throws Exception {
        try {
            String response = restTemplate.getForObject(API_URL + "/detalhes/" + id, String.class);
            return objectMapper.readValue(response, ClienteDetalhesDTO.class);
        } catch (Exception e) {
            throw new Exception("Erro ao buscar detalhes do cliente: " + e.getMessage());
        }
    }
    
    // =========================================
    // DETALHES DO ADMINISTRADOR
    // =========================================
    
    /**
     * Buscar detalhes completos de um administrador
     * @param id ID do administrador
     * @return AdministradorDetalhesDTO com histórico de manutenções
     * @throws Exception Se houver erro
     */
    public static pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.AdministradorDetalhesDTO getDetalhesAdministrador(Long id) throws Exception {
        try {
            String response = restTemplate.getForObject(API_URL + "/detalhes/" + id, String.class);
            return objectMapper.readValue(response, 
                pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.AdministradorDetalhesDTO.class);
        } catch (Exception e) {
            throw new Exception("Erro ao buscar detalhes do administrador: " + e.getMessage());
        }
    }
    
    // =========================================
    // LISTAR ESTAÇÕES
    // =========================================
    
    public static EstacaoDto[] listarEstacoes() throws Exception {
        try {
            String response = restTemplate.getForObject("http://localhost:8080/api/estacoes", String.class);
            return objectMapper.readValue(response, EstacaoDto[].class);
        } catch (Exception e) {
            throw new Exception("Erro ao listar estações: " + e.getMessage());
        }
    }
    // =========================================
    // ESTACAO DETALHES
    // =========================================

    /**
     * Retorna os detalhes completos de uma estação, incluindo bicicletas.
     * @param idEstacao ID da estação
     * @return EstacaoDto completo com lista de bicicletas
     * @throws Exception Se houver erro
     */
    public static EstacaoDto getEstacaoDetalhes(Long idEstacao) throws Exception {
        try {
            String url = "http://localhost:8080/api/estacoes/" + idEstacao;
            String response = restTemplate.getForObject(url, String.class);
            return objectMapper.readValue(response, EstacaoDto.class);
        } catch (HttpClientErrorException e) {
            throw processarErroApi(e);
        } catch (Exception e) {
            throw new Exception("Erro ao buscar detalhes da estação: " + e.getMessage());
        }
    }
    
    // =========================================
    // LISTAR TODOS OS UTILIZADORES
    // =========================================
    
    /**
     * Listar todos os utilizadores (clientes e administradores)
     * @return TodosUtilizadoresDTO com listas de clientes e admins
     * @throws Exception Se houver erro
     */
    public static pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.TodosUtilizadoresDTO listarTodosUtilizadores() throws Exception {
        try {
            String response = restTemplate.getForObject(API_URL + "/todos", String.class);
            return objectMapper.readValue(response, 
                pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.TodosUtilizadoresDTO.class);
        } catch (Exception e) {
            throw new Exception("Erro ao listar utilizadores: " + e.getMessage());
        }
    }
    
    // =========================================
    // RESERVAS
    // =========================================


    // Reservar uma bicicleta (estado passa para RESERVADO)
    public static void reservarBike(Long clienteId, Long bicicletaId, Long estacaoOrigemId) throws Exception {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Long> body = new HashMap<>();
            body.put("clienteId", clienteId);
            body.put("bicicletaId", bicicletaId);
            body.put("estacaoOrigemId", estacaoOrigemId);

            HttpEntity<Map<String, Long>> request = new HttpEntity<>(body, headers);

            restTemplate.postForObject("http://localhost:8080/api/viagens/reservar", request, String.class);
        } catch (HttpClientErrorException e) {
            throw processarErroApi(e);
        } catch (Exception e) {
            throw new Exception("Erro ao reservar bicicleta: " + e.getMessage());
        }
    }

    // Levantar uma bicicleta (inicia viagem, estado passa para EM_USO)
    public static void levantarBike(Long clienteId, Long bicicletaId, Long estacaoOrigemId) throws Exception {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Long> body = new HashMap<>();
            body.put("clienteId", clienteId);
            body.put("bicicletaId", bicicletaId);
            body.put("estacaoOrigemId", estacaoOrigemId);

            HttpEntity<Map<String, Long>> request = new HttpEntity<>(body, headers);

            restTemplate.postForObject("http://localhost:8080/api/viagens/levantar", request, String.class);
        } catch (HttpClientErrorException e) {
            throw processarErroApi(e);
        } catch (Exception e) {
            throw new Exception("Erro ao levantar bicicleta: " + e.getMessage());
        }
    }

    
    /**
     * Levantar uma reserva (iniciar viagem)
     * @param idViagem ID da viagem reservada
     * @return Resposta da API
     * @throws Exception Se houver erro
     */
    public static String levantarReserva(Long idViagem) throws Exception {
        try {
            String url = "http://localhost:8080/api/viagens/LevantarReserva/" + idViagem;
            String response = restTemplate.getForObject(url, String.class);
            return response;
        } catch (HttpClientErrorException e) {
            throw processarErroApi(e);
        } catch (Exception e) {
            throw new Exception("Erro ao levantar reserva: " + e.getMessage());
        }
    }
    
    /**
     * Cancelar uma reserva
     * @param idViagem ID da viagem reservada
     * @throws Exception Se houver erro
     */
    public static void cancelarReserva(Long idViagem) throws Exception {
        try {
            String url = "http://localhost:8080/api/viagens/CancelarReserva/" + idViagem;
            restTemplate.delete(url);
        } catch (HttpClientErrorException e) {
            throw processarErroApi(e);
        } catch (Exception e) {
            throw new Exception("Erro ao cancelar reserva: " + e.getMessage());
        }
    }


public static void terminarViagem(Long viagemId, Long estacaoDestinoId) throws Exception {
    try {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Long> body = new HashMap<>();
        body.put("viagemId", viagemId);
        body.put("estacaoDestinoId", estacaoDestinoId);

        HttpEntity<Map<String, Long>> request = new HttpEntity<>(body, headers);

        // Correct URL
        restTemplate.exchange(
            "http://localhost:8080/api/viagens/entregar",
            org.springframework.http.HttpMethod.PUT,
            request,
            String.class
        );
    } catch (HttpClientErrorException e) {
        throw processarErroApi(e);
    } catch (Exception e) {
        throw new Exception("Erro ao terminar viagem: " + e.getMessage());
    }
}


    
    // =========================================
    // EXCEPTION CUSTOMIZADA
    // =========================================
    
    public static class ValidacaoException extends Exception {
        private final Map<String, String> errosPorCampo;
        
        public ValidacaoException(String message, Map<String, String> errosPorCampo) {
            super(message);
            this.errosPorCampo = errosPorCampo;
        }
        
        public Map<String, String> getErrosPorCampo() {
            return errosPorCampo;
        }
    }

        /**
     * Retorna os detalhes completos de uma estação, incluindo bicicletas.
     * @param idEstacao ID da estação
     * @return EstacaoDto completo com lista de bicicletas
     * @throws Exception Se houver erro
     */
    public static EstacaoDto getDetalhesEstacao(Long idEstacao) throws Exception {
        try {
            String response = restTemplate.getForObject(
                "http://localhost:8080/api/estacoes/" + idEstacao, 
                String.class
            );
            return objectMapper.readValue(response, EstacaoDto.class);
        } catch (Exception e) {
            throw new Exception("Erro ao buscar detalhes da estação: " + e.getMessage());
        }
    }
}