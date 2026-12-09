package cr.ac.utn.taller.modelo;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class OrdenTest {

    @Test
    void calcularTotalOrdenConTresTiposDeLinea(){
        // 1. Preparar
        Repuesto bujia = new Repuesto("REP-10", "Bujía iridio", 8000.0, 10);

        Orden orden = new Orden(
                "ORD-0001",
                new Date(),
                "52000 km",
                "Afinación y rectificado",
                EstadoOrden.RECIBIDA,
                new ArrayList<>(),
                null
        );
        Cuadrilla c1 = new Cuadrilla(1);
        // Mano de obra: 2 horas * 12000 = 24000
        LineaOrden manoObra = new LineaManoObra("Revisión y ajuste", 2.0, null, c1);

        // Repuesto: 2 * 8000 = 16000
        LineaOrden repuesto = new LineaRepuesto("Cambio de bujías", bujia, 2, 8000.0);

        // Servicio externo: 30000 + 15% = 34500
        LineaOrden servicioExterno = new LineaServicioExterno("Rectificado de cabezote", "Taller Central", 30000.0);

        // 2. Actuar (Act)
        orden.agregarLinea(manoObra);
        orden.agregarLinea(repuesto);
        orden.agregarLinea(servicioExterno);

        double subtotalEsperado = 24000.0 + 16000.0 + 34500.0; // 74500.0
        double ivaEsperado = subtotalEsperado * 0.13;         // 9685.0
        double totalEsperado = subtotalEsperado + ivaEsperado;  // 84185.0

        // 3. Verificar (Assert)
        assertEquals(subtotalEsperado, orden.calcularSubtotal(), 0.01);
        assertEquals(ivaEsperado, orden.calcularIVA(), 0.01);
        assertEquals(totalEsperado, orden.calcularTotal(), 0.01);
    }

    @Test
    void descontarExistenciasAlAgregarLineaDeRepuesto() {
        // 1. Preparar (Arrange)
        Repuesto filtroAire = new Repuesto("REP-20", "Filtro de aire", 12000.0, 10);
        Orden orden = new Orden(
                "ORD-0002",
                new Date(),
                "61000 km",
                "Cambio de filtro de aire",
                EstadoOrden.RECIBIDA,
                new ArrayList<>(),
                null
        );
        LineaOrden lineaRepuesto = new LineaRepuesto("Filtro de aire", filtroAire, 3, filtroAire.getPrecioUnitario());

        // 2. Actuar (Act)
        orden.agregarLinea(lineaRepuesto);

        // 3. Verificar (Assert)
        assertEquals(7, filtroAire.getExistencias());
    }

    @Test
    void devolverExistenciasAlQuitarLineaDeRepuesto() {
        // 1. Preparar (Arrange)
        Repuesto filtroAire = new Repuesto("REP-20", "Filtro de aire", 12000.0, 10);
        Orden orden = new Orden(
                "ORD-0003",
                new Date(),
                "61500 km",
                "Cambio de filtro de aire",
                EstadoOrden.RECIBIDA,
                new ArrayList<>(),
                null
        );
        LineaOrden lineaRepuesto = new LineaRepuesto("Filtro de aire", filtroAire, 3, filtroAire.getPrecioUnitario());
        orden.agregarLinea(lineaRepuesto);
        assertEquals(7, filtroAire.getExistencias());

        // 2. Actuar (Act)
        orden.quitarLinea(lineaRepuesto);

        // 3. Verificar (Assert)
        assertEquals(10, filtroAire.getExistencias());
    }

    @Test
    void devolverExistenciasAlCancelarOrden() {
        // 1. Preparar (Arrange)
        Repuesto filtroAire = new Repuesto("REP-20", "Filtro de aire", 12000.0, 10);
        Orden orden = new Orden(
                "ORD-0003",
                new Date(),
                "61500 km",
                "Cambio de filtro de aire",
                EstadoOrden.RECIBIDA,
                new ArrayList<>(),
                null
        );
        LineaOrden lineaRepuesto = new LineaRepuesto("Filtro de aire", filtroAire, 4, filtroAire.getPrecioUnitario());
        orden.agregarLinea(lineaRepuesto);
        assertEquals(6, filtroAire.getExistencias());

        // 2. Actuar (Act)
        orden.cancelar();

        // 3. Verificar (Assert)
        assertEquals(EstadoOrden.CANCELADA, orden.getEstado());
        assertEquals(10, filtroAire.getExistencias());
    }

    @Test
    void rechazarTransicionDeEstadoInvalida() {
        // 1. Preparar (Arrange)
        Orden orden = new Orden(
                "ORD-0005",
                new Date(),
                "63000 km",
                "Revisión eléctrica",
                EstadoOrden.RECIBIDA,
                new ArrayList<>(),
                null
        );

        // 2. Actuar y 3. Verificar (Act & Assert)
        assertThrows(IllegalStateException.class,
                () -> orden.cambiarEstado(EstadoOrden.ENTREGADA));

        assertEquals(EstadoOrden.RECIBIDA, orden.getEstado());
    }

}