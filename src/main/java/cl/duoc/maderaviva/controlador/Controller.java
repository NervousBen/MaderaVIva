package cl.duoc.maderaviva.controlador;

import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class Controller {

    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<?> tableSolicitudes;

    @FXML
    private TableColumn<?,?> colCodigo;

    @FXML
    private TableColumn<?,?> colTipo;

    @FXML
    private TableColumn<?,?> colComprador;

    @FXML
    private TableColumn<?,?> colEstado;
}
