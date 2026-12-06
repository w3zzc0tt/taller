package cr.ac.utn.taller.vista;

import cr.ac.utn.taller.modelo.*;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.text.NumberFormat;
import java.util.*;
import java.util.regex.Pattern;

public class TallerApp extends Application {

    // Validaciones con expresiones regulares antes de enviar al modelo
    private static final Pattern REGEX_CEDULA = Pattern.compile("^\\d{9}$");
    private static final Pattern REGEX_PLACA = Pattern.compile("^[A-Z]{2,3}-?\\d{3,4}$|^[A-Z0-9]{6,7}$");
    private static final Pattern REGEX_CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CR"));

    private BorderPane rootLayout;
    private Orden ordenActual;
    private Carro carroActual;
    private ObservableList<LineaOrden> lineasObs;
    private ObservableList<Repuesto> repuestosObs;

    // Controles de la vista de órdenes
    private TextField txtConsecutivo;
    private TextField txtKilometraje;
    private TextField txtProblema;
    private TextField txtCedula;
    private TextField txtPlaca;
    private TextField txtCorreo;
    private ComboBox<EstadoOrden> cbEstado;
    private ComboBox<Repuesto> cbRepuesto;
    private TextField txtCantidad;
    private TableView<LineaOrden> tablaLineas;
    private Label lblStockInfo;
    private Label lblSubtotal;
    private Label lblIva;
    private Label lblTotal;

    @Override
    public void start(Stage stage) {
        repuestosObs = FXCollections.observableArrayList(
                new Repuesto("REP-01", "Filtro de aceite", 8500.0, 15),
                new Repuesto("REP-02", "Pastillas de freno delanteras", 24000.0, 8),
                new Repuesto("REP-03", "Bujías de iridio (set)", 19500.0, 12),
                new Repuesto("REP-04", "Aceite sintético 5W-30 (1L)", 11200.0, 20)
        );

        carroActual = new Carro("ABC-123", "Toyota", "Corolla", 2019, null);

        List<LineaOrden> listaInicial = new ArrayList<>();
        ordenActual = new Orden(
                "ORD-001",
                new Date(),
                "62400",
                "Cambio de aceite, filtro y revisión de frenos",
                EstadoOrden.RECIBIDA,
                listaInicial,
                carroActual
        );
        lineasObs = FXCollections.observableArrayList(listaInicial);

        rootLayout = new BorderPane();
        rootLayout.setTop(crearMenuBar());
        rootLayout.setCenter(crearVistaOrdenes());

        actualizarTotales();

        Scene scene = new Scene(rootLayout, 1020, 670);
        stage.setTitle("Gestión de Taller - Órdenes");
        stage.setScene(scene);
        stage.show();
    }

    private MenuBar crearMenuBar() {
        Menu menuNavegacion = new Menu("Vistas");

        MenuItem itemClientesVehiculos = new MenuItem("Clientes y Vehículos");
        MenuItem itemOrdenes = new MenuItem("Órdenes");
        MenuItem itemMecanicosCuadrillas = new MenuItem("Mecánicos y Cuadrillas");
        MenuItem itemConsultas = new MenuItem("Consultas");

        itemClientesVehiculos.setOnAction(e ->
                rootLayout.setCenter(crearVistaPlaceholder("Clientes y Vehículos")));
        itemOrdenes.setOnAction(e -> {
            rootLayout.setCenter(crearVistaOrdenes());
            refrescarStockLabel();
            actualizarTotales();
        });
        itemMecanicosCuadrillas.setOnAction(e ->
                rootLayout.setCenter(crearVistaPlaceholder("Mecánicos y Cuadrillas")));
        itemConsultas.setOnAction(e ->
                rootLayout.setCenter(crearVistaPlaceholder("Consultas")));

        menuNavegacion.getItems().addAll(
                itemClientesVehiculos,
                itemOrdenes,
                itemMecanicosCuadrillas,
                itemConsultas
        );

        MenuBar menuBar = new MenuBar();
        menuBar.getMenus().add(menuNavegacion);
        return menuBar;
    }

