module cl.duoc.refugio {
    requires javafx.controls;
    requires javafx.fxml;

    opens cl.duoc.refugio.controller to javafx.fxml;
    opens cl.duoc.refugio.model to javafx.base;

    exports cl.duoc.refugio.app;
}