package cr.ac.utn.taller.vista;

import cr.ac.utn.taller.modelo.Cliente;
import cr.ac.utn.taller.modelo.Taller;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.function.Function;

public class VistaClientes extends VBox {

    private final Taller taller;
    private final TextField txtCedula = new TextField();
    private final TextField txtNombre = new TextField();
    private final TextField txtTelefono = new TextField();
    private final TextField txtCorreo = new TextField();
    private final TableView<Cliente> tabla = new TableView<>();

    public VistaClientes(Taller taller) {
        super(10);
        this.taller = taller;
        setPadding(new Insets(16));

        txtCedula.setPromptText("Cédula (9 dígitos)");
        txtNombre.setPromptText("Nombre");
        txtTelefono.setPromptText("Teléfono");
        txtCorreo.setPromptText("correo@dominio.com");

        agregarColumna("Cédula", Cliente::getCedula);
        agregarColumna("Nombre", Cliente::getNombre);
        agregarColumna("Teléfono", Cliente::getTelefono);
        agregarColumna("Correo", Cliente::getCorreo);
        tabla.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrar(actual));

        Button btnNuevo = new Button("Nuevo");
        btnNuevo.setOnAction(e -> {
            tabla.getSelectionModel().clearSelection();
            mostrar(null);
        });
        Button btnRegistrar = new Button("Registrar");
        btnRegistrar.setOnAction(e -> guardar(true));
        Button btnModificar = new Button("Modificar");
        btnModificar.setOnAction(e -> guardar(false));

        getChildren().addAll(
                new Label("Clientes"),
                new HBox(10, txtCedula, txtNombre, txtTelefono, txtCorreo),
                new HBox(10, btnNuevo, btnRegistrar, btnModificar),
                tabla);
        refrescar();
    }

    private void agregarColumna(String titulo, Function<Cliente, String> dato) {
        TableColumn<Cliente, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(c -> new SimpleStringProperty(dato.apply(c.getValue())));
        columna.setPrefWidth(220);
        tabla.getColumns().add(columna);
    }

    private void mostrar(Cliente c) {
        txtCedula.setText(c == null ? "" : c.getCedula());
        txtNombre.setText(c == null ? "" : c.getNombre());
        txtTelefono.setText(c == null ? "" : c.getTelefono());
        txtCorreo.setText(c == null ? "" : c.getCorreo());
        // La cédula identifica al cliente: no se cambia al modificar
        txtCedula.setEditable(c == null);
    }

    private void guardar(boolean esNuevo) {
        String cedula = txtCedula.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();

        if (!cedula.matches("\\d{9}")) {
            error("La cédula debe tener 9 dígitos.");
            return;
        }
        if (nombre.isEmpty()) {
            error("El nombre es obligatorio.");
            return;
        }
        if (!correo.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
            error("Ingrese un correo válido.");
            return;
        }

        try {
            if (esNuevo) {
                taller.registrarCliente(new Cliente(cedula, nombre, telefono, correo));
            } else {
                taller.modificarCliente(cedula, nombre, telefono, correo);
            }
            refrescar();
            tabla.getSelectionModel().clearSelection();
            mostrar(null);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void refrescar() {
        tabla.setItems(FXCollections.observableArrayList(taller.getClientes()));
        tabla.refresh();
    }

    private void error(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}