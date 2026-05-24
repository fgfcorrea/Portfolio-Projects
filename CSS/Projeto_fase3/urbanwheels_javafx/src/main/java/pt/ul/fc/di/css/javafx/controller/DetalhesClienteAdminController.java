package pt.ul.fc.di.css.javafx.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.di.css.javafx.api.ApiUserController;
import pt.ul.fc.di.css.urbanwheels.dto.ViagemDTO;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.ClienteDetalhesDTO;
import pt.ul.fc.di.css.javafx.session.SessaoAdministrador;

import java.time.format.DateTimeFormatter;

public class DetalhesClienteAdminController {

    @FXML private VBox sidebar;
    @FXML private Label lblId;
    @FXML private Label lblNome;
    @FXML private Label lblEmail;
    @FXML private Label lblSubscricao;
    @FXML private Label lblViagens;
    @FXML private TableView<ViagemDTO> tabelaViagens;
    
    private Stage stage;
    private Long clienteId;
    private ClienteDetalhesDTO cliente;

    @FXML
    public void initialize() {
        configurarTabelaViagens();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
        carregarDadosDoCliente();
    }

    private void carregarDadosDoCliente() {
        try {
            this.cliente = ApiUserController.getDetalhesCliente(clienteId);
            atualizarInterface();
        } catch (Exception e) {
            System.err.println("Erro ao carregar dados do cliente: " + e.getMessage());
            mostrarErro("Erro ao carregar dados do cliente: " + e.getMessage());
        }
    }

    private void atualizarInterface() {
        if (cliente != null) {
            lblId.setText("#" + cliente.id());
            lblNome.setText(cliente.nome());
            lblEmail.setText(cliente.email());
            
            String sub = cliente.tipoSubscricao().toString();
            lblSubscricao.setText(sub);
            
            if ("PREMIUM".equalsIgnoreCase(sub)) {
                lblSubscricao.setStyle("-fx-background-color: #fff8e1; -fx-text-fill: #ffa000;");
            } else {
                lblSubscricao.setStyle("-fx-background-color: #e3f2fd; -fx-text-fill: #1976d2;");
            }

            int total = (cliente.historico() != null) ? cliente.historico().size() : 0;
            lblViagens.setText(String.valueOf(total));
            
            preencherTabelaViagens();
        }
    }

    private void configurarTabelaViagens() {
        tabelaViagens.getColumns().clear();

        Label placeholder = new Label("Nenhuma viagem registrada");
        placeholder.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
        tabelaViagens.setPlaceholder(placeholder);

        TableColumn<ViagemDTO, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleLongProperty(data.getValue().idViagem()).asObject()
        );
        
        TableColumn<ViagemDTO, String> colBike = new TableColumn<>("Bicicleta");
        colBike.setCellValueFactory(v -> new SimpleStringProperty("Bike #" + v.getValue().bicicletaId()));
        
        TableColumn<ViagemDTO, String> colOrigem = new TableColumn<>("Origem");
        colOrigem.setCellValueFactory(v -> new SimpleStringProperty("Est. " + v.getValue().estacaoOrigemId()));
        
        TableColumn<ViagemDTO, String> colDestino = new TableColumn<>("Destino");
        colDestino.setCellValueFactory(v -> {
            if (v.getValue().estacaoDestinoId() != null) {
                return new SimpleStringProperty("Est. " + v.getValue().estacaoDestinoId());
            }
            return new SimpleStringProperty("-");
        });
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM HH:mm");
        
        TableColumn<ViagemDTO, String> colInicio = new TableColumn<>("Início");
        colInicio.setCellValueFactory(v -> {
            if (v.getValue().dataInicio() == null) {
                return new SimpleStringProperty("Reserva");
            }
            return new SimpleStringProperty(v.getValue().dataInicio().format(formatter));
        });
        
        colInicio.setCellFactory(column -> new TableCell<ViagemDTO, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("badge-reserva");

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    if (item.equals("Reserva")) {
                        getStyleClass().add("badge-reserva");
                        setStyle("-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
        
        TableColumn<ViagemDTO, String> colFim = new TableColumn<>("Fim");
        colFim.setCellValueFactory(v -> {
            if (v.getValue().dataInicio() == null) {
                return new SimpleStringProperty("-");
            }
            if (v.getValue().dataFim() != null) {
                return new SimpleStringProperty(v.getValue().dataFim().format(formatter));
            }
            return new SimpleStringProperty("Em Curso");
        });

        colFim.setCellFactory(column -> new TableCell<ViagemDTO, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("badge-curso");

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    if (item.equals("Em Curso")) {
                        getStyleClass().add("badge-curso");
                        setStyle("-fx-text-fill: #d35400; -fx-font-weight: bold;");
                    } else {
                        setStyle("");
                    }
                }
            }
        });
        
        tabelaViagens.getColumns().addAll(colId, colBike, colOrigem, colDestino, colInicio, colFim);
    }

    private void preencherTabelaViagens() {
        ObservableList<ViagemDTO> viagens = FXCollections.observableArrayList();
        if (cliente.historico() != null) {
            viagens.addAll(cliente.historico());
        }
        tabelaViagens.setItems(viagens);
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
        }
    }

    @FXML
    private void voltarListaClientes() {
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
        }
    }

    @FXML
    private void onLogout() {
        SessaoAdministrador.getInstancia().encerrarSessao();
        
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

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}