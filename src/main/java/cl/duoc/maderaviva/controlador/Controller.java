package cl.duoc.maderaviva.controlador;

import cl.duoc.maderaviva.modelo.OrdenFabricacion;
import cl.duoc.maderaviva.repositorio.MaderaVivaRepository;
import cl.duoc.maderaviva.repositorio.RepositorioException;
import cl.duoc.maderaviva.repositorio.SolicitudResumen;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class Controller {

    private final MaderaVivaRepository repository;
    private final ObservableList<SolicitudResumen> solicitudes =
            FXCollections.observableArrayList();

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<SolicitudResumen> tableSolicitudes;
    @FXML
    private TableColumn<SolicitudResumen, String> colCodigo;
    @FXML
    private TableColumn<SolicitudResumen, String> colTipo;
    @FXML
    private TableColumn<SolicitudResumen, String> colComprador;
    @FXML
    private TableColumn<SolicitudResumen, String> colEstado;
    @FXML
    private TableColumn<SolicitudResumen, String> colValor;

    public Controller(MaderaVivaRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colComprador.setCellValueFactory(new PropertyValueFactory<>("comprador"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(cell -> javafx.beans.binding.Bindings.createStringBinding(
                () -> formatoPesos(cell.getValue().getValorFinal())));

        FilteredList<SolicitudResumen> filtradas = new FilteredList<>(solicitudes, item -> true);
        tableSolicitudes.setItems(filtradas);
        txtBuscar.textProperty().addListener((observable, anterior, actual) -> {
            filtradas.setPredicate(item -> repository.coincideBusqueda(item, actual));
        });
        recargarSolicitudes();
    }

    @FXML
    private void nuevaSolicitud() {
        abrirFormulario(null);
    }

    @FXML
    private void editarSolicitud() {
        SolicitudResumen seleccionada = tableSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selecciona una solicitud",
                    "Debes seleccionar una solicitud para editarla.");
            return;
        }
        abrirFormulario(seleccionada.getSolicitud());
    }

    @FXML
    private void eliminarSolicitud() {
        SolicitudResumen seleccionada = tableSolicitudes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Selecciona una solicitud",
                    "Debes seleccionar una solicitud para eliminarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar " + seleccionada.getCodigo());
        confirmacion.setContentText("Esta acción eliminará la solicitud de la base de datos.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarSolicitud(seleccionada.getCodigo());
                recargarSolicitudes();
            } catch (RepositorioException exception) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar",
                        exception.getMessage());
            }
        }
    }

    private void abrirFormulario(OrdenFabricacion solicitud) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/Formulario.fxml"));
            loader.setControllerFactory(tipoControlador -> {
                if (tipoControlador == FormularioController.class) {
                    return new FormularioController(repository, solicitud);
                }
                throw new IllegalStateException(
                        "Controlador FXML no reconocido: " + tipoControlador.getName());
            });
            Parent vista = loader.load();
            Stage ventana = new Stage();
            ventana.setTitle(solicitud == null
                    ? "Nueva solicitud - MaderaViva"
                    : "Editar solicitud - MaderaViva");
            ventana.initModality(Modality.WINDOW_MODAL);
            Window propietario = tableSolicitudes.getScene().getWindow();
            ventana.initOwner(propietario);
            ventana.setScene(new javafx.scene.Scene(vista));
            ventana.setOnHidden(event -> recargarSolicitudes());
            ventana.showAndWait();
        } catch (IOException | IllegalStateException exception) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario",
                    exception.getMessage());
        }
    }

    private void recargarSolicitudes() {
        try {
            solicitudes.setAll(repository.listarSolicitudes());
        } catch (RepositorioException exception) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión",
                    exception.getMessage()
                            + "\n\nComprueba que Apache y MySQL estén activos en XAMPP.");
        }
    }

    private String formatoPesos(int valor) {
        NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        return "$" + formato.format(valor);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
