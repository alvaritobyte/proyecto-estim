module cl.duoc.estim {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires javafx.web;
    requires java.sql;
    requires jdk.httpserver;
    requires java.desktop;
    opens cl.duoc.estim to javafx.fxml;
    opens cl.duoc.estim.controller to javafx.fxml;
    opens cl.duoc.estim.model to javafx.base, javafx.fxml;

    exports cl.duoc.estim;
}