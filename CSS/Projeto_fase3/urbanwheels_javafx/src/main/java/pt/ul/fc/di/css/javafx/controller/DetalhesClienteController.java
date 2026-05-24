package pt.ul.fc.di.css.javafx.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pt.ul.fc.di.css.javafx.api.ApiUserController;
import pt.ul.fc.di.css.javafx.session.SessaoCliente;
import pt.ul.fc.di.css.urbanwheels.dto.BicicletasDto;

import pt.ul.fc.di.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.di.css.urbanwheels.dto.ViagemDTO;
import pt.ul.fc.di.css.urbanwheels.dto.UtilizadoresDTO.ClienteDTO.ClienteDetalhesDTO;

import pt.ul.fc.di.css.javafx.api.ApiWeatherWise;
import pt.ul.fc.di.css.urbanwheels.dto.TempoLocalidadeDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class DetalhesClienteController {

    // --- Elementos da Interface (FXML) ---
    @FXML private VBox sidebar;
    @FXML private Button btnFinalizarViagem;
    @FXML private Button btnVerEstacoes;
    @FXML private Button btnLevantarReserva;
    @FXML private Button btnCancelarReserva;

    // Elementos do Dashboard
    @FXML private Label lblId;
    @FXML private Label lblNome;
    @FXML private Label lblEmail;
    @FXML private Label lblSubscricao;
    @FXML private Label lblViagens;

    @FXML private TableView<ViagemDTO> tabelaViagens;

    // Tabela de bicicletas
    @FXML private TableView<BicicletasDto> tabelaBicicletas;

    // Modais
    @FXML private StackPane modalEstacoes;
    @FXML private StackPane modalFinalizar;
    @FXML private StackPane modalLevantarReserva;
    @FXML private StackPane modalCancelarReserva;
    @FXML private ComboBox<EstacaoDto> comboEstacaoOrigem;
    @FXML private ComboBox<EstacaoDto> comboEstacaoDestino;

        // Station + Weather UI
    @FXML private VBox estacaoInfoBox;
    @FXML private Label lblEstacaoNome;
    @FXML private Label lblWeatherCond;
    @FXML private Label lblWeatherTemp;


    // --- Dados e Estado ---
    private Stage stage;
    private ClienteDetalhesDTO cliente;
    private EstacaoDto[] estacoes;
    private boolean temViagemEmCurso = false;
    private boolean temReserva = false;
    private Long idViagemReserva = null;

    @FXML
    public void initialize() {
        try {
            configurarTabelaViagens();
            configurarTabelaBicicletas(); // configure bike table

            if (modalEstacoes != null) {
                modalEstacoes.setVisible(false);
                modalEstacoes.setManaged(false);
            }
            if (modalFinalizar != null) {
                modalFinalizar.setVisible(false);
                modalFinalizar.setManaged(false);
            }
            if (modalLevantarReserva != null) {
                modalLevantarReserva.setVisible(false);
                modalLevantarReserva.setManaged(false);
            }
            if (modalCancelarReserva != null) {
                modalCancelarReserva.setVisible(false);
                modalCancelarReserva.setManaged(false);
            }

            carregarDadosDoCliente();

            if (estacaoInfoBox != null) {
                estacaoInfoBox.setVisible(false);
                estacaoInfoBox.setManaged(false);
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro crítico ao inicializar: " + e.getMessage());
        }
    comboEstacaoOrigem.getSelectionModel()
        .selectedItemProperty()
        .addListener((obs, oldEst, newEst) -> {

            tabelaBicicletas.getItems().clear();

            if (newEst != null) {
                try {
                    EstacaoDto estacaoDetalhes =
                            ApiUserController.getEstacaoDetalhes(newEst.idEstacao());

                    tabelaBicicletas.setItems(
                            FXCollections.observableArrayList(estacaoDetalhes.bicicletas())
                    );

                    // 🔥 NEW
                    mostrarInfoEstacaoComTempo(estacaoDetalhes);

                } catch (Exception e) {
                    mostrarErro("Erro ao carregar estação: " + e.getMessage());
                }
            } else {
                estacaoInfoBox.setVisible(false);
                estacaoInfoBox.setManaged(false);
            }
        });



    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void carregarDadosDoCliente() {
        try {
            Long clienteId = SessaoCliente.getInstancia().getUtilizadorLogado().id();

            // 1. Buscar detalhes do cliente
            this.cliente = ApiUserController.getDetalhesCliente(clienteId);

            // 2. Verificar viagens ativas e reservas
            temViagemEmCurso = false;
            temReserva = false;
            idViagemReserva = null;

            if (cliente.historico() != null) {
                for (ViagemDTO viagem : cliente.historico()) {

                    // Reserva: dataInicio == null e dataFim == null
                    if (viagem.dataInicio() == null && viagem.dataFim() == null) {
                        temReserva = true;
                        idViagemReserva = viagem.idViagem();
                        break;
                    }
                    // Viagem em curso: dataInicio != null mas dataFim == null
                    else if (viagem.dataInicio() != null && viagem.dataFim() == null) {
                        temViagemEmCurso = true;
                        break;
                    }
                }
            }

            // 3. Buscar estações
            this.estacoes = ApiUserController.listarEstacoes();

            // 4. Atualizar a UI
            atualizarInterface();

        } catch (Exception e) {
            System.err.println("Erro ao carregar dados do cliente: " + e.getMessage());
            if (stage != null) onLogout();
        }
    }

    private void atualizarInterface() {
        // Configurar Sidebar
        if (temReserva) {
            btnLevantarReserva.setVisible(true);
            btnLevantarReserva.setManaged(true);

            btnCancelarReserva.setVisible(true);
            btnCancelarReserva.setManaged(true);

            btnFinalizarViagem.setVisible(false);
            btnFinalizarViagem.setManaged(false);
            btnVerEstacoes.setVisible(false);
            btnVerEstacoes.setManaged(false);

        } else if (temViagemEmCurso) {
            btnFinalizarViagem.setVisible(true);
            btnFinalizarViagem.setManaged(true);

            btnVerEstacoes.setVisible(false);
            btnVerEstacoes.setManaged(false);

            btnLevantarReserva.setVisible(false);
            btnLevantarReserva.setManaged(false);
            btnCancelarReserva.setVisible(false);
            btnCancelarReserva.setManaged(false);

        } else {
            btnVerEstacoes.setVisible(true);
            btnVerEstacoes.setManaged(true);

            btnFinalizarViagem.setVisible(false);
            btnFinalizarViagem.setManaged(false);

            btnLevantarReserva.setVisible(false);
            btnLevantarReserva.setManaged(false);
            btnCancelarReserva.setVisible(false);
            btnCancelarReserva.setManaged(false);
        }

        if (cliente != null) {
            lblId.setText("#" + cliente.id());
            lblNome.setText(cliente.nome());
            lblEmail.setText(cliente.email());

            String sub = cliente.tipoSubscricao().toString();
            lblSubscricao.setText(sub);

            lblViagens.setText(String.valueOf((cliente.historico() != null) ? cliente.historico().size() : 0));

            preencherTabelaViagens();
            configurarCombosEstacoes();
        }
    }

    private void configurarTabelaViagens() {
        tabelaViagens.getColumns().clear();

        Label placeholder = new Label("Nenhuma viagem registrada");
        placeholder.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
        tabelaViagens.setPlaceholder(placeholder);

        TableColumn<ViagemDTO, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleLongProperty(data.getValue().idViagem()).asObject());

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
            if (v.getValue().dataInicio() == null) return new SimpleStringProperty("Reserva");
            return new SimpleStringProperty(v.getValue().dataInicio().format(formatter));
        });

        TableColumn<ViagemDTO, String> colFim = new TableColumn<>("Fim");
        colFim.setCellValueFactory(v -> {
            if (v.getValue().dataInicio() == null) return new SimpleStringProperty("-");
            if (v.getValue().dataFim() != null) return new SimpleStringProperty(v.getValue().dataFim().format(formatter));
            return new SimpleStringProperty("Em Curso");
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
    private VBox historicoContainer;

    @FXML
    private Button btnToggleHistorico;

    @FXML
    private void toggleHistorico() {
        boolean visible = historicoContainer.isVisible();
        historicoContainer.setVisible(!visible);
        historicoContainer.setManaged(!visible);
        btnToggleHistorico.setText(visible ? "Mostrar Histórico" : "Ocultar Histórico");
    }


    private void configurarTabelaBicicletas() {
        tabelaBicicletas.getColumns().clear();

        TableColumn<BicicletasDto, Long> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(data -> new javafx.beans.property.SimpleLongProperty(data.getValue().id()).asObject());

        TableColumn<BicicletasDto, String> colModelo = new TableColumn<>("Modelo");
        colModelo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().modelo()));

        TableColumn<BicicletasDto, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().estadoBicicleta()));

        // Column with buttons
        TableColumn<BicicletasDto, Void> colAcoes = new TableColumn<>("Ações");
        colAcoes.setCellFactory(param -> new TableCell<>() {
            private final Button btnReservar = new Button("Reservar");
            private final Button btnLevantar = new Button("Levantar");
            private final HBox container = new HBox(5, btnReservar, btnLevantar);

            {
                // Styles
                btnReservar.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                btnLevantar.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");

                // Reservar
                btnReservar.setOnAction(event -> {
                    BicicletasDto bike = getTableView().getItems().get(getIndex());
                    try {
                        Long clienteId = SessaoCliente.getInstancia().getUtilizadorLogado().id();
                        Long estacaoId = comboEstacaoOrigem.getValue().idEstacao();

                        ApiUserController.reservarBike(clienteId, bike.id(), estacaoId);

                        // Refresh table with updated bikes
                        EstacaoDto estacaoDetalhes = ApiUserController.getEstacaoDetalhes(estacaoId);
                        tabelaBicicletas.setItems(FXCollections.observableArrayList(estacaoDetalhes.bicicletas()));
                        mostrarInfo("Bicicleta #" + bike.id() + " reservada com sucesso!");
                        carregarDadosDoCliente();
                        tabelaBicicletas.getItems().clear();
                        tabelaBicicletas.refresh();
                    } catch (Exception e) {
                        mostrarErro("Erro ao reservar: " + e.getMessage());
                    }
                });
                // Levantar bike
                btnLevantar.setOnAction(event -> {
                    BicicletasDto bike = getTableView().getItems().get(getIndex());
                    try {
                        Long clienteId = SessaoCliente.getInstancia().getUtilizadorLogado().id();
                        Long estacaoId = comboEstacaoOrigem.getValue().idEstacao();

                        // API call
                        ApiUserController.levantarBike(clienteId, bike.id(), estacaoId);

                        // Clear ComboBox selection to trigger listener properly
                        comboEstacaoOrigem.getSelectionModel().clearSelection();

                        // Clear bike table immediately
                        tabelaBicicletas.getItems().clear();

                        // Refresh client trips/reservations
                        carregarDadosDoCliente();

                        mostrarInfo("Bicicleta #" + bike.id() + " levantada com sucesso!");
                    } catch (Exception e) {
                        mostrarErro("Erro ao levantar: " + e.getMessage());
                    }
                });


            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    BicicletasDto bike = getTableView().getItems().get(getIndex());

                    // Enable/disable buttons based on bike state
                    switch (bike.estadoBicicleta().toUpperCase()) {
                        case "DISPONIVEL":
                            btnReservar.setDisable(false);
                            btnLevantar.setDisable(false);
                            break;
                        case "RESERVADO":
                            // Only enable levantar if reserved by this client
                            // Here we assume you check it elsewhere; otherwise, disable both
                            btnReservar.setDisable(true);
                            btnLevantar.setDisable(false);
                            break;
                        default: // EM_USO or others
                            btnReservar.setDisable(true);
                            btnLevantar.setDisable(true);
                            break;
                    }

                    setGraphic(container);
                }
            }
        });

        tabelaBicicletas.getColumns().addAll(colId, colModelo, colEstado, colAcoes);

        Label placeholder = new Label("Nenhuma bicicleta disponível");
        placeholder.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 14px;");
        tabelaBicicletas.setPlaceholder(placeholder);
    }
    
    private void mostrarInfo(String mensagem) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Informação");
    alert.setHeaderText(null);
    alert.setContentText(mensagem);
    alert.showAndWait();
}


