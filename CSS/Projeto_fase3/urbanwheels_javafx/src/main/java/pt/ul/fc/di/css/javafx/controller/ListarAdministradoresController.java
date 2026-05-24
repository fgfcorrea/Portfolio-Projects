package pt.ul.fc.di.css.javafx.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import pt.ul.fc.di.css.javafx.api.ApiUserController;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.GetAdministradorDTO;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.TodosUtilizadoresDTO;

public class ListarAdministradoresController {

    @FXML private TableView<GetAdministradorDTO> tabelaAdministradores;
    
    private Stage stage;
    private TodosUtilizadoresDTO todosUtilizadores;

    @FXML
    public void initialize() {
        try {
            configurarTabelaAdministradores();
            carregarAdministradores();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar administradores: " + e.getMessage());
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void carregarAdministradores() {
        try {
            // Buscar todos os utilizadores
            todosUtilizadores = ApiUserController.listarTodosUtilizadores();
            
            // Preencher tabela apenas com administradores
            ObservableList<GetAdministradorDTO> administradores = 
                FXCollections.observableArrayList(todosUtilizadores.administradores());
            tabelaAdministradores.setItems(administradores);
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar lista de administradores.");
        }
    }

    private void configurarTabelaAdministradores() {
        tabelaAdministradores.getColumns().clear();

        // Placeholder
        Label placeholder = new Label("Nenhum administrador encontrado");
        placeholder.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
        tabelaAdministradores.setPlaceholder(placeholder);

        // Coluna ID
        TableColumn<GetAdministradorDTO, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleLongProperty(data.getValue().id()).asObject()
        );
        
        // Coluna Nome
        TableColumn<GetAdministradorDTO, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().nome()));
        
        // Coluna Email
        TableColumn<GetAdministradorDTO, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().email()));
        
        // Coluna Manutenções
        TableColumn<GetAdministradorDTO, Integer> colManutencoes = new TableColumn<>("Manutenções");
        colManutencoes.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleIntegerProperty(data.getValue().numeroManutencoes()).asObject()
        );
        
        // Coluna Ações (Botão Detalhes)
        TableColumn<GetAdministradorDTO, Void> colAcoes = new TableColumn<>("Ações");
        colAcoes.setCellFactory(param -> new TableCell<>() {
            private final Button btnDetalhes = new Button("Detalhes");

            {
                btnDetalhes.getStyleClass().add("btn-detalhes");
                btnDetalhes.setOnAction(event -> {
                    GetAdministradorDTO admin = getTableView().getItems().get(getIndex());
                    verDetalhesAdministrador(admin.id());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btnDetalhes);
                }
            }
        });
        
        tabelaAdministradores.getColumns().addAll(colId, colNome, colEmail, colManutencoes, colAcoes);
    }

    private void verDetalhesAdministrador(Long adminId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detalhes-administrador-view.fxml"));
            Parent root = loader.load();
            
            DetalhesAdministradorViewController controller = loader.getController();
            controller.setStage(stage);
            controller.setAdministradorId(adminId);
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("UrbanWheels - Detalhes do Administrador");
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao abrir detalhes do administrador: " + e.getMessage());
        }
    }

    @FXML
    private void irParaClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/listar-clientes.fxml"));
            Parent root = loader.load();
            
            ListarClientesController controller = loader.getController();
            controller.setStage(stage);
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("UrbanWheels - Lista de Clientes");
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao abrir lista de clientes: " + e.getMessage());
        }
    }

    @FXML
    private void voltarAoPainel() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detalhes-administrador.fxml"));
            Parent root = loader.load();
            
            DetalhesAdministradorController controller = loader.getController();
            controller.setStage(stage);
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("UrbanWheels - Painel Administrador");
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao voltar ao painel: " + e.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}