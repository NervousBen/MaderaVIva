module com.example.maderaviva {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.almasb.fxgl.all;

    opens com.example.maderaviva to javafx.fxml;
    exports com.example.maderaviva;
}