private void configurarCombosEstacoes() {
    if (estacoes == null) return;

    ObservableList<EstacaoDto> lista = FXCollections.observableArrayList(Arrays.asList(estacoes));

    // Set items for origin only
    comboEstacaoOrigem.setItems(lista);

    // Custom cell rendering for ComboBox
    comboEstacaoOrigem.setCellFactory(lv -> new ListCell<>() {
        @Override
        protected void updateItem(EstacaoDto item, boolean empty) {
            super.updateItem(item, empty);
            setText((empty || item == null) ? null : item.nome());
        }
    });
    comboEstacaoOrigem.setButtonCell(new ListCell<>() {
        @Override
        protected void updateItem(EstacaoDto item, boolean empty) {
            super.updateItem(item, empty);
            setText((empty || item == null) ? null : item.nome());
        }
    });

    // Update bikes table when origin station changes
    comboEstacaoOrigem.getSelectionModel().selectedItemProperty().addListener((obs, oldEst, newEst) -> {
        tabelaBicicletas.getItems().clear();

        if (newEst != null) {
            System.out.println("DEBUG: Selected station: " + newEst.nome());

            if (newEst.bicicletas() != null && !newEst.bicicletas().isEmpty()) {
                System.out.println("DEBUG: Available bikes: " + newEst.bicicletas().size());
                ObservableList<BicicletasDto> bikes = FXCollections.observableArrayList(newEst.bicicletas());
                tabelaBicicletas.setItems(bikes);
            } else {
                System.out.println("DEBUG: No bikes available for this station");
            }
        }
    });
}

