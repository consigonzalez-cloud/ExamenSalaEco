module org.example.examentrasversal {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires javafx.graphics;

    opens cl.duoc.salaeco to javafx.fxml;
    opens cl.duoc.salaeco.controller to javafx.fxml;
    exports cl.duoc.salaeco;
}