module cr.ac.utn.taller {
    requires javafx.controls;
    requires javafx.fxml;


    opens cr.ac.utn.taller to javafx.fxml;
    exports cr.ac.utn.taller;
}