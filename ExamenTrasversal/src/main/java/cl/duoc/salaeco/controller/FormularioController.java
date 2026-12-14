package cl.duoc.salaeco.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.Optional;

import cl.duoc.salaeco.model.Banda;
import cl.duoc.salaeco.model.Estado;
import cl.duoc.salaeco.model.Reserva;
import cl.duoc.salaeco.model.Ensayo;
import cl.duoc.salaeco.model.Grabacion;
import cl.duoc.salaeco.model.Mezcla;
import cl.duoc.salaeco.repository.RepositoryDAO;
import cl.duoc.salaeco.dao.ReservaDAOImpl;
import cl.duoc.salaeco.dao.PersistenciaException;

public class FormularioController {

    private final RepositoryDAO repositorio =
            new RepositoryDAO(new ReservaDAOImpl());

    private Reserva reservaEditada;

    @FXML
    private Label lblTitulo;

    @FXML
    private ComboBox<Estado> cmbEstado;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private ComboBox<Banda> cmbBanda;

    @FXML
    private DatePicker dpFecha;

    @FXML
    private ComboBox<Integer> cmbHora;

    @FXML
    private ComboBox<String> cmbSala;

    @FXML
    private TextField txtHoras;

    @FXML
    private TextField txtCanales;

    @FXML
    private TextField txtCanciones;

    @FXML
    private CheckBox chkBackline;

    @FXML
    private CheckBox chkMasterizacion;

    @FXML
    public void initialize() {

        cmbTipo.getItems().addAll(
                "Ensayo", "Grabación", "Mezcla");

        cmbSala.getItems().addAll("A", "B", "C");

        cmbEstado.getItems().setAll(Estado.todos());

        cmbEstado.setValue(Estado.SOLICITADA);
        cmbEstado.setDisable(true);

        for (int hora = 9; hora <= 22; hora++) {
            cmbHora.getItems().add(hora);
        }

        dpFecha.setValue(LocalDate.now());

        try { cmbBanda.getItems().setAll(repositorio.obtenerBandas()); } catch (Exception e) { mostrarError(e.getMessage()); }

        cmbTipo.setOnAction(evento -> actualizarCampos());

        actualizarCampos();
    }

    private void actualizarCampos() {

        String tipo = cmbTipo.getValue();

        txtHoras.setDisable(true);
        txtCanales.setDisable(true);
        txtCanciones.setDisable(true);
        chkBackline.setDisable(true);
        chkMasterizacion.setDisable(true);

        if ("Ensayo".equals(tipo)) {

            txtHoras.setDisable(false);
            chkBackline.setDisable(false);

        } else if ("Grabación".equals(tipo)) {

            txtHoras.setDisable(false);
            txtCanales.setDisable(false);

        } else if ("Mezcla".equals(tipo)) {

            txtCanciones.setDisable(false);
            chkMasterizacion.setDisable(false);
        }
    }

    public void cargarReserva(Reserva reserva) {

        reservaEditada = reserva;

        lblTitulo.setText("Editar " + reserva.getId());

        cmbEstado.setValue(reserva.getEstado());
        cmbEstado.setDisable(false);

        cmbTipo.setValue(reserva instanceof Grabacion ? "Grabación" : reserva.getTipo());
        cmbTipo.setDisable(true);

        cmbBanda.setValue(cmbBanda.getItems().stream().filter(b -> b.getId() == reserva.getBanda().getId()).findFirst().orElse(reserva.getBanda()));
        dpFecha.setValue(LocalDate.parse(reserva.getFecha()));
        cmbHora.setValue(reserva.getHoraInicio());
        cmbSala.setValue(reserva.getSala());

        if (reserva instanceof Ensayo e) {
            txtHoras.setText(String.valueOf(e.getHoras()));
            chkBackline.setSelected(e.isBacklinecompleto());
        } else if (reserva instanceof Grabacion g) {
            txtHoras.setText(String.valueOf(g.getHoras()));
            txtCanales.setText(String.valueOf(g.getCanales()));
        } else if (reserva instanceof Mezcla m) {
            txtCanciones.setText(String.valueOf(m.getCanciones()));
            chkMasterizacion.setSelected(m.getCanacionMesterizada());
        }

        actualizarCampos();
    }

    @FXML
    private void registrarBanda() {

        Dialog<ButtonType> dialogo = new Dialog<>();

        dialogo.setTitle("Sala Eco");
        dialogo.setHeaderText("Registrar nueva banda");

        TextField txtNombre = new TextField();
        TextField txtContacto = new TextField();
        TextField txtTelefono = new TextField();

        VBox contenido = new VBox(10);

        contenido.getChildren().addAll(
                new Label("Nombre de la banda"),
                txtNombre,
                new Label("Nombre del contacto"),
                txtContacto,
                new Label("Teléfono"),
                txtTelefono
        );

        dialogo.getDialogPane().setContent(contenido);

        aplicarEstilo(dialogo);

        dialogo.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL
        );

