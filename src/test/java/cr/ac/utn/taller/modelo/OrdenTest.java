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

        // Mano de obra: 2 horas * 12000 = 24000
        LineaOrden manoObra = new LineaManoObra("Revisión y ajuste", 2.0, null);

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

}