    private VBox crearVistaOrdenes() {
        VBox contenedor = new VBox(12);
        contenedor.setPadding(new Insets(16));

        Label titulo = new Label("Gestión de Órdenes de Servicio");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // --- Datos de la orden, vehículo/cliente y validación ---
        GridPane gridDatos = new GridPane();
        gridDatos.setHgap(10);
        gridDatos.setVgap(8);

        txtConsecutivo = new TextField(ordenActual.getnConsecutivo());
        txtKilometraje = new TextField(ordenActual.getKilometraje());
        txtProblema = new TextField(ordenActual.getProblema());

        cbEstado = new ComboBox<>(FXCollections.observableArrayList(EstadoOrden.values()));
        cbEstado.setValue(ordenActual.getEstado());

        txtCedula = new TextField();
        txtCedula.setPromptText("9 dígitos (ej: 207890456)");

        txtPlaca = new TextField(carroActual != null ? carroActual.getPlaca() : "");
        txtPlaca.setPromptText("Ej: ABC-123 o ABC123");

        txtCorreo = new TextField();
        txtCorreo.setPromptText("correo@dominio.com");

        Button btnGuardarOrden = new Button("Guardar Datos y Estado");
        btnGuardarOrden.setOnAction(e -> guardarDatosOrden());

        Button btnCancelarOrden = new Button("Cancelar Orden");
        btnCancelarOrden.setOnAction(e -> cancelarOrdenActual());

        gridDatos.add(new Label("Consecutivo:"), 0, 0);
        gridDatos.add(txtConsecutivo, 1, 0);
        gridDatos.add(new Label("Kilometraje:"), 2, 0);
        gridDatos.add(txtKilometraje, 3, 0);

        gridDatos.add(new Label("Problema:"), 0, 1);
        gridDatos.add(txtProblema, 1, 1);
        gridDatos.add(new Label("Estado:"), 2, 1);
        gridDatos.add(cbEstado, 3, 1);

        gridDatos.add(new Label("Cédula cliente:"), 0, 2);
        gridDatos.add(txtCedula, 1, 2);
        gridDatos.add(new Label("Placa vehículo:"), 2, 2);
        gridDatos.add(txtPlaca, 3, 2);

        gridDatos.add(new Label("Correo cliente:"), 0, 3);
        gridDatos.add(txtCorreo, 1, 3);

        HBox accionesOrden = new HBox(10, btnGuardarOrden, btnCancelarOrden);
        gridDatos.add(accionesOrden, 2, 3, 2, 1);

        // --- Agregar / quitar líneas de repuesto ---
        HBox barraLineas = new HBox(10);
        cbRepuesto = new ComboBox<>(repuestosObs);
        cbRepuesto.setPromptText("Seleccione un repuesto");
        configurarComboRepuestos(cbRepuesto);
        cbRepuesto.setOnAction(e -> refrescarStockLabel());

        txtCantidad = new TextField();
        txtCantidad.setPromptText("Cant.");
        txtCantidad.setPrefWidth(80);

        lblStockInfo = new Label("Stock: -");

        Button btnAgregarLinea = new Button("Agregar Línea");
        btnAgregarLinea.setOnAction(e -> agregarLineaDesdeVista());

        Button btnQuitarLinea = new Button("Quitar Línea Seleccionada");
        btnQuitarLinea.setOnAction(e -> quitarLineaSeleccionada());

        barraLineas.getChildren().addAll(
                new Label("Repuesto:"),
                cbRepuesto,
                lblStockInfo,
                new Label("Cant.:"),
                txtCantidad,
                btnAgregarLinea,
                btnQuitarLinea
        );

        // --- Tabla de líneas ---
        tablaLineas = new TableView<>(lineasObs);
        tablaLineas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tablaLineas, Priority.ALWAYS);

        TableColumn<LineaOrden, String> colDescripcion = new TableColumn<>("Descripción");
        colDescripcion.setCellValueFactory(cell -> {
            LineaOrden linea = cell.getValue();
            String desc = linea.getDescripcion();
            if (linea instanceof LineaRepuesto lr && lr.getRepuesto() != null) {
                return new SimpleStringProperty(lr.getRepuesto().getCodigo() + " - " + desc);
            }
            return new SimpleStringProperty(desc != null ? desc : "");
        });

        TableColumn<LineaOrden, String> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(cell -> {
            if (cell.getValue() instanceof LineaRepuesto lr) {
                return new SimpleStringProperty(String.valueOf(lr.getCantUnidad()));
            }
            return new SimpleStringProperty("1");
        });

        TableColumn<LineaOrden, String> colPrecioUnit = new TableColumn<>("Precio Unit.");
        colPrecioUnit.setCellValueFactory(cell -> {
            if (cell.getValue() instanceof LineaRepuesto lr) {
                return new SimpleStringProperty(moneda.format(lr.getPrecioUnidad()));
            }
            return new SimpleStringProperty(moneda.format(0));
        });

        TableColumn<LineaOrden, String> colSubtotal = new TableColumn<>("Subtotal Línea");
        colSubtotal.setCellValueFactory(cell ->
                new SimpleStringProperty(moneda.format(cell.getValue().calcularSubTotal())));

        tablaLineas.getColumns().addAll(colDescripcion, colCantidad, colPrecioUnit, colSubtotal);

        // --- Totales actualizados ---
        lblSubtotal = new Label();
        lblIva = new Label();
        lblTotal = new Label();
        lblTotal.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        HBox panelTotales = new HBox(24, lblSubtotal, lblIva, lblTotal);