        Optional<ButtonType> resultado = dialogo.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {

            String nombre = txtNombre.getText().trim();
            String contacto = txtContacto.getText().trim();
            String telefono = txtTelefono.getText().trim();

            if (nombre.isEmpty() || contacto.isEmpty()) {
                mostrarError("Debe completar todos los datos");
                return;
            }

            if (!telefono.matches("[0-9]{9}")) {
                mostrarError("El teléfono debe tener 9 dígitos");
                return;
            }

            try {

                int id = 0;

                Banda banda = new Banda(
                        id, nombre, contacto, telefono
                );

                repositorio.agregarBanda(banda);

                cmbBanda.getItems().setAll(
                        repositorio.obtenerBandas()
                );

                cmbBanda.setValue(banda);

            } catch (Exception e) {

                mostrarError(e.getMessage());
            }
        }
    }

    @FXML
    private void cancelar() {

        Stage ventana = (Stage) cmbTipo.getScene().getWindow();

        ventana.close();
    }

    private void mostrarError(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.ERROR);

        alerta.setTitle("Sala Eco");
        alerta.setHeaderText("Datos incorrectos");
        alerta.setContentText(mensaje);

        aplicarEstilo(alerta);

        alerta.showAndWait();
    }

    @FXML
    private void guardar() {

        if (cmbTipo.getValue() == null) {
            mostrarError("Debe seleccionar un tipo de reserva");
            return;
        }

        if (cmbBanda.getValue() == null) {
            mostrarError("Debe seleccionar una banda");
            return;
        }

        if (dpFecha.getValue() == null) {
            mostrarError("Debe seleccionar una fecha");
            return;
        }

        if (cmbHora.getValue() == null) {
            mostrarError("Debe seleccionar una hora");
            return;
        }

        if (cmbSala.getValue() == null) {
            mostrarError("Debe seleccionar una sala");
            return;
        }

        if (cmbEstado.getValue() == null) {
            mostrarError("Debe seleccionar un estado");
            return;
        }

        String tipo = cmbTipo.getValue();

        try {

            int horas = 0;
            int canales = 0;
            int canciones = 0;

            if ("Ensayo".equals(tipo)) {

                horas = Integer.parseInt(txtHoras.getText().trim());

                if (horas < 1 || horas > 6) {
                    mostrarError("El ensayo debe durar entre 1 y 6 horas");
                    return;
                }

            } else if ("Grabación".equals(tipo)) {

                horas = Integer.parseInt(txtHoras.getText().trim());
                canales = Integer.parseInt(txtCanales.getText().trim());

                if (horas < 2 || horas > 12) {
                    mostrarError("La grabación debe durar entre 2 y 12 horas");
                    return;
                }

                if (canales < 1 || canales > 24) {
                    mostrarError("Debe ingresar entre 1 y 24 canales");
                    return;
                }

            } else if ("Mezcla".equals(tipo)) {

                canciones = Integer.parseInt(
                        txtCanciones.getText().trim()
                );

                if (canciones < 1 || canciones > 15) {
                    mostrarError("Debe ingresar entre 1 y 15 canciones");
                    return;
                }
            }

            String id;

            if (reservaEditada == null) {

                id = repositorio.existeID(tipo.equals("Ensayo") ? "E" : tipo.equals("Grabación") ? "G" : "M").trim();

            } else {

                id = reservaEditada.getId();
            }

            Banda banda = cmbBanda.getValue();
            String fecha = dpFecha.getValue().toString();
            int hora = cmbHora.getValue();
            String sala = cmbSala.getValue();

            Reserva reserva;

            switch (tipo) {

                case "Ensayo":

                    reserva = new Ensayo(id, fecha, hora, sala, banda, horas, chkBackline.isSelected());
                    break;
                case "Grabación":
                    reserva = new Grabacion(id, fecha, hora, sala, banda, horas, canales);
                    break;
                case "Mezcla":
                    reserva = new Mezcla(id, fecha, hora, sala, banda, canciones, chkMasterizacion.isSelected());
                    break;

                default:

                    mostrarError("Tipo de reserva incorrecto");
                    return;
            }

            double costo = reserva.calcularCosto();

            String mensaje;

            if (reservaEditada == null) {

                repositorio.agregar(reserva);

                mensaje = "Reserva registrada correctamente";

            } else {

                reserva.setEstado(cmbEstado.getValue());

                repositorio.actualizar(reserva);

                mensaje = "Reserva actualizada correctamente";
            }

            Alert alerta = new Alert(Alert.AlertType.INFORMATION);

            alerta.setTitle("Sala Eco");
            alerta.setHeaderText(mensaje);

            alerta.setContentText(
                    "ID: " + id + "\n" +
                            "Total: $" + Math.round(costo)
            );

            aplicarEstilo(alerta);

            alerta.showAndWait();

            cancelar();

        } catch (NumberFormatException e) {

            mostrarError("Debe ingresar números enteros válidos");

        } catch (Exception e) {

            mostrarError(e.getMessage());
        }
    }

    private void aplicarEstilo(Dialog<?> dialogo) {

        dialogo.getDialogPane().getStylesheets().add(
                getClass().getResource(
                        "/cl/duoc/salaeco/tema-eco.css"
                ).toExternalForm()
        );
    }
}