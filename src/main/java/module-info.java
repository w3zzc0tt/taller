module cr.ac.utn.taller {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.junit.jupiter.api;

    opens cr.ac.utn.taller.modelo to javafx.fxml, org.junit.platform.commons;
    exports cr.ac.utn.taller.modelo;

    opens cr.ac.utn.taller.vista to javafx.graphics, javafx.fxml;
    exports cr.ac.utn.taller.vista;
}