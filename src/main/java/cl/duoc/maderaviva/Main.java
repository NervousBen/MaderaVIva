package cl.duoc.maderaviva;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import cl.duoc.maderaviva.controlador.Controller;
import cl.duoc.maderaviva.repositorio.MaderaVivaRepository;
import cl.duoc.maderaviva.repositorio.MySqlMaderaVivaDAO;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        MaderaVivaRepository repository =
                new MaderaVivaRepository(new MySqlMaderaVivaDAO());
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Principal.fxml"));
        loader.setControllerFactory(tipoControlador -> {
            if (tipoControlador == Controller.class) {
                return new Controller(repository);
            }
            throw new IllegalStateException(
                    "Controlador FXML no reconocido: " + tipoControlador.getName());
        });
        Scene scene = new Scene(loader.load());
        stage.setTitle("MaderaViva - Sistema de Gestion");
        stage.setMinWidth(760.0);
        stage.setMinHeight(480.0);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