        contenedor.getChildren().addAll(
                titulo,
                gridDatos,
                barraLineas,
                tablaLineas,
                panelTotales
        );
        return contenedor;
    }

    private void configurarComboRepuestos(ComboBox<Repuesto> combo) {
        combo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Repuesto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getCodigo() + " - " + item.getDescripcion()
                            + " (" + moneda.format(item.getPrecioUnitario()) + ")");
                }
            }
        });
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Repuesto item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.getCodigo() + " - " + item.getDescripcion());
                }
            }
        });
    }

    private void guardarDatosOrden() {
        String cedula = txtCedula.getText().trim();
        String placa = txtPlaca.getText().trim().toUpperCase();
        String correo = txtCorreo.getText().trim();

        if (!REGEX_CEDULA.matcher(cedula).matches()) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validación",
                    "La cédula debe tener exactamente 9 dígitos numéricos.");
            return;
        }
        if (!REGEX_PLACA.matcher(placa).matches()) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validación",
                    "La placa no cumple con el formato esperado (ej: ABC-123 o ABC123).");
            return;
        }
        if (!REGEX_CORREO.matcher(correo).matches()) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validación",
                    "Ingrese un correo electrónico válido.");
            return;
        }

        try {
            ordenActual.setnConsecutivo(txtConsecutivo.getText().trim());
            ordenActual.setKilometraje(txtKilometraje.getText().trim());
            ordenActual.setProblema(txtProblema.getText().trim());

            if (ordenActual.getCarro() != null) {
                ordenActual.getCarro().setPlaca(placa);
            }

            EstadoOrden estadoSeleccionado = cbEstado.getValue();
            if (estadoSeleccionado != null && estadoSeleccionado != ordenActual.getEstado()) {
                ordenActual.cambiarEstado(estadoSeleccionado);
            }

            actualizarTotales();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Confirmación",
                    "Los datos y el estado de la orden se guardaron correctamente.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            cbEstado.setValue(ordenActual.getEstado());
            mostrarAlerta(Alert.AlertType.ERROR, "Error en la orden", ex.getMessage());
        }
    }

    private void cancelarOrdenActual() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar cancelación");
        confirmacion.setHeaderText("¿Desea cancelar la orden " + ordenActual.getnConsecutivo() + "?");
        confirmacion.setContentText("Se devolverán las existencias de las líneas de repuesto si aplica.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                ordenActual.cancelar();
                cbEstado.setValue(ordenActual.getEstado());
                refrescarStockLabel();
                tablaLineas.refresh();
                actualizarTotales();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Orden cancelada",
                        "La orden fue marcada como CANCELADA.");
            } catch (IllegalStateException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se puede cancelar", ex.getMessage());
            }
        }
    }

    private void agregarLineaDesdeVista() {
        Repuesto repuestoSel = cbRepuesto.getValue();
        String cantTexto = txtCantidad.getText().trim();

        if (repuestoSel == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Dato faltante",
                    "Seleccione un repuesto en el ComboBox.");
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantTexto);
            if (cantidad <= 0) {
                mostrarAlerta(Alert.AlertType.ERROR, "Cantidad inválida",
                        "La cantidad debe ser mayor que cero.");
                return;
            }
        } catch (NumberFormatException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Cantidad inválida",
                    "Ingrese un número entero válido para la cantidad.");
            return;
        }

        try {
            LineaRepuesto nuevaLinea = new LineaRepuesto(
                    repuestoSel.getDescripcion(),
                    repuestoSel,
                    cantidad,
                    repuestoSel.getPrecioUnitario()
            );
            ordenActual.agregarLinea(nuevaLinea);
            lineasObs.add(nuevaLinea);
            txtCantidad.clear();
            refrescarStockLabel();
            actualizarTotales();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Línea agregada",
                    "Repuesto agregado y existencias actualizadas.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al agregar línea", ex.getMessage());
        }
    }

    private void quitarLineaSeleccionada() {
        LineaOrden seleccionada = tablaLineas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin selección",
                    "Seleccione una línea en la tabla para quitarla.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Quitar la línea seleccionada de la orden?");
        confirmacion.setContentText("Línea: " + seleccionada.getDescripcion()
                + " | Subtotal: " + moneda.format(seleccionada.calcularSubTotal()));

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                ordenActual.quitarLinea(seleccionada);
                lineasObs.remove(seleccionada);
                refrescarStockLabel();
                actualizarTotales();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Línea eliminada",
                        "La línea fue eliminada de la orden.");
            } catch (IllegalStateException | IllegalArgumentException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al quitar línea", ex.getMessage());
            }
        }
    }

    private void refrescarStockLabel() {
        Repuesto sel = cbRepuesto.getValue();
        if (sel != null) {
            lblStockInfo.setText("Stock: " + sel.getExistencias());
        } else {
            lblStockInfo.setText("Stock: -");
        }
    }

    private void actualizarTotales() {
        try {
            lblSubtotal.setText("Subtotal: " + moneda.format(ordenActual.calcularSubtotal()));
            lblIva.setText("IVA (13%): " + moneda.format(ordenActual.calcularIVA()));
            lblTotal.setText("Total: " + moneda.format(ordenActual.calcularTotal()));
        } catch (IllegalStateException ex) {
            lblSubtotal.setText("Subtotal: " + moneda.format(0));
            lblIva.setText("IVA (13%): " + moneda.format(0));
            lblTotal.setText("Total: " + moneda.format(0));
        }
    }

    private VBox crearVistaPlaceholder(String nombreVista) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(20));
        Label lbl = new Label("Vista: " + nombreVista);
        lbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        box.getChildren().addAll(lbl, new Label("Navegación activa desde la barra de menús."));
        return box;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
