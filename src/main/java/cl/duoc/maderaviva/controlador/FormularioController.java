package cl.duoc.maderaviva.controlador;

import cl.duoc.maderaviva.modelo.Caja;
import cl.duoc.maderaviva.modelo.Comprador;
import cl.duoc.maderaviva.modelo.OrdenFabricacion;
import cl.duoc.maderaviva.modelo.Repisa;
import cl.duoc.maderaviva.repositorio.MaderaVivaRepository;
import cl.duoc.maderaviva.repositorio.RepositorioException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.util.Objects;

public class FormularioController {

    private final MaderaVivaRepository repository;
    private final OrdenFabricacion solicitudExistente;

    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private TextField txtCantidad;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private ComboBox<String> cmbEstado;
    @FXML
    private ComboBox<Comprador> cmbComprador;
    @FXML
    private CheckBox chkNuevoComprador;
    @FXML
    private VBox paneNuevoComprador;
    @FXML
    private TextField txtCodigoComprador;
    @FXML
    private TextField txtNombreComprador;
    @FXML
    private TextField txtCorreoComprador;
    @FXML
    private VBox paneRepisa;
    @FXML
    private TextField txtLargo;
    @FXML
    private ComboBox<String> cmbMadera;
    @FXML
    private VBox paneCaja;
    @FXML
    private ComboBox<String> cmbTamano;
    @FXML
    private ComboBox<String> cmbAcabado;

    public FormularioController(MaderaVivaRepository repository,
                                OrdenFabricacion solicitudExistente) {
        this.repository = repository;
        this.solicitudExistente = solicitudExistente;
    }

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Repisa", "Caja"));
        cmbEstado.setItems(FXCollections.observableArrayList(
                "Pendiente", "En Proceso", "Finalizada"));
        cmbMadera.setItems(FXCollections.observableArrayList("pino", "roble"));
        cmbTamano.setItems(FXCollections.observableArrayList("pequena", "grande"));
        cmbAcabado.setItems(FXCollections.observableArrayList("natural", "barnizado"));
        cmbComprador.setConverter(new StringConverter<>() {
            @Override
            public String toString(Comprador comprador) {
                return comprador == null ? "" : comprador.getNombre()
                        + " (" + comprador.getCodigo() + ")";
            }

            @Override
            public Comprador fromString(String value) {
                return null;
            }
        });

        cmbTipo.valueProperty().addListener((observable, anterior, tipo) ->
                actualizarCamposTipo(tipo));
        chkNuevoComprador.selectedProperty().addListener((observable, anterior, seleccionado) ->
                actualizarCamposComprador(seleccionado));
        actualizarCamposComprador(false);
        cargarCompradores();
        prepararFormulario();
    }

    private void cargarCompradores() {
        try {
            cmbComprador.setItems(FXCollections.observableArrayList(
                    repository.listarCompradores()));
        } catch (RepositorioException exception) {
            mostrarError(exception.getMessage());
        }
    }

    private void prepararFormulario() {
        boolean esEdicion = solicitudExistente != null;
        txtCodigo.setDisable(esEdicion);
        cmbEstado.setDisable(!esEdicion);
        if (!esEdicion) {
            cmbTipo.getSelectionModel().selectFirst();
            cmbEstado.getSelectionModel().select("Pendiente");
            cmbComprador.getSelectionModel().selectFirst();
            return;
        }

        txtCodigo.setText(solicitudExistente.getCodigo());
        txtDescripcion.setText(solicitudExistente.getDescripcion());
        txtCantidad.setText(Integer.toString(solicitudExistente.getCantidad()));
        cmbEstado.getSelectionModel().select(solicitudExistente.getEstado());
        if (solicitudExistente instanceof Repisa repisa) {
            cmbTipo.getSelectionModel().select("Repisa");
            txtLargo.setText(Integer.toString(repisa.getLargo()));
            cmbMadera.getSelectionModel().select(repisa.getMadera());
        } else if (solicitudExistente instanceof Caja caja) {
            cmbTipo.getSelectionModel().select("Caja");
            cmbTamano.getSelectionModel().select(caja.getTamano());
            cmbAcabado.getSelectionModel().select(caja.getAcabado());
        }
        for (Comprador comprador : cmbComprador.getItems()) {
            if (comprador.getCodigo().equals(
                    solicitudExistente.getComprador().getCodigo())) {
                cmbComprador.getSelectionModel().select(comprador);
                break;
            }
        }
    }

    private void actualizarCamposTipo(String tipo) {
        boolean esRepisa = "Repisa".equals(tipo);
        paneRepisa.setDisable(!esRepisa);
        paneCaja.setDisable(esRepisa || tipo == null);
    }

    private void actualizarCamposComprador(boolean compradorNuevo) {
        paneNuevoComprador.setDisable(!compradorNuevo);
        paneNuevoComprador.setVisible(compradorNuevo);
        paneNuevoComprador.setManaged(compradorNuevo);
        cmbComprador.setDisable(compradorNuevo);
    }

    @FXML
    private void guardar() {
        try {
            Comprador comprador = obtenerComprador();
            String codigo = txtCodigo.getText();
            String descripcion = txtDescripcion.getText();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            String estado = Objects.requireNonNull(cmbEstado.getValue(),
                    "Selecciona un estado.");

            OrdenFabricacion solicitud;
            if ("Repisa".equals(cmbTipo.getValue())) {
                int largo = Integer.parseInt(txtLargo.getText().trim());
                solicitud = new Repisa(codigo, descripcion, cantidad, comprador,
                        largo, cmbMadera.getValue());
            } else if ("Caja".equals(cmbTipo.getValue())) {
                solicitud = new Caja(codigo, descripcion, cantidad, comprador,
                        cmbTamano.getValue(), cmbAcabado.getValue());
            } else {
                throw new IllegalArgumentException("Selecciona el tipo de solicitud.");
            }
            solicitud.setEstado(estado);

            if (solicitudExistente == null) {
                repository.guardarSolicitud(solicitud, chkNuevoComprador.isSelected());
            } else {
                repository.actualizarSolicitud(solicitud, chkNuevoComprador.isSelected());
            }
            cerrar();
        } catch (NumberFormatException exception) {
            mostrarError("La cantidad y el largo deben ser números enteros.");
        } catch (IllegalArgumentException | NullPointerException exception) {
            mostrarError(exception.getMessage() == null
                    ? "Completa todos los campos obligatorios."
                    : exception.getMessage());
        } catch (RepositorioException exception) {
            mostrarError(exception.getMessage());
        }
    }

    private Comprador obtenerComprador() {
        if (chkNuevoComprador.isSelected()) {
            return new Comprador(txtCodigoComprador.getText(),
                    txtNombreComprador.getText(), txtCorreoComprador.getText());
        }
        Comprador comprador = cmbComprador.getValue();
        if (comprador == null) {
            throw new IllegalArgumentException("Selecciona o registra un comprador.");
        }
        return comprador;
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("No se pudo guardar");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