private void mostrarInfoEstacaoComTempo(EstacaoDto estacao) {
    if (estacao == null) {
        estacaoInfoBox.setVisible(false);
        estacaoInfoBox.setManaged(false);
        return;
    }

    lblEstacaoNome.setText("📍 " + estacao.nome());

    try {
        // Use the BigDecimal values directly — DO NOT convert to double
        BigDecimal lat = estacao.latitude(); 
        BigDecimal lon = estacao.longitude();
        Long clienteId = SessaoCliente.getInstancia().getUtilizadorLogado().id();

        List<TempoLocalidadeDTO> previsoes =
                ApiWeatherWise.obterPrevisaoTempo(lat, lon, clienteId);

        if (previsoes != null && !previsoes.isEmpty()) {
            TempoLocalidadeDTO hoje = previsoes.get(0);

            lblWeatherCond.setText("☁️ " + hoje.condition());
            lblWeatherTemp.setText(
                    String.format("🌡 %.1f °C", hoje.temperature())
            );
        } else {
            lblWeatherCond.setText("☁️ --");
            lblWeatherTemp.setText("🌡 -- °C");
        }

        estacaoInfoBox.setVisible(true);
        estacaoInfoBox.setManaged(true);

    } catch (Exception e) {
        lblWeatherCond.setText("☁️ Indisponível");
        lblWeatherTemp.setText("🌡 -- °C");

        estacaoInfoBox.setVisible(true);
        estacaoInfoBox.setManaged(true);
    }
}





    // --- Modais ---
    @FXML private void abrirModalEstacoes() {
        modalEstacoes.setVisible(true);
        modalEstacoes.setManaged(true);
        modalEstacoes.toFront();
    }

    @FXML private void fecharModalEstacoes() {
        modalEstacoes.setVisible(false);
        modalEstacoes.setManaged(false);
    }

    @FXML private void abrirModalFinalizarViagem() {
        try {
            // Ensure stations are loaded
            if (estacoes == null || estacoes.length == 0) {
                estacoes = ApiUserController.listarEstacoes();
            }

            ObservableList<EstacaoDto> lista = FXCollections.observableArrayList(Arrays.asList(estacoes));
            comboEstacaoDestino.setItems(lista);

            // Custom cell factory to show station names
            comboEstacaoDestino.setCellFactory(lv -> new ListCell<>() {
                @Override
                protected void updateItem(EstacaoDto item, boolean empty) {
                    super.updateItem(item, empty);
                    setText((empty || item == null) ? null : item.nome());
                }
            });

            comboEstacaoDestino.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(EstacaoDto item, boolean empty) {
                    super.updateItem(item, empty);
                    setText((empty || item == null) ? null : item.nome());
                }
            });

            modalFinalizar.setVisible(true);
            modalFinalizar.setManaged(true);
            modalFinalizar.toFront();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao carregar estações: " + e.getMessage());
        }
    }


    @FXML private void fecharModalFinalizar() {
        modalFinalizar.setVisible(false);
        modalFinalizar.setManaged(false);
    }

    @FXML private void abrirModalLevantarReserva() {
        modalLevantarReserva.setVisible(true);
        modalLevantarReserva.setManaged(true);
        modalLevantarReserva.toFront();
    }

    @FXML private void fecharModalLevantarReserva() {
        modalLevantarReserva.setVisible(false);
        modalLevantarReserva.setManaged(false);
    }

    @FXML private void abrirModalCancelarReserva() {
        modalCancelarReserva.setVisible(true);
        modalCancelarReserva.setManaged(true);
        modalCancelarReserva.toFront();
    }

    @FXML private void fecharModalCancelarReserva() {
        modalCancelarReserva.setVisible(false);
        modalCancelarReserva.setManaged(false);
    }

    // --- Ações ---
    @FXML private void confirmarLevantarReserva() {
        if (idViagemReserva == null) {
            mostrarErro("Nenhuma reserva encontrada.");
            return;
        }
        try {
            ApiUserController.levantarReserva(idViagemReserva);

            // Clear table and refresh immediately
            tabelaBicicletas.getItems().clear();
            tabelaBicicletas.refresh();

            fecharModalLevantarReserva();
            carregarDadosDoCliente();
        } catch (Exception e) {
            mostrarErro("Erro ao levantar reserva: " + e.getMessage());
        }
    }

    @FXML
    private void confirmarCancelarReserva() {
        if (idViagemReserva == null) {
            mostrarErro("Nenhuma reserva encontrada.");
            return;
        }
        try {
            ApiUserController.cancelarReserva(idViagemReserva);
            fecharModalCancelarReserva();
            carregarDadosDoCliente();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao cancelar reserva: " + e.getMessage());
        }
    }

