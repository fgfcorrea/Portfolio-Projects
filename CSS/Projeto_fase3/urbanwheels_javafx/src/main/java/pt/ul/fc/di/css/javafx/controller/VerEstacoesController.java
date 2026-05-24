package pt.ul.fc.di.css.javafx.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import pt.ul.fc.di.css.javafx.api.ApiUserController;
import pt.ul.fc.di.css.urbanwheels.dto.BicicletasDto;
import pt.ul.fc.di.css.urbanwheels.dto.EstacaoDto;

public class VerEstacoesController {

    @FXML private TableView<EstacaoDto> tabelaEstacoes;
    @FXML private StackPane modalDetalhes;
    @FXML private Label lblModalTitulo;
    @FXML private Label lblDetalhesId;
    @FXML private Label lblDetalhesNome;
    @FXML private Label lblDetalhesLatitude;
    @FXML private Label lblDetalhesLongitude;
    @FXML private Label lblDetalhesCapacidade;
    @FXML private Label lblDetalhesBicicletas;
    @FXML private TableView<BicicletasDto> tabelaBicicletasEstacao;
    
    private Stage stage;
    private EstacaoDto[] estacoes;
    private EstacaoDto estacaoSelecionada;

    @FXML
    public void initialize() {
        try {
            configurarTabelaEstacoes();
            configurarTabelaBicicletas();
            
            if (modalDetalhes != null) {
                modalDetalhes.setVisible(false);
                modalDetalhes.setManaged(false);
            }
            
            carregarEstacoes();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao inicializar: " + e.getMessage());
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void carregarEstacoes() {
        try {
            estacoes = ApiUserController.listarEstacoes();
            
            ObservableList<EstacaoDto> lista = FXCollections.observableArrayList(estacoes);
            tabelaEstacoes.setItems(lista);
            
        } catch (Exception e) {
            mostrarErro("Erro ao carregar estações: " + e.getMessage());
        }
    }

    private void configurarTabelaEstacoes() {
        tabelaEstacoes.getColumns().clear();

        Label placeholder = new Label("Nenhuma estação registada");
        placeholder.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
        tabelaEstacoes.setPlaceholder(placeholder);

        // Coluna ID
        TableColumn<EstacaoDto, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> 
            new SimpleStringProperty("#" + data.getValue().idEstacao())
        );
        colId.setPrefWidth(80);
        
        // Coluna Nome
        TableColumn<EstacaoDto, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().nome())
        );
        colNome.setPrefWidth(200);
        
        // Coluna Localização
        TableColumn<EstacaoDto, String> colLocalizacao = new TableColumn<>("Localização");
        colLocalizacao.setCellValueFactory(data -> 
            new SimpleStringProperty(
                String.format("%.6f, %.6f", 
                    data.getValue().latitude(), 
                    data.getValue().longitude())
            )
        );
        colLocalizacao.setPrefWidth(180);
        
        // Coluna Capacidade
        TableColumn<EstacaoDto, String> colCapacidade = new TableColumn<>("Capacidade");
        colCapacidade.setCellValueFactory(data -> 
            new SimpleStringProperty(String.valueOf(data.getValue().maxDocas()))
        );
        colCapacidade.setPrefWidth(100);
        
        // Coluna Bicicletas Disponíveis
        TableColumn<EstacaoDto, String> colBicicletas = new TableColumn<>("Bicicletas");
        colBicicletas.setCellValueFactory(data -> {
            int total = data.getValue().bicicletas() != null ? data.getValue().bicicletas().size() : 0;
            return new SimpleStringProperty(String.format("%d/%d", total, data.getValue().maxDocas()));
        });
        colBicicletas.setPrefWidth(100);
        
        // Coluna Ações
        TableColumn<EstacaoDto, Void> colAcoes = new TableColumn<>("Ações");
        colAcoes.setCellFactory(param -> new TableCell<>() {
            private final Button btnDetalhes = new Button("Ver Detalhes");
            
            {
                btnDetalhes.setStyle(
                    "-fx-background-color: #3498db; " +
                    "-fx-text-fill: white; " +
                    "-fx-cursor: hand; " +
                    "-fx-padding: 5 15; " +
                    "-fx-background-radius: 5;"
                );
                
                btnDetalhes.setOnAction(event -> {
                    EstacaoDto estacao = getTableView().getItems().get(getIndex());
                    abrirDetalhesEstacao(estacao);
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
        colAcoes.setPrefWidth(120);
        
        tabelaEstacoes.getColumns().addAll(colId, colNome, colLocalizacao, colCapacidade, colBicicletas, colAcoes);
    }

    private void configurarTabelaBicicletas() {
        tabelaBicicletasEstacao.getColumns().clear();

        Label placeholder = new Label("Nenhuma bicicleta nesta estação");
        placeholder.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 12px;");
        tabelaBicicletasEstacao.setPlaceholder(placeholder);

        // Coluna ID
        TableColumn<BicicletasDto, String> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> 
            new SimpleStringProperty("#" + data.getValue().id())
        );
        
        // Coluna Modelo
        TableColumn<BicicletasDto, String> colModelo = new TableColumn<>("Modelo");
        colModelo.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().modelo())
        );
        
        // Coluna Estado
        TableColumn<BicicletasDto, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().estadoBicicleta())
        );
        
        colEstado.setCellFactory(column -> new TableCell<BicicletasDto, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "DISPONIVEL" -> setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        case "EM_USO" -> setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                        case "EM_MANUTENCAO" -> setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        case "RESERVADA" -> setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });
        
        tabelaBicicletasEstacao.getColumns().addAll(colId, colModelo, colEstado);
    }

    private void abrirDetalhesEstacao(EstacaoDto estacao) {
        try {
            // Buscar detalhes completos da estação (com bicicletas)
            EstacaoDto detalhes = ApiUserController.getDetalhesEstacao(estacao.idEstacao());
            this.estacaoSelecionada = detalhes;
            
            lblModalTitulo.setText("📍 " + detalhes.nome());
            lblDetalhesId.setText("#" + detalhes.idEstacao());
            lblDetalhesNome.setText(detalhes.nome());
            lblDetalhesLatitude.setText(String.format("%.6f", detalhes.latitude()));
            lblDetalhesLongitude.setText(String.format("%.6f", detalhes.longitude()));
            lblDetalhesCapacidade.setText(detalhes.maxDocas() + " docas");
            
            int numBicicletas = detalhes.bicicletas() != null ? detalhes.bicicletas().size() : 0;
            lblDetalhesBicicletas.setText(
                String.format("%d/%d (%d%% ocupação)", 
                    numBicicletas, 
                    detalhes.maxDocas(),
                    (numBicicletas * 100) / detalhes.maxDocas())
            );
            
            // Preencher tabela de bicicletas
            ObservableList<BicicletasDto> bikes = FXCollections.observableArrayList();
            if (detalhes.bicicletas() != null) {
                bikes.addAll(detalhes.bicicletas());
            }
            tabelaBicicletasEstacao.setItems(bikes);
            
            modalDetalhes.setVisible(true);
            modalDetalhes.setManaged(true);
            modalDetalhes.toFront();
            
        } catch (Exception e) {
            mostrarErro("Erro ao carregar detalhes da estação: " + e.getMessage());
        }
    }

    @FXML
    private void fecharModalDetalhes() {
        modalDetalhes.setVisible(false);
        modalDetalhes.setManaged(false);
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

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}