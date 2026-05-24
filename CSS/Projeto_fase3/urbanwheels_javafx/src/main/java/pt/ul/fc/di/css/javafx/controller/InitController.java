package pt.ul.fc.di.css.javafx.controller;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

public class InitController {
    
    @FXML
    private Button btnLogin;
    
    @FXML
    private Button btnRegister;
    
    private Stage primaryStage;
    
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }
    
    /**
     * Método auxiliar para obter o Stage atual
     * Se primaryStage não foi definido, tenta obter através de um botão
     */
    private Stage getStage() {
        if (primaryStage != null) {
            return primaryStage;
        }
        
        // Fallback: tenta obter o Stage através da Scene de um botão
        if (btnLogin != null && btnLogin.getScene() != null) {
            return (Stage) btnLogin.getScene().getWindow();
        }
        
        if (btnRegister != null && btnRegister.getScene() != null) {
            return (Stage) btnRegister.getScene().getWindow();
        }
        
        return null;
    }
    
    @FXML
    public void onLoginClick() {
        try {
            Stage stage = getStage();
            
            if (stage == null) {
                System.err.println("ERRO: Não foi possível obter o Stage!");
                return;
            }
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("Login - UrbanWheels");
            
            LoginController controller = loader.getController();
            if (controller != null) {
                controller.setPrimaryStage(stage);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    public void onRegisterClick() {
        try {
            Stage stage = getStage();
            
            if (stage == null) {
                System.err.println("ERRO: Não foi possível obter o Stage!");
                return;
            }
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/criarCliente.fxml"));
            Parent root = loader.load();
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("Criar Novo Cliente");
            
            CreateClientController controller = loader.getController();
            if (controller != null) {
                controller.setPrimaryStage(stage);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
