package cr.ac.utn.taller.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LineaRepuestoTest {

    @Test
    void conservaPrecioCongeladoEnLineaRepuestoSiCambiaPrecioDelRepuesto() {
        Repuesto alternador = new Repuesto("REP-30", "Alternador", 50000.0, 5);
        LineaOrden lineaRepuesto = new LineaRepuesto(
                "Cambio de alternador",
                alternador,
                1,
                alternador.getPrecioUnitario()
        );
        assertEquals(50000.0, lineaRepuesto.calcularSubTotal(), 0.01);

        alternador.setPrecioUnitario(65000.0);

        assertEquals(65000.0, alternador.getPrecioUnitario(), 0.01);
        assertEquals(50000.0, lineaRepuesto.calcularSubTotal(), 0.01);
    }
}