module com.example.proyectofinal {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.example.proyectofinal to javafx.fxml;
    exports com.example.proyectofinal;
}
