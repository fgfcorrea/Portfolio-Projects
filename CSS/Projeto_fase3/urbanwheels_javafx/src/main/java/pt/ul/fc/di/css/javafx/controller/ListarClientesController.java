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
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.GetClienteDTO;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.TodosUtilizadoresDTO;

public class ListarClientesController {

    @FXML private TableView<GetClienteDTO> tabelaClientes;
    
    private Stage stage;
    private TodosUtilizadoresDTO todosUtilizadores;

    @FXML
    public void initialize() {
        try {
            configurarTabelaClientes();
            carregarClientes();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar clientes: " + e.getMessage());
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void carregarClientes() {
        try {
            // Buscar todos os utilizadores
            todosUtilizadores = ApiUserController.listarTodosUtilizadores();
            
            // Preencher tabela apenas com clientes
            ObservableList<GetClienteDTO> clientes = 
                FXCollections.observableArrayList(todosUtilizadores.clientes());
            tabelaClientes.setItems(clientes);
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar lista de clientes.");
        }
    }

    private void configurarTabelaClientes() {
        tabelaClientes.getColumns().clear();

        // Placeholder
        Label placeholder = new Label("Nenhum cliente encontrado");
        placeholder.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
        tabelaClientes.setPlaceholder(placeholder);

        // Coluna ID
        TableColumn<GetClienteDTO, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleLongProperty(data.getValue().id()).asObject()
        );
        
        // Coluna Nome
        TableColumn<GetClienteDTO, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().nome()));
        
        // Coluna Email
        TableColumn<GetClienteDTO, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(v -> new SimpleStringProperty(v.getValue().email()));
        
        // Coluna Subscrição
        TableColumn<GetClienteDTO, String> colSubscricao = new TableColumn<>("Subscrição");
        colSubscricao.setCellValueFactory(v -> 
            new SimpleStringProperty(v.getValue().tipoSubscricao().toString())
        );
        
        // Coluna Viagens
        TableColumn<GetClienteDTO, Integer> colViagens = new TableColumn<>("Viagens");
        colViagens.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleIntegerProperty(data.getValue().numeroViagens()).asObject()
        );
        
        // Coluna Ações (Botão Detalhes)
        TableColumn<GetClienteDTO, Void> colAcoes = new TableColumn<>("Ações");
        colAcoes.setCellFactory(param -> new TableCell<>() {
            private final Button btnDetalhes = new Button("Detalhes");

            {
                btnDetalhes.getStyleClass().add("btn-detalhes");
                btnDetalhes.setOnAction(event -> {
                    GetClienteDTO cliente = getTableView().getItems().get(getIndex());
                    verDetalhesCliente(cliente.id());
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
        
        tabelaClientes.getColumns().addAll(colId, colNome, colEmail, colSubscricao, colViagens, colAcoes);
    }

    private void verDetalhesCliente(Long clienteId) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/detalhes-cliente-admin.fxml"));
            Parent root = loader.load();
            
            DetalhesClienteAdminController controller = loader.getController();
            controller.setStage(stage);
            controller.setClienteId(clienteId);
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("UrbanWheels - Detalhes do Cliente");
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao abrir detalhes do cliente: " + e.getMessage());
        }
    }

    @FXML
    private void irParaAdministradores() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/listar-administradores.fxml"));
            Parent root = loader.load();
            
            ListarAdministradoresController controller = loader.getController();
            controller.setStage(stage);
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("UrbanWheels - Lista de Administradores");
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao abrir lista de administradores: " + e.getMessage());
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

    private void mostrarInfo(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informação");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}