package cr.ac.utn.taller.vista;

import cr.ac.utn.taller.modelo.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class VistaConsultas extends VBox {

    private final Taller taller;
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CR"));
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    // 5.a Órdenes por estado
    private final ComboBox<EstadoOrden> cbEstado = new ComboBox<>();
    private final TableView<Orden> tablaOrdenesEstado = new TableView<>();

    // 5.b Historial de vehículo por placa
    private final TextField txtPlacaHistorial = new TextField();
    private final Label lblDuenoActual = new Label("Dueño actual: -");
    private final TableView<Orden> tablaHistorialPlaca = new TableView<>();

    // 5.c Horas reales trabajadas por cada mecánico
    private final TableView<Mecanico> tablaHorasMecanicos = new TableView<>();

    // 5.d Repuestos con menos de 5 unidades en existencia
    private final TableView<Repuesto> tablaRepuestosBajos = new TableView<>();

    public VistaConsultas(Taller taller) {
        super(12);
        this.taller = taller;
        setPadding(new Insets(16));

        Label titulo = new Label("Consultas y Reportes del Taller");
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        Tab tabEstado = new Tab("Órdenes por Estado", crearTabOrdenesPorEstado());
        Tab tabHistorial = new Tab("Historial por Placa", crearTabHistorialPlaca());
        Tab tabHoras = new Tab("Horas por Mecánico", crearTabHorasMecanicos());
        Tab tabStockBajo = new Tab("Repuestos por Agotarse (< 5)", crearTabRepuestosBajos());

        tabs.getTabs().addAll(tabEstado, tabHistorial, tabHoras, tabStockBajo);

        getChildren().addAll(titulo, tabs);

        cargarDatosIniciales();
    }

    // --- 5.a Órdenes filtradas por estado ---
    private VBox crearTabOrdenesPorEstado() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        cbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cbEstado.setPromptText("Seleccione un estado");
        cbEstado.setOnAction(e -> filtrarPorEstado());

        Button btnRefrescar = new Button("Actualizar");
        btnRefrescar.setOnAction(e -> filtrarPorEstado());

        configurarTablaOrdenes(tablaOrdenesEstado, true);
        VBox.setVgrow(tablaOrdenesEstado, Priority.ALWAYS);

        box.getChildren().addAll(
                new HBox(10, new Label("Estado:"), cbEstado, btnRefrescar),
                tablaOrdenesEstado
        );
        return box;
    }

    private void filtrarPorEstado() {
        try {
            EstadoOrden estado = cbEstado.getValue();
            if (estado == null) {
                tablaOrdenesEstado.setItems(FXCollections.observableArrayList());
                return;
            }
            List<Orden> filtradas = taller.filtrarOrdenesPorEstado(estado);
            tablaOrdenesEstado.setItems(FXCollections.observableArrayList(filtradas));
            tablaOrdenesEstado.refresh();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    // --- 5.b Historial de un vehículo por placa (conserva historial tras traspaso) ---
    private VBox crearTabHistorialPlaca() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        txtPlacaHistorial.setPromptText("Ej. FGH-678");
        txtPlacaHistorial.setPrefWidth(150);

        Button btnBuscarPlaca = new Button("Consultar Historial");
        btnBuscarPlaca.setOnAction(e -> consultarHistorialPorPlaca());

        configurarTablaOrdenes(tablaHistorialPlaca, false);
        VBox.setVgrow(tablaHistorialPlaca, Priority.ALWAYS);

        box.getChildren().addAll(
                new HBox(10, new Label("Placa del vehículo:"), txtPlacaHistorial, btnBuscarPlaca, lblDuenoActual),
                tablaHistorialPlaca
        );
        return box;
    }

    private void consultarHistorialPorPlaca() {
        try {
            String placa = txtPlacaHistorial.getText().trim().toUpperCase();
            if (placa.isEmpty()) {
                throw new IllegalArgumentException("Ingrese una placa para consultar.");
            }
            if (!placa.matches("[A-Z0-9-]{3,10}")) {
                throw new IllegalArgumentException("Formato de placa inválido (ej. ABC-123).");
            }

            Carro carro = taller.buscarCarro(placa);
            if (carro == null) {
                lblDuenoActual.setText("Dueño actual: No encontrado");
                tablaHistorialPlaca.setItems(FXCollections.observableArrayList());
                throw new IllegalArgumentException("No existe ningún vehículo registrado con la placa " + placa + ".");
            }

            String dueno = (carro.getDueno() != null)
                    ? carro.getDueno().getNombre() + " (" + carro.getDueno().getCedula() + ")"
                    : "Sin dueño";
            lblDuenoActual.setText("Dueño actual: " + dueno + " | " + carro.getMarca() + " " + carro.getModelo());

            List<Orden> historial = taller.consultarHistorialCarro(placa);
            tablaHistorialPlaca.setItems(FXCollections.observableArrayList(historial));
            tablaHistorialPlaca.refresh();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    // --- 5.c Total de horas reales trabajadas por cada mecánico ---
    private VBox crearTabHorasMecanicos() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        Button btnActualizar = new Button("Actualizar Horas");
        btnActualizar.setOnAction(e -> refrescarHorasMecanicos());

        TableColumn<Mecanico, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));

        TableColumn<Mecanico, String> colNombre = new TableColumn<>("Mecánico");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));

        TableColumn<Mecanico, String> colEspecialidad = new TableColumn<>("Especialidad");
        colEspecialidad.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEspecialidad() != null ? c.getValue().getEspecialidad().toString() : ""
        ));

        TableColumn<Mecanico, String> colHoras = new TableColumn<>("Total Horas Reales");
        colHoras.setCellValueFactory(c -> {
            double horas = taller.calcularHorasRealesMecanico(c.getValue());
            return new SimpleStringProperty(String.format("%.2f h", horas));
        });

        TableColumn<Mecanico, String> colTotalGenerado = new TableColumn<>("Total Generado");
        colTotalGenerado.setCellValueFactory(c -> {
            double horas = taller.calcularHorasRealesMecanico(c.getValue());
            double totalGenerado = horas * c.getValue().getCostoXHora();
            return new SimpleStringProperty(moneda.format(totalGenerado));
        });

        tablaHorasMecanicos.getColumns().addAll(colCodigo, colNombre, colEspecialidad, colHoras, colTotalGenerado);
        tablaHorasMecanicos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tablaHorasMecanicos, Priority.ALWAYS);

        box.getChildren().addAll(new HBox(10, btnActualizar), tablaHorasMecanicos);
        return box;
    }

    private void refrescarHorasMecanicos() {
        tablaHorasMecanicos.setItems(FXCollections.observableArrayList(taller.getMecanicos()));
        tablaHorasMecanicos.refresh();
    }

    // --- 5.d Repuestos con menos de 5 unidades en existencia ---
    private VBox crearTabRepuestosBajos() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));

        Button btnActualizar = new Button("Actualizar Inventario Crítico");
        btnActualizar.setOnAction(e -> refrescarRepuestosBajos());

        TableColumn<Repuesto, String> colCodigo = new TableColumn<>("Código");
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));

        TableColumn<Repuesto, String> colDesc = new TableColumn<>("Descripción");
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));

        TableColumn<Repuesto, String> colPrecio = new TableColumn<>("Precio Unitario");
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(moneda.format(c.getValue().getPrecioUnitario())));

        TableColumn<Repuesto, String> colStock = new TableColumn<>("Existencias (< 5)");
        colStock.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getExistencias())));

        tablaRepuestosBajos.getColumns().addAll(colCodigo, colDesc, colPrecio, colStock);
        tablaRepuestosBajos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tablaRepuestosBajos, Priority.ALWAYS);

        box.getChildren().addAll(new HBox(10, btnActualizar), tablaRepuestosBajos);
        return box;
    }

    private void refrescarRepuestosBajos() {
        tablaRepuestosBajos.setItems(FXCollections.observableArrayList(taller.obtenerRepuestosPorAgotarse()));
        tablaRepuestosBajos.refresh();
    }

    private void configurarTablaOrdenes(TableView<Orden> tabla, boolean esPorEstado) {
        TableColumn<Orden, String> colConsecutivo = new TableColumn<>("Consecutivo");
        colConsecutivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getnConsecutivo()));

        TableColumn<Orden, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFecha() != null ? formatoFecha.format(c.getValue().getFecha()) : ""
        ));

        TableColumn<Orden, String> colPlaca = new TableColumn<>("Placa");
        colPlaca.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCarro() != null ? c.getValue().getCarro().getPlaca() : ""
        ));

        TableColumn<Orden, String> colDueno = new TableColumn<>(esPorEstado ? "Dueño Actual" : "Dueño");
        colDueno.setCellValueFactory(c -> {
            Orden orden = c.getValue();
            Cliente duenoMostrar = esPorEstado
                    ? (orden.getCarro() != null ? orden.getCarro().getDueno() : null)
                    : orden.getDueno();
            return new SimpleStringProperty(duenoMostrar != null ? duenoMostrar.getNombre() : "");
        });

        TableColumn<Orden, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEstado() != null ? c.getValue().getEstado().toString() : ""
        ));

        TableColumn<Orden, String> colProblema = new TableColumn<>("Problema");
        colProblema.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProblema()));

        TableColumn<Orden, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(moneda.format(c.getValue().calcularTotal())));

        tabla.getColumns().addAll(colConsecutivo, colFecha, colPlaca, colDueno, colEstado, colProblema, colTotal);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void cargarDatosIniciales() {
        cbEstado.setValue(EstadoOrden.RECIBIDA);
        filtrarPorEstado();
        refrescarHorasMecanicos();
        refrescarRepuestosBajos();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Consulta");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}