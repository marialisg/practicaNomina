module com.example.demo1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;
    requires java.desktop;
    requires jasperreports;
    requires java.naming;
    requires java.xml;

    opens com.example.demo1.Controllers to javafx.fxml;
    opens com.example.demo1.app         to javafx.fxml, javafx.graphics;

    exports com.example.demo1.app;
}
