package pt.ul.fc.di.css.javafx.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.di.css.javafx.api.ApiUserController;
import pt.ul.fc.di.css.javafx.session.SessaoCliente;

public class LoginController {

    @FXML private TextField txtEmail;
    @FXML private PasswordField txtPassword;
    @FXML private VBox errorAlert;
    @FXML private Label lblErrorMessage;
    @FXML private Label lblEmailError;
    @FXML private Label lblPasswordError;

    private Stage primaryStage;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    @FXML
    public void initialize() {
        // Limpar erros quando o usuário começar a digitar
        txtEmail.textProperty().addListener((obs, old, newVal) -> limparErro(lblEmailError));
        txtPassword.textProperty().addListener((obs, old, newVal) -> limparErro(lblPasswordError));
    }

    @FXML
    private void onLoginClick() {
        // Limpar todos os erros
        limparTodosErros();

        String email = txtEmail.getText().trim();
        String password = txtPassword.getText().trim();

        // Validação básica
        boolean hasError = false;

        if (email.isEmpty()) {
            mostrarErroCampo(lblEmailError, "O email não pode estar vazio.");
            hasError = true;
        }

        if (password.isEmpty()) {
            mostrarErroCampo(lblPasswordError, "A password não pode estar vazia.");
            hasError = true;
        }

        if (hasError) return;

        // Fazer login via API
        realizarLogin(email, password);
    }

    private void realizarLogin(String email, String password) {
        try {
            String response = ApiUserController.fazerLogin(email, password);
            
            // Parse da resposta
            JsonNode root = objectMapper.readTree(response);
            
            String tipo = root.path("tipo").asText();
            
            if ("cliente".equalsIgnoreCase(tipo)) {
                // Login de cliente bem-sucedido
                Long clienteId = root.path("id").asLong();
                String nome = root.path("nome").asText();
                String emailCliente = root.path("email").asText();
                
                // Criar objeto mínimo para a sessão
                var clienteLogado = new pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.GetClienteDTO(
                    clienteId, 
                    nome, 
                    emailCliente, 
                    null, // tipoSubscricao - será carregado na tela de detalhes
                    tipo,
                    0 // numeroViagens
                );
                
                // Iniciar sessão
                SessaoCliente.getInstancia().iniciarSessao(clienteLogado);
                
                // NOVO: Buscar previsão do tempo para o cliente
                buscarPrevisaoTempo(clienteId);
                
                // Navegar para detalhes do cliente
                navegarParaDetalhesCliente();
                
            } else if ("admin".equalsIgnoreCase(tipo)) {
                // Login de administrador bem-sucedido
                Long adminId = root.path("id").asLong();
                String nome = root.path("nome").asText();
                String emailAdmin = root.path("email").asText();
                
                // Criar objeto mínimo para a sessão
                var adminLogado = new pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.GetAdministradorDTO(
                    adminId, 
                    nome, 
                    emailAdmin,
                    tipo,
                    0 // numeroManutencoes
                );
                
                // Iniciar sessão
                pt.ul.fc.di.css.javafx.session.SessaoAdministrador.getInstancia().iniciarSessao(adminLogado);
                
                // Navegar para detalhes do administrador
                navegarParaDetalhesAdministrador();
                
            } else {
                mostrarErroGeral("Tipo de usuário desconhecido.");
            }
            
        } catch (Exception e) {
            tratarErroLogin(e);
        }
    }

    private void navegarParaDetalhesCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detalhes-cliente.fxml"));
            Parent root = loader.load();
            
            DetalhesClienteController controller = loader.getController();
            controller.setStage(primaryStage);
            
            Scene scene = new Scene(root, primaryStage.getWidth(), primaryStage.getHeight());
            primaryStage.setScene(scene);
            primaryStage.setTitle("UrbanWheels - Perfil do Cliente");
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErroGeral("Erro ao carregar tela de detalhes: " + e.getMessage());
        }
    }

    private void navegarParaDetalhesAdministrador() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detalhes-administrador.fxml"));
            Parent root = loader.load();
            
            DetalhesAdministradorController controller = loader.getController();
            controller.setStage(primaryStage);
            
            Scene scene = new Scene(root, primaryStage.getWidth(), primaryStage.getHeight());
            primaryStage.setScene(scene);
            primaryStage.setTitle("UrbanWheels - Painel Administrador");
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErroGeral("Erro ao carregar painel de administrador: " + e.getMessage());
        }
    }

    /**
     * Busca a previsão do tempo para o cliente logado
     * Usa coordenadas de Lisboa como padrão
     */
    private void buscarPrevisaoTempo(Long clienteId) {
        try {
            System.out.println("\n🌤️  BUSCANDO PREVISÃO DO TEMPO...");
            
            // Coordenadas de Lisboa (podem ser configuradas por cliente futuramente)
            java.math.BigDecimal latitude = new java.math.BigDecimal("38.7169");
            java.math.BigDecimal longitude = new java.math.BigDecimal("-9.1399");
            
            // Chamar API em thread separada para não bloquear a UI
            new Thread(() -> {
                try {
                    pt.ul.fc.di.css.javafx.api.ApiWeatherWise.obterPrevisaoTempo(
                        latitude, longitude, clienteId
                    );
                } catch (Exception e) {
                    System.err.println("Erro ao buscar previsão: " + e.getMessage());
                }
            }).start();
            
        } catch (Exception e) {
            System.err.println("Erro ao iniciar busca de previsão: " + e.getMessage());
        }
    }

    private void tratarErroLogin(Exception e) {
        String mensagem = e.getMessage();
        
        // Verificar se é erro 401 (credenciais inválidas)
        if (mensagem != null && mensagem.contains("401")) {
            mostrarErroGeral("Email ou password inválidos.");
        }
        // Verificar se é erro 400 (validação)
        else if (mensagem != null && mensagem.contains("400")) {
            try {
                // Tentar extrair erros de validação
                JsonNode root = objectMapper.readTree(mensagem);
                if (root.has("messages")) {
                    JsonNode messages = root.path("messages");
                    
                    if (messages.has("email")) {
                        mostrarErroCampo(lblEmailError, messages.path("email").asText());
                    }
                    if (messages.has("password")) {
                        mostrarErroCampo(lblPasswordError, messages.path("password").asText());
                    }
                } else {
                    mostrarErroGeral("Por favor, verifique os campos.");
                }
            } catch (Exception ex) {
                mostrarErroGeral("Erro de validação. Verifique os campos.");
            }
        } else {
            mostrarErroGeral("Erro ao fazer login: " + mensagem);
        }
    }

    @FXML
    private void onVoltarClick() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/init.fxml"));
            Parent root = loader.load();
            
            InitController initController = loader.getController();
            if (initController != null) {
                initController.setPrimaryStage(primaryStage);
            }
            
            Scene scene = new Scene(root, primaryStage.getWidth(), primaryStage.getHeight());
            primaryStage.setScene(scene);
            primaryStage.setTitle("UrbanWheels");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // === Métodos auxiliares ===

    private void limparTodosErros() {
        errorAlert.setVisible(false);
        errorAlert.setManaged(false);
        limparErro(lblEmailError);
        limparErro(lblPasswordError);
    }

    private void limparErro(Label label) {
        label.setVisible(false);
        label.setManaged(false);
        label.setText("");
    }

    private void mostrarErroCampo(Label label, String mensagem) {
        label.setText(mensagem);
        label.setVisible(true);
        label.setManaged(true);
    }

    private void mostrarErroGeral(String mensagem) {
        lblErrorMessage.setText(mensagem);
        errorAlert.setVisible(true);
        errorAlert.setManaged(true);
    }
}