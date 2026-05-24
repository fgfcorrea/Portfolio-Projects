package pt.ul.fc.di.css.javafx.controller;

import java.util.Map;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.di.css.javafx.api.ApiUserController;
import pt.ul.fc.di.css.javafx.session.SessaoCliente;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.*;
import pt.ul.fc.di.css.urbanwheels.entities.TipoSubscricao;

public class CreateClientController {
    @FXML
    private TextField nomeField;
    
    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField passwordField2;
    
    @FXML
        private ComboBox<TipoSubscricao> tipoSubscricaoCombo; 
    
    @FXML
    private Label errorMessage;
    
    private Stage stage;
    
    public void initialize() {
        tipoSubscricaoCombo.getItems().addAll(TipoSubscricao.values());
        tipoSubscricaoCombo.setValue(TipoSubscricao.OCASIONAL); // valor padrão
    }
    
    public void setPrimaryStage(Stage stage) {
    this.stage = stage;
}
    
    @FXML
   private void onCreateClient() {
        String nome = nomeField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        
        TipoSubscricao tipoSubscricao = tipoSubscricaoCombo.getValue(); 
        
        if (nome.isEmpty() || email.isEmpty() || password.isEmpty() || tipoSubscricao == null) {
            errorMessage.setText("Por favor, preencha todos os campos.");
            errorMessage.setVisible(true);
            return;
        }
        if (!passwordField.getText().equals(passwordField2.getText())) {
            passwordField2.getStyleClass().add("input-error");
            errorMessage.setText("As passwords não coincidem");
            errorMessage.setVisible(true);
            return;
        }
        
        try {
            ClienteDTO.CriarClienteDTO dto = new ClienteDTO.CriarClienteDTO(
                nome, email, password, tipoSubscricao  
            );
            
            ClienteDTO.GetClienteDTO novoCliente = ApiUserController.criarCliente(dto);
             SessaoCliente.getInstancia().iniciarSessao(novoCliente);
            System.out.println("Cliente criado com sucesso: " + novoCliente.nome());
             FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detalhes-cliente.fxml"));
        Parent root = loader.load();
        
        DetalhesClienteController controller = loader.getController();
        controller.setStage(stage);
        
        Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
        stage.setScene(scene);
        stage.setTitle("Perfil de " + novoCliente.nome());
            
        } catch (ApiUserController.ValidacaoException e) {

        // Tratar erros de validação específicos por campo
        Map<String, String> erros = e.getErrosPorCampo();
        
        if (erros.containsKey("nome")) {
            nomeField.getStyleClass().add("input-error");
        }
        if (erros.containsKey("email")) {
            emailField.getStyleClass().add("input-error");
        }
        if (erros.containsKey("password")) {
            passwordField.getStyleClass().add("input-error");
        }
        
        errorMessage.setText(e.getMessage());
        errorMessage.setVisible(true);
        
    } catch (Exception e) {
        errorMessage.setText(e.getMessage());
        errorMessage.setVisible(true);
    }
}
    
   @FXML
private void onBack() {
     try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/init.fxml"));
            Parent root = loader.load();
            
            InitController initController = loader.getController();
            if (initController != null) {
                initController.setPrimaryStage(stage);
            }
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("UrbanWheels");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
}
}