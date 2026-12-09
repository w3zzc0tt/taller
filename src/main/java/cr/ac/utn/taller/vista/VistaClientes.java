package cr.ac.utn.taller.vista;

import cr.ac.utn.taller.modelo.Carro;
import cr.ac.utn.taller.modelo.Cliente;
import cr.ac.utn.taller.modelo.Taller;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.function.Function;

public class VistaClientes extends VBox {

    private final Taller taller;

    // Controles de Cliente
    private final TextField txtCedula = new TextField();
    private final TextField txtNombre = new TextField();
    private final TextField txtTelefono = new TextField();
    private final TextField txtCorreo = new TextField();
    private final TableView<Cliente> tablaClientes = new TableView<>();

    // Controles de Vehículo (Carro)
    private final TextField txtPlaca = new TextField();
    private final TextField txtMarca = new TextField();
    private final TextField txtModelo = new TextField();
    private final TextField txtAnio = new TextField();
    private final ComboBox<Cliente> cbDueno = new ComboBox<>();
    private final TableView<Carro> tablaCarros = new TableView<>();
    private Carro carroSeleccionado;

    public VistaClientes(Taller taller) {
        super(12);
        this.taller = taller;
        setPadding(new Insets(16));

        configurarSeccionClientes();
        configurarSeccionCarros();

        getChildren().addAll(
                crearBloqueClientes(),
                new Separator(),
                crearBloqueCarros()
        );

        refrescarClientes();
        refrescarCarros();
    }

