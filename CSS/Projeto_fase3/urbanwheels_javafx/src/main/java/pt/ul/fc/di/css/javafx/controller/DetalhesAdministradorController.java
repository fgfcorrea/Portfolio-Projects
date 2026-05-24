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
import pt.ul.fc.di.css.urbanwheels.dto.ManutencaoDTO;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.AdministradorDTO.AdministradorDetalhesDTO;
import pt.ul.fc.di.css.javafx.session.SessaoAdministrador;

import java.time.format.DateTimeFormatter;

public class DetalhesAdministradorController {

    // --- Elementos da Interface (FXML) ---
    @FXML private VBox sidebar;
    @FXML private Label lblId;
    @FXML private Label lblNome;
    @FXML private Label lblEmail;
    @FXML private Label lblTipo;
    @FXML private TableView<ManutencaoDTO> tabelaManutencoes;
    
    // --- Dados e Estado ---
    private Stage stage;
    private AdministradorDetalhesDTO admin;

    @FXML
    public void initialize() {
        try {
            // Configurar colunas da tabela
            configurarTabelaManutencoes();
            
            // Carregar dados
            carregarDadosDoAdministrador();
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro crítico ao inicializar: " + e.getMessage());
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void carregarDadosDoAdministrador() {
        try {
            Long adminId = SessaoAdministrador.getInstancia().getUtilizadorLogado().id();
            
            // 1. Buscar detalhes do administrador
            this.admin = ApiUserController.getDetalhesAdministrador(adminId);
            
            // 2. Atualizar a UI
            atualizarInterface();
            
        } catch (Exception e) {
            System.err.println("Erro ao carregar dados do administrador: " + e.getMessage());
            if (stage != null) onLogout();
        }
    }

    private void atualizarInterface() {
        if (admin != null) {
            lblId.setText("#" + admin.id());
            lblNome.setText(admin.nome());
            lblEmail.setText(admin.email());
            lblTipo.setText(admin.tipo().toUpperCase());
            
            preencherTabelaManutencoes();
        }
    }

    private void configurarTabelaManutencoes() {
        tabelaManutencoes.getColumns().clear();

        // Configurar placeholder (mensagem quando vazio)
        Label placeholder = new Label("Nenhuma manutenção registrada");
        placeholder.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
        tabelaManutencoes.setPlaceholder(placeholder);

        // Coluna ID
        TableColumn<ManutencaoDTO, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleLongProperty(data.getValue().idManutencao()).asObject()
        );
        
        // Coluna Bicicleta
        TableColumn<ManutencaoDTO, String> colBike = new TableColumn<>("Bicicleta");
        colBike.setCellValueFactory(v -> 
            new SimpleStringProperty("Bike #" + v.getValue().bicicletaId())
        );
        
        // Coluna Descrição
        TableColumn<ManutencaoDTO, String> colDescricao = new TableColumn<>("Descrição");
        colDescricao.setCellValueFactory(v -> 
            new SimpleStringProperty(v.getValue().descricao())
        );
        
        // Coluna Custo
        TableColumn<ManutencaoDTO, String> colCusto = new TableColumn<>("Custo (€)");
        colCusto.setCellValueFactory(v -> 
            new SimpleStringProperty(String.format("%.2f €", v.getValue().custo()))
        );
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM HH:mm");
        
        // Coluna Início
        TableColumn<ManutencaoDTO, String> colInicio = new TableColumn<>("Início");
        colInicio.setCellValueFactory(v -> 
            new SimpleStringProperty(v.getValue().dataInicio().format(formatter))
        );
        
        // Coluna Estado (Em Manutenção ou Finalizada)
        TableColumn<ManutencaoDTO, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(v -> {
            if (v.getValue().dataFim() == null) {
                return new SimpleStringProperty("Em Manutenção");
            }
            return new SimpleStringProperty("Finalizada");
        });

        // Aplicar badge na coluna Estado
        colEstado.setCellFactory(column -> new TableCell<ManutencaoDTO, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("badge-manutencao");

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    if (item.equals("Em Manutenção")) {
                        getStyleClass().add("badge-manutencao");
                        setStyle("-fx-text-fill: #ef6c00; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    }
                }
            }
        });
        
        tabelaManutencoes.getColumns().addAll(colId, colBike, colDescricao, colCusto, colInicio, colEstado);
    }

    private void preencherTabelaManutencoes() {
        ObservableList<ManutencaoDTO> manutencoes = FXCollections.observableArrayList();
        if (admin.manutencoes() != null) {
            manutencoes.addAll(admin.manutencoes());
        }
        tabelaManutencoes.setItems(manutencoes);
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

    @FXML
    private void abrirVerEstacoes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ver-estacoes.fxml"));
            Parent root = loader.load();
            
            VerEstacoesController controller = loader.getController();
            controller.setStage(stage);
            
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("UrbanWheels - Gestão de Estações");
            
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao abrir gestão de estações: " + e.getMessage());
        }
    }

    @FXML
    private void abrirListarClientes() {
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
    private void abrirListarAdministradores() {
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

    private void mostrarInfo(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informação");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Atenção");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}