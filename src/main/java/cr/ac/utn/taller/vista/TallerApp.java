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
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.util.*;

public class TallerApp extends Application {

    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CR"));

    private BorderPane rootLayout;
    private Taller taller;
    private Orden ordenActual;
    private boolean modoNuevaOrden = false;

    private ComboBox<Cliente> cbCliente;
    private ComboBox<Orden> cbOrden;
    private ComboBox<Carro> cbCarro;
    private TextField txtDescManoObra;
    private TextField txtHoras;
    private ComboBox<Cuadrilla> cbCuadrilla;
    private ComboBox<Mecanico> cbMecanico;
    private TextField txtDescServicio;
    private TextField txtProveedor;
    private TextField txtCosto;
    private ObservableList<LineaOrden> lineasObs;
    private ObservableList<Repuesto> repuestosObs;

    // Controles de la vista de órdenes
    private TextField txtConsecutivo;
    private TextField txtKilometraje;
    private TextField txtProblema;
    private ComboBox<EstadoOrden> cbEstado;
    private ComboBox<Repuesto> cbRepuesto;
    private TextField txtCantidad;
    private TableView<LineaOrden> tablaLineas;
    private Label lblStockInfo;
    private Label lblSubtotal;
    private Label lblIva;
    private Label lblTotal;
    private Button btnCrearOrden;

    @Override
    public void start(Stage stage) {
        taller = DatosPrueba.crearTaller();
        repuestosObs = FXCollections.observableArrayList(taller.getStockRepuestos());
        lineasObs = FXCollections.observableArrayList();

        rootLayout = new BorderPane();
        rootLayout.setTop(crearMenuBar());
        rootLayout.setCenter(crearVistaOrdenes());

        Scene scene = new Scene(rootLayout, 1020, 720);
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
                rootLayout.setCenter(new VistaClientes(taller)));
        itemOrdenes.setOnAction(e ->
                rootLayout.setCenter(crearVistaOrdenes()));
        itemMecanicosCuadrillas.setOnAction(e ->
                rootLayout.setCenter(new VistaMecanicosCuadrillas(taller)));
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

        GridPane gridDatos = new GridPane();
        gridDatos.setHgap(10);
        gridDatos.setVgap(8);