@FXML private void confirmarEstacaoOrigem() {
    EstacaoDto estacao = comboEstacaoOrigem.getValue();
    if (estacao == null) {
        mostrarErro("Selecione uma estação de origem.");
        return;
    }

    try {
        // Fetch full station details including bikes
        EstacaoDto estacaoDetalhes = ApiUserController.getEstacaoDetalhes(estacao.idEstacao());

        ObservableList<BicicletasDto> bikes = FXCollections.observableArrayList(estacaoDetalhes.bicicletas());
        tabelaBicicletas.setItems(bikes);

        System.out.println("DEBUG: Iniciar viagem em " + estacao.nome() + " | Bikes carregadas: " + bikes.size());

        fecharModalEstacoes();
    } catch (Exception e) {
        tabelaBicicletas.getItems().clear();
        mostrarErro("Não foi possível carregar bicicletas: " + e.getMessage());
    }
}

@FXML
private void confirmarEstacaoDestino() {
    EstacaoDto destino = comboEstacaoDestino.getValue();
    if (destino == null) {
        mostrarErro("Selecione uma estação de destino.");
        return;
    }

    // Find the current trip in progress
    ViagemDTO viagemEmCurso = cliente.historico().stream()
        .filter(v -> v.dataInicio() != null && v.dataFim() == null)
        .findFirst()
        .orElse(null);

    if (viagemEmCurso == null) {
        mostrarErro("Nenhuma viagem em curso encontrada.");
        return;
    }

    try {
        ApiUserController.terminarViagem(viagemEmCurso.idViagem(), destino.idEstacao());
        fecharModalFinalizar();
        carregarDadosDoCliente(); // refresh UI
        mostrarErro("Viagem finalizada com sucesso!");
    } catch (Exception e) {
        e.printStackTrace();
        mostrarErro("Erro ao finalizar viagem: " + e.getMessage());
    }
}

    @FXML
    private void onLogout() {
        SessaoCliente.getInstancia().encerrarSessao();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/init.fxml"));
            Parent root = loader.load();
            InitController initController = loader.getController();
            if (initController != null) {
                initController.setPrimaryStage(stage);
            }
            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("UrbanWheels - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Atenção");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}