    private void configurarSeccionClientes() {
        txtCedula.setPromptText("Cédula (9 dígitos)");
        txtNombre.setPromptText("Nombre");
        txtTelefono.setPromptText("Teléfono");
        txtCorreo.setPromptText("correo@dominio.com");

        agregarColumnaCliente("Cédula", Cliente::getCedula);
        agregarColumnaCliente("Nombre", Cliente::getNombre);
        agregarColumnaCliente("Teléfono", Cliente::getTelefono);
        agregarColumnaCliente("Correo", Cliente::getCorreo);

        tablaClientes.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarCliente(actual));
    }

    private VBox crearBloqueClientes() {
        Button btnNuevoCliente = new Button("Nuevo");
        btnNuevoCliente.setOnAction(e -> {
            tablaClientes.getSelectionModel().clearSelection();
            mostrarCliente(null);
        });

        Button btnRegistrarCliente = new Button("Registrar");
        btnRegistrarCliente.setOnAction(e -> guardarCliente(true));

        Button btnModificarCliente = new Button("Modificar");
        btnModificarCliente.setOnAction(e -> guardarCliente(false));

        tablaClientes.setPrefHeight(170);

        VBox bloque = new VBox(8);
        bloque.getChildren().addAll(
                new Label("Clientes"),
                new HBox(10, txtCedula, txtNombre, txtTelefono, txtCorreo),
                new HBox(10, btnNuevoCliente, btnRegistrarCliente, btnModificarCliente),
                tablaClientes
        );
        return bloque;
    }

    private void configurarSeccionCarros() {
        txtPlaca.setPromptText("Placa (ej. ABC-123)");
        txtMarca.setPromptText("Marca");
        txtModelo.setPromptText("Modelo");
        txtAnio.setPromptText("Año");

        cbDueno.setPromptText("Dueño (Cliente)");
        cbDueno.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getCedula() + " - " + c.getNombre();
            }

            @Override
            public Cliente fromString(String s) {
                return null;
            }
        });

        agregarColumnaCarro("Placa", Carro::getPlaca);
        agregarColumnaCarro("Marca", Carro::getMarca);
        agregarColumnaCarro("Modelo", Carro::getModelo);
        agregarColumnaCarro("Año", c -> String.valueOf(c.getAnio()));
        agregarColumnaCarro("Dueño", c -> c.getDueno() == null
                ? "" : c.getDueno().getCedula() + " - " + c.getDueno().getNombre());

        tablaCarros.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarCarro(actual));
    }

    private VBox crearBloqueCarros() {
        Button btnNuevoCarro = new Button("Nuevo");
        btnNuevoCarro.setOnAction(e -> {
            tablaCarros.getSelectionModel().clearSelection();
            mostrarCarro(null);
        });

        Button btnRegistrarCarro = new Button("Registrar");
        btnRegistrarCarro.setOnAction(e -> guardarCarro(true));

        Button btnModificarCarro = new Button("Modificar");
        btnModificarCarro.setOnAction(e -> guardarCarro(false));

        tablaCarros.setPrefHeight(180);

        VBox bloque = new VBox(8);
        bloque.getChildren().addAll(
                new Label("Vehículos"),
                new HBox(10, txtPlaca, txtMarca, txtModelo, txtAnio, cbDueno),
                new HBox(10, btnNuevoCarro, btnRegistrarCarro, btnModificarCarro),
                tablaCarros
        );
        return bloque;
    }

    private void agregarColumnaCliente(String titulo, Function<Cliente, String> dato) {
        TableColumn<Cliente, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(c -> new SimpleStringProperty(dato.apply(c.getValue())));
        columna.setPrefWidth(210);
        tablaClientes.getColumns().add(columna);
    }

    private void agregarColumnaCarro(String titulo, Function<Carro, String> dato) {
        TableColumn<Carro, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(c -> new SimpleStringProperty(dato.apply(c.getValue())));
        columna.setPrefWidth(175);
        tablaCarros.getColumns().add(columna);
    }

    private void mostrarCliente(Cliente c) {
        txtCedula.setText(c == null ? "" : c.getCedula());
        txtNombre.setText(c == null ? "" : c.getNombre());
        txtTelefono.setText(c == null ? "" : c.getTelefono());
        txtCorreo.setText(c == null ? "" : c.getCorreo());
        txtCedula.setEditable(c == null);
    }

    private void mostrarCarro(Carro carro) {
        carroSeleccionado = carro;
        txtPlaca.setText(carro == null ? "" : carro.getPlaca());
        txtMarca.setText(carro == null ? "" : carro.getMarca());
        txtModelo.setText(carro == null ? "" : carro.getModelo());
        txtAnio.setText(carro == null ? "" : String.valueOf(carro.getAnio()));
        cbDueno.setValue(carro == null ? null : carro.getDueno());
    }

    private void guardarCliente(boolean esNuevo) {
        try {
            String cedula = txtCedula.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();
            String correo = txtCorreo.getText().trim();

            if (!cedula.matches("\\d{9}")) {
                throw new IllegalArgumentException("La cédula debe tener 9 dígitos.");
            }
            if (nombre.isEmpty()) {
                throw new IllegalArgumentException("El nombre es obligatorio.");
            }
            if (!correo.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")) {
                throw new IllegalArgumentException("Ingrese un correo válido.");
            }

            if (esNuevo) {
                taller.registrarCliente(new Cliente(cedula, nombre, telefono, correo));
            } else {
                taller.modificarCliente(cedula, nombre, telefono, correo);
            }

            refrescarClientes();
            refrescarCarros();
            tablaClientes.getSelectionModel().clearSelection();
            mostrarCliente(null);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void guardarCarro(boolean esNuevo) {
        try {
            String placa = txtPlaca.getText().trim().toUpperCase();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            String anioTexto = txtAnio.getText().trim();
            Cliente dueno = cbDueno.getValue();

            if (placa.isEmpty()) {
                throw new IllegalArgumentException("La placa es obligatoria.");
            }
            if (marca.isEmpty()) {
                throw new IllegalArgumentException("La marca es obligatoria.");
            }
            if (modelo.isEmpty()) {
                throw new IllegalArgumentException("El modelo es obligatorio.");
            }
            if (dueno == null) {
                throw new IllegalArgumentException("Debe seleccionar un dueño.");
            }

            int anio;
            try {
                anio = Integer.parseInt(anioTexto);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Ingrese un año válido.");
            }
            if (anio <= 0) {
                throw new IllegalArgumentException("El año debe ser mayor que 0.");
            }

            if (esNuevo) {
                taller.registrarCarro(new Carro(placa, marca, modelo, anio, dueno));
            } else {
                if (carroSeleccionado == null) {
                    throw new IllegalArgumentException("Seleccione un vehículo para modificar.");
                }
                taller.modificarCarro(carroSeleccionado, placa, marca, modelo, anio, dueno);
            }

            refrescarCarros();
            tablaCarros.getSelectionModel().clearSelection();
            mostrarCarro(null);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void refrescarClientes() {
        var clientes = FXCollections.observableArrayList(taller.getClientes());
        tablaClientes.setItems(clientes);
        tablaClientes.refresh();
        cbDueno.setItems(clientes);
    }

    private void refrescarCarros() {
        tablaCarros.setItems(FXCollections.observableArrayList(taller.getCarros()));
        tablaCarros.refresh();
    }

    private void error(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}