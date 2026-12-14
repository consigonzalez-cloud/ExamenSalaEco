package cl.duoc.salaeco.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.io.IOException;

import cl.duoc.salaeco.model.Reserva;
import cl.duoc.salaeco.repository.RepositoryDAO;
import cl.duoc.salaeco.dao.ReservaDAOImpl;
import cl.duoc.salaeco.dao.PersistenciaException;
import cl.duoc.salaeco.controller.FormularioController;

public class ReservasController {

    private final RepositoryDAO repositorio =
            new RepositoryDAO(new ReservaDAOImpl());

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<Reserva> tablaReservas;

    @FXML
    private TableColumn<Reserva, String> colId;

    @FXML
    private TableColumn<Reserva, String> colTipo;

    @FXML
    private TableColumn<Reserva, String> colBanda;

    @FXML
    private TableColumn<Reserva, String> colEstado;

    @FXML
    private TableColumn<Reserva, String> colCosto;

    @FXML
    public void initialize() {

        colId.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getId()));

        colTipo.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getTipo()));

        colBanda.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getBanda().getNombreArtistico()));

        colEstado.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        datos.getValue().getEstado().toString()));

        colCosto.setCellValueFactory(datos ->
                new SimpleStringProperty(
                        "$" + Math.round(datos.getValue().calcularCosto())));

        cargarReservas();

        txtBuscar.textProperty().addListener(
                (observable, anterior, nuevo) -> cargarReservas()
        );
    }

    private void cargarReservas() {

        String busqueda = txtBuscar.getText().toLowerCase().trim();

        tablaReservas.getItems().clear();

        try {
        for (Reserva reserva : repositorio.listar()) {

            String id = reserva.getId().toLowerCase();

            String banda = reserva.getBanda()
                    .getNombreArtistico().toLowerCase();

            if (id.contains(busqueda) || banda.contains(busqueda) || reserva.getBanda().getNombreContacto().toLowerCase().contains(busqueda) || reserva.getBanda().getTelefono().contains(busqueda)) {

                tablaReservas.getItems().add(reserva);
            }
        }
        } catch (Exception e) { mostrarError(e); }
    }

    @FXML
    private void registrar() {

        abrirFormulario(null);
    }

    @FXML
    private void editar() {

        Reserva reserva = tablaReservas
                .getSelectionModel().getSelectedItem();

        if (reserva == null) {

            Alert alerta = new Alert(Alert.AlertType.WARNING);

            alerta.setTitle("Sala Eco");
            alerta.setHeaderText("Debe seleccionar una reserva");

            aplicarEstilo(alerta);

            alerta.showAndWait();

            return;
        }

        abrirFormulario(reserva);
    }

    private void abrirFormulario(Reserva reserva) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/salaeco/formulario-reserva.fxml")
            );

            Parent formulario = loader.load();

            FormularioController controlador =
                    loader.getController();

            Stage ventana = new Stage();

            if (reserva == null) {

                ventana.setTitle("Sala Eco - Nueva reserva");

            } else {

                controlador.cargarReserva(reserva);

                ventana.setTitle(
                        "Sala Eco - Editar " + reserva.getId()
                );
            }

            ScrollPane scroll = new ScrollPane(formulario);

            scroll.setFitToWidth(true);

            scroll.getStylesheets().add(
                    getClass().getResource(
                            "/cl/duoc/salaeco/tema-eco.css"
                    ).toExternalForm()
            );

            ventana.setScene(new Scene(scroll, 500, 600));

            ventana.initModality(Modality.APPLICATION_MODAL);

            ventana.showAndWait();

            cargarReservas();

        } catch (Exception e) {

            System.out.println("Error al abrir el formulario");

            mostrarError(e);
        }
    }

    @FXML
    private void eliminar() {

        Reserva reserva = tablaReservas
                .getSelectionModel().getSelectedItem();

        if (reserva == null) {

            Alert alerta = new Alert(Alert.AlertType.WARNING);

            alerta.setTitle("Sala Eco");
            alerta.setHeaderText("Ninguna reserva seleccionada");
            alerta.setContentText("Debe seleccionar una reserva");

            aplicarEstilo(alerta);

            alerta.showAndWait();

            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmacion.setTitle("Sala Eco");
        confirmacion.setHeaderText("Eliminar reserva");

        confirmacion.setContentText(
                "¿Está seguro de eliminar la reserva "
                        + reserva.getId() + "?"
        );

        aplicarEstilo(confirmacion);

        if (confirmacion.showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.OK) {

            try { repositorio.eliminar(reserva.getId()); cargarReservas(); }
            catch (Exception e) { mostrarError(e); }
        }
    }

    private void mostrarError(Exception e) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText("Error de operación");
        alerta.setContentText(e.getMessage());
        aplicarEstilo(alerta); alerta.showAndWait();
    }

    private void aplicarEstilo(Alert alerta) {

        alerta.getDialogPane().getStylesheets().add(
                getClass().getResource(
                        "/cl/duoc/salaeco/tema-eco.css"
                ).toExternalForm()
        );
    }
}