        cbCliente = new ComboBox<>(FXCollections.observableArrayList(taller.getClientes()));
        cbCliente.setPromptText("Seleccione un cliente");
        cbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return c == null ? "" : c.getCedula() + " - " + c.getNombre();
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });
        cbCliente.setOnAction(e -> {
            cargarCarrosDelCliente();
            cargarOrdenesDelCliente();
        });

        cbOrden = new ComboBox<>();
        cbOrden.setPromptText("Seleccione una orden");
        cbOrden.setPlaceholder(new Label("Este cliente no tiene órdenes"));
        cbOrden.setConverter(new StringConverter<>() {
            @Override
            public String toString(Orden o) {
                if (o == null) {
                    return "";
                }
                String placa = (o.getCarro() != null) ? o.getCarro().getPlaca() : "Sin placa";
                return o.getnConsecutivo() + " - " + placa;
            }

            @Override
            public Orden fromString(String texto) {
                return null;
            }
        });
        cbOrden.setOnAction(e -> {
            if (cbOrden.getValue() != null) {
                modoNuevaOrden = false;
                mostrarOrden(cbOrden.getValue());
            }
        });

        txtConsecutivo = new TextField();
        txtConsecutivo.setEditable(false);
        txtConsecutivo.setPromptText("Automático");

        cbCarro = new ComboBox<>();
        cbCarro.setPromptText("Seleccione un vehículo del cliente");
        cbCarro.setConverter(new StringConverter<>() {
            @Override
            public String toString(Carro c) {
                if (c == null) {
                    return "";
                }
                return c.getPlaca() + " - " + c.getMarca() + " " + c.getModelo();
            }

            @Override
            public Carro fromString(String texto) {
                return null;
            }
        });

        txtKilometraje = new TextField();
        txtProblema = new TextField();
        cbEstado = new ComboBox<>(FXCollections.observableArrayList(EstadoOrden.values()));

        Button btnNuevaOrden = new Button("Nueva Orden");
        btnNuevaOrden.setOnAction(e -> prepararNuevaOrden());

        btnCrearOrden = new Button("Crear Orden");
        btnCrearOrden.setOnAction(e -> crearOrdenNueva());

        Button btnGuardarOrden = new Button("Guardar Cambios");
        btnGuardarOrden.setOnAction(e -> guardarDatosOrden());

        Button btnCancelarOrden = new Button("Cancelar Orden");
        btnCancelarOrden.setOnAction(e -> cancelarOrdenActual());

        gridDatos.add(new Label("Cliente:"), 0, 0);
        gridDatos.add(cbCliente, 1, 0);
        gridDatos.add(new Label("Orden:"), 2, 0);
        gridDatos.add(cbOrden, 3, 0);

        gridDatos.add(new Label("Consecutivo:"), 0, 1);
        gridDatos.add(txtConsecutivo, 1, 1);
        gridDatos.add(new Label("Vehículo:"), 2, 1);
        gridDatos.add(cbCarro, 3, 1);

        gridDatos.add(new Label("Kilometraje:"), 0, 2);
        gridDatos.add(txtKilometraje, 1, 2);
        gridDatos.add(new Label("Estado:"), 2, 2);
        gridDatos.add(cbEstado, 3, 2);

        gridDatos.add(new Label("Problema:"), 0, 3);
        gridDatos.add(txtProblema, 1, 3);
        gridDatos.add(new HBox(8, btnNuevaOrden, btnCrearOrden, btnGuardarOrden, btnCancelarOrden), 2, 3, 2, 1);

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
                btnAgregarLinea
        );

        txtDescManoObra = new TextField();
        txtDescManoObra.setPromptText("Descripción del trabajo");
        txtDescManoObra.setPrefWidth(280);
        txtHoras = new TextField();
        txtHoras.setPromptText("Horas");
        txtHoras.setPrefWidth(80);
        txtDescManoObra.setPrefWidth(200);

        cbCuadrilla = new ComboBox<>(FXCollections.observableArrayList(taller.getCuadrillas()));
        cbCuadrilla.setPromptText("Cuadrilla");
        cbCuadrilla.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cuadrilla c) {
                return c == null ? "" : "Cuadrilla " + c.getNumero();
            }

            @Override
            public Cuadrilla fromString(String texto) {
                return null;
            }
        });
        cbMecanico = new ComboBox<>();
        cbMecanico.setPromptText("Mecánico");
        cbMecanico.setPlaceholder(new Label("Seleccione una cuadrilla con mecánicos"));
        cbMecanico.setConverter(new StringConverter<>() {
            @Override
            public String toString(Mecanico m) {
                return m == null ? "" : m.getCodigo() + " - " + m.getNombre();
            }

            @Override
            public Mecanico fromString(String texto) {
                return null;
            }
        });
        // Solo se ofrecen los mecánicos de la cuadrilla elegida
        cbCuadrilla.setOnAction(e -> {
            Cuadrilla elegida = cbCuadrilla.getValue();
            cbMecanico.setValue(null);
            cbMecanico.getItems().setAll(elegida == null ? List.of() : elegida.getMecanicos());
        });

        Button btnManoObra = new Button("Agregar Mano de Obra");
        btnManoObra.setOnAction(e -> agregarManoObra());
        HBox barraManoObra = new HBox(10, new Label("Mano de obra:"),
                txtDescManoObra, txtHoras, cbCuadrilla, cbMecanico, btnManoObra);

        txtDescServicio = new TextField();
        txtDescServicio.setPromptText("Descripción del servicio");
        txtDescServicio.setPrefWidth(280);
        txtProveedor = new TextField();
        txtProveedor.setPromptText("Proveedor");
        txtCosto = new TextField();
        txtCosto.setPromptText("Costo ₡");
        txtCosto.setPrefWidth(100);
        Button btnServicio = new Button("Agregar Servicio");
        btnServicio.setOnAction(e -> agregarServicioExterno());
        HBox barraServicio = new HBox(10, new Label("Servicio externo:"),
                txtDescServicio, txtProveedor, txtCosto, btnServicio);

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
            if (linea instanceof LineaServicioExterno ls) {
                return new SimpleStringProperty(desc + " (" + ls.getProveedor() + ")");
            }
            if (linea instanceof LineaManoObra lm) {
                String detalle = "";
                if (lm.getCuadrilla() != null) {
                    detalle += "Cuadrilla " + lm.getCuadrilla().getNumero();
                }
                if (lm.getMecanico() != null) {
                    detalle += (detalle.isEmpty() ? "" : " - ") + lm.getMecanico().getNombre();
                }
                return new SimpleStringProperty(detalle.isEmpty() ? desc : desc + " (" + detalle + ")");
            }
            return new SimpleStringProperty(desc != null ? desc : "");
        });

        TableColumn<LineaOrden, String> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(cell -> {
            if (cell.getValue() instanceof LineaRepuesto lr) {
                return new SimpleStringProperty(String.valueOf(lr.getCantUnidad()));
            }
            if (cell.getValue() instanceof LineaManoObra lm) {
                return new SimpleStringProperty(lm.getHorasTrabajadas() + " h");
            }
            return new SimpleStringProperty("1");
        });

        TableColumn<LineaOrden, String> colPrecioUnit = new TableColumn<>("Precio Unit.");
        colPrecioUnit.setCellValueFactory(cell -> {
            if (cell.getValue() instanceof LineaRepuesto lr) {
                return new SimpleStringProperty(moneda.format(lr.getPrecioUnidad()));
            }
            if (cell.getValue() instanceof LineaManoObra lm) {
                return new SimpleStringProperty(moneda.format(lm.getTARIFA_POR_HORA()));
            }
            if (cell.getValue() instanceof LineaServicioExterno ls) {
                return new SimpleStringProperty(moneda.format(ls.getCostoProveedor()) + " + 15%");
            }
            return new SimpleStringProperty("");
        });

        TableColumn<LineaOrden, String> colSubtotal = new TableColumn<>("Subtotal Línea");
        colSubtotal.setCellValueFactory(cell ->
                new SimpleStringProperty(moneda.format(cell.getValue().calcularSubTotal())));

        colDescripcion.setPrefWidth(430);
        colCantidad.setPrefWidth(90);
        colPrecioUnit.setPrefWidth(170);
        tablaLineas.getColumns().addAll(colDescripcion, colCantidad, colPrecioUnit, colSubtotal);

        lblSubtotal = new Label();
        lblIva = new Label();
        lblTotal = new Label();
        lblTotal.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        HBox panelTotales = new HBox(24, lblSubtotal, lblIva, lblTotal);
        HBox barraQuitar = new HBox(btnQuitarLinea);

        contenedor.getChildren().addAll(
                titulo,
                gridDatos,
                barraLineas,
                barraManoObra,
                barraServicio,
                tablaLineas,
                barraQuitar,
                panelTotales
        );

        if (ordenActual != null) {
            Orden abierta = ordenActual;
            if (abierta.getCarro() != null) {
                cbCliente.setValue(abierta.getCarro().getDueno());
                cargarCarrosDelCliente();
                cargarOrdenesDelCliente();
            }
            cbOrden.setValue(abierta);
        }
        mostrarOrden(cbOrden.getValue());
        return contenedor;
    }

    private void cargarCarrosDelCliente() {
        Cliente cliente = cbCliente.getValue();
        List<Carro> carrosCliente = taller.obtenerCarrosDeCliente(cliente);
        cbCarro.getItems().setAll(carrosCliente);
        cbCarro.getSelectionModel().clearSelection();
        cbCarro.setValue(null);
        cbCarro.setDisable(cliente == null);
    }

    private void prepararNuevaOrden() {
        try {
            modoNuevaOrden = true;
            ordenActual = null;
            cbOrden.getSelectionModel().clearSelection();
            cbOrden.setValue(null);

            txtConsecutivo.setText(taller.generarSiguienteConsecutivo());
            txtConsecutivo.setEditable(false);

            Cliente clienteSel = cbCliente.getValue();
            cbCarro.getItems().setAll(taller.obtenerCarrosDeCliente(clienteSel));
            cbCarro.getSelectionModel().clearSelection();
            cbCarro.setValue(null);
            cbCarro.setDisable(clienteSel == null);

            txtKilometraje.clear();
            txtProblema.clear();
            cbEstado.setValue(EstadoOrden.RECIBIDA);
            cbEstado.setDisable(true);
            btnCrearOrden.setDisable(false);

            lineasObs.clear();
            actualizarTotales();
        } catch (IllegalStateException ex) {
            modoNuevaOrden = false;
            mostrarAlerta(Alert.AlertType.ERROR, "Error de consecutivo", ex.getMessage());
        }
    }

    private void crearOrdenNueva() {
        try {
            if (!modoNuevaOrden) {
                throw new IllegalStateException("Primero presione 'Nueva Orden' para iniciar una orden.");
            }
            Cliente clienteSeleccionado = cbCliente.getValue();
            if (clienteSeleccionado == null) {
                throw new IllegalArgumentException("Debe seleccionar un cliente primero.");
            }
            Carro carroSeleccionado = cbCarro.getValue();
            if (carroSeleccionado == null) {
                throw new IllegalArgumentException("Debe seleccionar un vehículo del cliente.");
            }
            if (carroSeleccionado.getDueno() == null || !clienteSeleccionado.equals(carroSeleccionado.getDueno())) {
                throw new IllegalArgumentException("El vehículo seleccionado no pertenece al cliente elegido.");
            }

            String consecutivoCalculado = taller.generarSiguienteConsecutivo();
            txtConsecutivo.setText(consecutivoCalculado);

            Orden creada = taller.abrirOrden(
                    carroSeleccionado.getPlaca(),
                    new Date(),
                    txtKilometraje.getText().trim(),
                    txtProblema.getText().trim()
            );

            modoNuevaOrden = false;
            cbEstado.setDisable(false);
            btnCrearOrden.setDisable(true);

            cargarCarrosDelCliente();
            cargarOrdenesDelCliente();
            cbOrden.setValue(creada);
            mostrarOrden(creada);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Orden creada",
                    "Se creó la orden " + creada.getnConsecutivo() + " para el vehículo " + creada.getCarro().getPlaca() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            txtConsecutivo.setText(taller.generarSiguienteConsecutivo());
            mostrarAlerta(Alert.AlertType.ERROR, "Error al crear orden", ex.getMessage());
        }
    }

    private void cargarOrdenesDelCliente() {
        Cliente cliente = cbCliente.getValue();
        List<Orden> delCliente = new ArrayList<>();
        if (cliente != null) {
            for (Orden o : taller.getOrdenes()) {
                if (o.getCarro() != null && cliente.equals(o.getCarro().getDueno())) {
                    delCliente.add(o);
                }
            }
        }
        cbOrden.getItems().setAll(delCliente);
        cbOrden.setValue(null);
        if (!modoNuevaOrden) {
            mostrarOrden(null);
        }
    }

    private void mostrarOrden(Orden orden) {
        if (modoNuevaOrden && orden == null) {
            return;
        }
        ordenActual = orden;
        boolean hay = orden != null;
        txtConsecutivo.setEditable(false);
        txtConsecutivo.setText(hay ? orden.getnConsecutivo() : "");

        if (hay && orden.getCarro() != null) {
            Cliente dueno = orden.getCarro().getDueno();
            cbCarro.getItems().setAll(taller.obtenerCarrosDeCliente(dueno));
            cbCarro.setValue(orden.getCarro());
            cbCarro.setDisable(false);
        } else {
            cbCarro.getItems().setAll(taller.obtenerCarrosDeCliente(cbCliente.getValue()));
            cbCarro.setValue(null);
            cbCarro.setDisable(cbCliente.getValue() == null);
        }

        txtKilometraje.setText(hay ? orden.getKilometraje() : "");
        txtProblema.setText(hay ? orden.getProblema() : "");
        cbEstado.setDisable(!hay);
        cbEstado.setValue(hay ? orden.getEstado() : null);
        btnCrearOrden.setDisable(true);
        refrescarLineas();
    }

    private void refrescarLineas() {
        if (ordenActual == null || ordenActual.getEstado() == EstadoOrden.CANCELADA) {
            lineasObs.clear();
        } else {
            lineasObs.setAll(ordenActual.getLineas());
        }
        refrescarStockLabel();
        actualizarTotales();
    }

    private boolean sinOrden() {
        if (ordenActual == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin orden",
                    "Seleccione primero un cliente y una de sus órdenes, o cree una orden nueva.");
            return true;
        }
        return false;
    }

    private double leerNumero(TextField campo, String nombre) {
        try {
            double valor = Double.parseDouble(campo.getText().trim().replace(',', '.'));
            if (Double.isFinite(valor) && valor > 0) {
                return valor;
            }
        } catch (NumberFormatException ex) {
            // se informa abajo
        }
        throw new IllegalArgumentException(nombre + ": ingrese un número mayor que cero, sin separador de miles.");
    }

    private void agregarManoObra() {
        if (sinOrden()) {
            return;
        }
        try {
            Cuadrilla cuadrilla = cbCuadrilla.getValue();
            Mecanico mecanico = cbMecanico.getValue();
            if (cuadrilla == null || mecanico == null) {
                throw new IllegalArgumentException("Seleccione la cuadrilla y el mecánico que hizo el trabajo");
            }
            ordenActual.agregarLinea(new LineaManoObra(
                    txtDescManoObra.getText().trim(), leerNumero(txtHoras, "Horas"), mecanico, cuadrilla));
            txtDescManoObra.clear();
            txtHoras.clear();
            cbCuadrilla.setValue(null);
            refrescarLineas();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al agregar mano de obra", ex.getMessage());
        }
    }

    private void agregarServicioExterno() {
        if (sinOrden()) {
            return;
        }
        try {
            String descripcion = txtDescServicio.getText().trim();
            if (descripcion.isEmpty()) {
                throw new IllegalArgumentException("La descripción es obligatoria");
            }
            ordenActual.agregarLinea(new LineaServicioExterno(
                    descripcion, txtProveedor.getText().trim(), leerNumero(txtCosto, "Costo")));
            txtDescServicio.clear();
            txtProveedor.clear();
            txtCosto.clear();
            refrescarLineas();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al agregar servicio", ex.getMessage());
        }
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
        if (sinOrden()) {
            return;
        }
        try {
            Carro carroSel = cbCarro.getValue();
            if (carroSel == null) {
                throw new IllegalArgumentException("Debe seleccionar un vehículo.");
            }
            Cliente clienteSel = cbCliente.getValue();
            if (clienteSel != null && carroSel.getDueno() != null && !clienteSel.equals(carroSel.getDueno())) {
                throw new IllegalArgumentException("El vehículo seleccionado no pertenece al cliente actual.");
            }
            if (carroSel != ordenActual.getCarro()) {
                ordenActual.setCarro(carroSel);
            }

            String km = txtKilometraje.getText().trim();
            String problema = txtProblema.getText().trim();
            if (!km.equals(ordenActual.getKilometraje()) || !problema.equals(ordenActual.getProblema())) {
                ordenActual.modificarDatos(km, problema);
            }

            EstadoOrden estadoSeleccionado = cbEstado.getValue();
            if (estadoSeleccionado != null && estadoSeleccionado != ordenActual.getEstado()) {
                ordenActual.cambiarEstado(estadoSeleccionado);
            }

            mostrarOrden(ordenActual);
            mostrarAlerta(Alert.AlertType.INFORMATION, "Confirmación",
                    "Los cambios de la orden se guardaron correctamente.");
        } catch (IllegalStateException | IllegalArgumentException ex) {
            mostrarOrden(ordenActual);
            mostrarAlerta(Alert.AlertType.ERROR, "Error en la orden", ex.getMessage());
        }
    }

    private void cancelarOrdenActual() {
        if (sinOrden()) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar cancelación");
        confirmacion.setHeaderText("¿Desea cancelar la orden " + ordenActual.getnConsecutivo() + "?");
        confirmacion.setContentText("Se devolverán las existencias de las líneas de repuesto si aplica.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                ordenActual.cancelar();
                mostrarOrden(ordenActual);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Orden cancelada",
                        "La orden fue marcada como CANCELADA.");
            } catch (IllegalStateException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se puede cancelar", ex.getMessage());
            }
        }
    }

    private void agregarLineaDesdeVista() {
        if (sinOrden()) {
            return;
        }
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
            txtCantidad.clear();
            refrescarLineas();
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
                refrescarLineas();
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
        if (ordenActual == null || ordenActual.getEstado() == EstadoOrden.CANCELADA) {
            lblSubtotal.setText("Subtotal: -");
            lblIva.setText("IVA (13%): -");
            lblTotal.setText("Total: -");
            return;
        }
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