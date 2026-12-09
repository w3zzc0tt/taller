package cr.ac.utn.taller.vista;

import cr.ac.utn.taller.modelo.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public class VistaMecanicosCuadrillas extends VBox {

    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CR"));
    private final Taller taller;

    // Controles de Mecánico
    private final TextField txtCodigo = new TextField();
    private final TextField txtNombre = new TextField();
    private final ComboBox<Especialidad> cbEspecialidad = new ComboBox<>();
    private final TextField txtCostoHora = new TextField();
    private final Label lblEstadoCuadrillaMec = new Label("En cuadrilla: No");
    private final TableView<Mecanico> tablaMecanicos = new TableView<>();

    // Controles de Cuadrilla
    private final TextField txtNumeroCuadrilla = new TextField();
    private final ComboBox<Cuadrilla> cbCuadrillaActual = new ComboBox<>();
    private final ComboBox<Mecanico> cbMecanicoDisponible = new ComboBox<>();
    private final ComboBox<Cuadrilla> cbCuadrillaDestino = new ComboBox<>();
    private final TableView<Mecanico> tablaIntegrantes = new TableView<>();

    public VistaMecanicosCuadrillas(Taller taller) {
        super(12);
        this.taller = taller;
        setPadding(new Insets(16));

        configurarSeccionMecanicos();
        configurarSeccionCuadrillas();

        getChildren().addAll(
                crearBloqueMecanicos(),
                new Separator(),
                crearBloqueCuadrillas()
        );

        refrescarTodo();
    }

    private void configurarSeccionMecanicos() {
        txtCodigo.setPromptText("Código (ej. MEC-01)");
        txtNombre.setPromptText("Nombre completo");
        txtCostoHora.setPromptText("Costo por hora ₡");

        cbEspecialidad.setItems(FXCollections.observableArrayList(Especialidad.values()));
        cbEspecialidad.setPromptText("Especialidad");

        agregarColumnaMecanico(tablaMecanicos, "Código", Mecanico::getCodigo, 110);
        agregarColumnaMecanico(tablaMecanicos, "Nombre", Mecanico::getNombre, 210);
        agregarColumnaMecanico(tablaMecanicos, "Especialidad",
                m -> m.getEspecialidad() == null ? "" : m.getEspecialidad().toString(), 150);
        agregarColumnaMecanico(tablaMecanicos, "Costo/Hora",
                m -> moneda.format(m.getCostoXHora()), 140);
        agregarColumnaMecanico(tablaMecanicos, "En Cuadrilla",
                m -> m.tieneCuadrilla() ? "Sí" : "No", 120);

        tablaMecanicos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarMecanico(actual));
    }

    private VBox crearBloqueMecanicos() {
        Button btnNuevo = new Button("Nuevo");
        btnNuevo.setOnAction(e -> {
            tablaMecanicos.getSelectionModel().clearSelection();
            mostrarMecanico(null);
        });

        Button btnRegistrar = new Button("Registrar");
        btnRegistrar.setOnAction(e -> guardarMecanico(true));

        Button btnModificar = new Button("Modificar");
        btnModificar.setOnAction(e -> guardarMecanico(false));

        tablaMecanicos.setPrefHeight(165);

        VBox bloque = new VBox(8);
        bloque.getChildren().addAll(
                new Label("Mecánicos"),
                new HBox(10, txtCodigo, txtNombre, cbEspecialidad, txtCostoHora, lblEstadoCuadrillaMec),
                new HBox(10, btnNuevo, btnRegistrar, btnModificar),
                tablaMecanicos
        );
        return bloque;
    }

    private void configurarSeccionCuadrillas() {
        txtNumeroCuadrilla.setPromptText("N° cuadrilla (ej. 1)");
        txtNumeroCuadrilla.setPrefWidth(130);

        cbCuadrillaActual.setPromptText("Seleccione cuadrilla");
        cbCuadrillaActual.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cuadrilla c) {
                return c == null ? "" : "Cuadrilla #" + c.getNumero();
            }

            @Override
            public Cuadrilla fromString(String s) {
                return null;
            }
        });
        cbCuadrillaActual.setOnAction(e -> refrescarIntegrantes());

        cbMecanicoDisponible.setPromptText("Mecánico sin cuadrilla");
        cbMecanicoDisponible.setConverter(new StringConverter<>() {
            @Override
            public String toString(Mecanico m) {
                return m == null ? "" : m.getCodigo() + " - " + m.getNombre() + " (" + m.getEspecialidad() + ")";
            }

            @Override
            public Mecanico fromString(String s) {
                return null;
            }
        });

        cbCuadrillaDestino.setPromptText("Cuadrilla destino");
        cbCuadrillaDestino.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cuadrilla c) {
                return c == null ? "" : "Cuadrilla #" + c.getNumero();
            }

            @Override
            public Cuadrilla fromString(String s) {
                return null;
            }
        });

        agregarColumnaMecanico(tablaIntegrantes, "Código", Mecanico::getCodigo, 110);
        agregarColumnaMecanico(tablaIntegrantes, "Nombre", Mecanico::getNombre, 220);
        agregarColumnaMecanico(tablaIntegrantes, "Especialidad",
                m -> m.getEspecialidad() == null ? "" : m.getEspecialidad().toString(), 160);
        agregarColumnaMecanico(tablaIntegrantes, "Costo/Hora",
                m -> moneda.format(m.getCostoXHora()), 140);
    }

    private VBox crearBloqueCuadrillas() {
        Button btnCrearCuadrilla = new Button("Crear Cuadrilla");
        btnCrearCuadrilla.setOnAction(e -> crearCuadrilla());

        Button btnAgregarMec = new Button("Agregar a Cuadrilla");
        btnAgregarMec.setOnAction(e -> agregarMecanico());

        Button btnQuitarMec = new Button("Quitar Seleccionado");
        btnQuitarMec.setOnAction(e -> quitarMecanico());

        Button btnTrasladar = new Button("Trasladar");
        btnTrasladar.setOnAction(e -> trasladarMecanico());

        Button btnDeshacer = new Button("Deshacer Cuadrilla");
        btnDeshacer.setOnAction(e -> deshacerCuadrilla());

        tablaIntegrantes.setPrefHeight(155);

        HBox filaSuperior = new HBox(10,
                txtNumeroCuadrilla,
                btnCrearCuadrilla,
                new Label("Cuadrilla:"),
                cbCuadrillaActual
        );

        HBox filaAcciones = new HBox(10,
                cbMecanicoDisponible,
                btnAgregarMec,
                btnQuitarMec,
                cbCuadrillaDestino,
                btnTrasladar,
                btnDeshacer
        );

        VBox bloque = new VBox(8);
        bloque.getChildren().addAll(
                new Label("Cuadrillas"),
                filaSuperior,
                filaAcciones,
                tablaIntegrantes
        );
        return bloque;
    }

    private void agregarColumnaMecanico(TableView<Mecanico> tabla, String titulo,
                                        Function<Mecanico, String> dato, double ancho) {
        TableColumn<Mecanico, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(m -> new SimpleStringProperty(dato.apply(m.getValue())));
        columna.setPrefWidth(ancho);
        tabla.getColumns().add(columna);
    }

    private void mostrarMecanico(Mecanico m) {
        txtCodigo.setText(m == null ? "" : m.getCodigo());
        txtNombre.setText(m == null ? "" : m.getNombre());
        cbEspecialidad.setValue(m == null ? null : m.getEspecialidad());
        txtCostoHora.setText(m == null ? "" : String.valueOf(m.getCostoXHora()));
        lblEstadoCuadrillaMec.setText("En cuadrilla: " + (m != null && m.tieneCuadrilla() ? "Sí" : "No"));
        txtCodigo.setEditable(m == null);
    }

    private void guardarMecanico(boolean esNuevo) {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String nombre = txtNombre.getText().trim();
            Especialidad especialidad = cbEspecialidad.getValue();
            String costoTexto = txtCostoHora.getText().trim().replace(',', '.');

            if (codigo.isEmpty()) {
                throw new IllegalArgumentException("El código es obligatorio.");
            }
            if (nombre.isEmpty()) {
                throw new IllegalArgumentException("El nombre es obligatorio.");
            }
            if (especialidad == null) {
                throw new IllegalArgumentException("Seleccione una especialidad.");
            }

            double costoHora;
            try {
                costoHora = Double.parseDouble(costoTexto);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Ingrese un costo por hora numérico válido.");
            }
            if (costoHora < 0) {
                throw new IllegalArgumentException("El costo por hora no puede ser negativo.");
            }

            if (esNuevo) {
                taller.registrarMecanico(new Mecanico(codigo, nombre, especialidad, false, costoHora));
            } else {
                taller.modificarMecanico(codigo, nombre, especialidad, costoHora);
            }

            refrescarTodo();
            tablaMecanicos.getSelectionModel().clearSelection();
            mostrarMecanico(null);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void crearCuadrilla() {
        try {
            String numTexto = txtNumeroCuadrilla.getText().trim();
            int numero;
            try {
                numero = Integer.parseInt(numTexto);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Ingrese un número de cuadrilla entero válido.");
            }
            if (numero <= 0) {
                throw new IllegalArgumentException("El número de cuadrilla debe ser mayor que 0.");
            }

            Cuadrilla creada = taller.crearCuadrilla(numero);
            txtNumeroCuadrilla.clear();
            refrescarCuadrillas(creada);
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void agregarMecanico() {
        try {
            Cuadrilla cuadrilla = cbCuadrillaActual.getValue();
            Mecanico mecanico = cbMecanicoDisponible.getValue();
            if (cuadrilla == null) {
                throw new IllegalArgumentException("Seleccione una cuadrilla.");
            }
            if (mecanico == null) {
                throw new IllegalArgumentException("Seleccione un mecánico disponible.");
            }
            taller.agregarMecanicoACuadrilla(cuadrilla, mecanico);
            refrescarTodo();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void quitarMecanico() {
        try {
            Cuadrilla cuadrilla = cbCuadrillaActual.getValue();
            Mecanico seleccionado = tablaIntegrantes.getSelectionModel().getSelectedItem();
            if (cuadrilla == null) {
                throw new IllegalArgumentException("Seleccione una cuadrilla.");
            }
            if (seleccionado == null) {
                throw new IllegalArgumentException("Seleccione un mecánico de la tabla de la cuadrilla.");
            }
            taller.eliminarMecanicoDeCuadrilla(cuadrilla, seleccionado);
            refrescarTodo();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void trasladarMecanico() {
        try {
            Cuadrilla origen = cbCuadrillaActual.getValue();
            Cuadrilla destino = cbCuadrillaDestino.getValue();
            Mecanico seleccionado = tablaIntegrantes.getSelectionModel().getSelectedItem();
            if (origen == null) {
                throw new IllegalArgumentException("Seleccione la cuadrilla de origen.");
            }
            if (seleccionado == null) {
                throw new IllegalArgumentException("Seleccione un mecánico de la tabla para trasladar.");
            }
            if (destino == null) {
                throw new IllegalArgumentException("Seleccione una cuadrilla destino.");
            }
            taller.trasladarMecanico(origen, destino, seleccionado);
            refrescarCuadrillas(destino);
            refrescarMecanicos();
            refrescarDisponibles();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void deshacerCuadrilla() {
        try {
            Cuadrilla cuadrilla = cbCuadrillaActual.getValue();
            if (cuadrilla == null) {
                throw new IllegalArgumentException("Seleccione una cuadrilla para deshacer.");
            }
            taller.deshacerCuadrilla(cuadrilla);
            refrescarTodo();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            error(ex.getMessage());
        }
    }

    private void refrescarTodo() {
        Cuadrilla actual = cbCuadrillaActual.getValue();
        refrescarMecanicos();
        refrescarCuadrillas(actual);
        refrescarDisponibles();
        refrescarIntegrantes();
    }

    private void refrescarMecanicos() {
        tablaMecanicos.setItems(FXCollections.observableArrayList(taller.getMecanicos()));
        tablaMecanicos.refresh();
    }

    private void refrescarCuadrillas(Cuadrilla seleccionar) {
        var lista = FXCollections.observableArrayList(taller.getCuadrillas());
        cbCuadrillaActual.setItems(lista);
        cbCuadrillaDestino.setItems(lista);
        if (seleccionar != null && lista.contains(seleccionar)) {
            cbCuadrillaActual.setValue(seleccionar);
        } else if (!lista.isEmpty() && cbCuadrillaActual.getValue() == null) {
            cbCuadrillaActual.setValue(lista.get(0));
        }
    }

    private void refrescarDisponibles() {
        List<Mecanico> disponibles = new ArrayList<>();
        for (Mecanico m : taller.getMecanicos()) {
            if (!m.tieneCuadrilla()) {
                disponibles.add(m);
            }
        }
        cbMecanicoDisponible.setItems(FXCollections.observableArrayList(disponibles));
        cbMecanicoDisponible.setValue(null);
    }

    private void refrescarIntegrantes() {
        Cuadrilla cuadrilla = cbCuadrillaActual.getValue();
        if (cuadrilla == null) {
            tablaIntegrantes.setItems(FXCollections.observableArrayList());
        } else {
            tablaIntegrantes.setItems(FXCollections.observableArrayList(cuadrilla.getMecanicos()));
        }
        tablaIntegrantes.refresh();
    }

    private void error(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}
