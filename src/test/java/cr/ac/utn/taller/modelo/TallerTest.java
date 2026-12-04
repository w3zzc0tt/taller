package cr.ac.utn.taller.modelo;

import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TallerTest {

    @Test
    void conservaHistorialPorPlacaDespuesDeTraspaso() {
        // 1. Preparar (Arrange)
        Taller taller = new Taller();
        Cliente duenoAnterior = new Cliente("2-0555-0444", "Don Mario", "88881111", "mario@correo.com");
        Cliente nuevoDueno = new Cliente("2-0777-0888", "Doña Elena", "88882222", "elena@correo.com");
        taller.registrarCliente(duenoAnterior);
        taller.registrarCliente(nuevoDueno);

        Carro carro = new Carro("ABC-123", "Toyota", "Corolla", 2018, duenoAnterior);
        taller.registrarCarro(carro);

        Orden orden1 = taller.abrirOrden("ABC-123", new Date(), "45000 km", "Cambio de aceite");

        // 2. Actuar (Act)
        taller.realizarTraspaso("ABC-123", nuevoDueno.getCedula());
        Orden orden2 = taller.abrirOrden("ABC-123", new Date(), "51000 km", "Revisión de frenos");

        // 3. Verificar (Assert)
        List<Orden> historial = taller.consultarHistorialCarro("ABC-123");
        assertEquals(2, historial.size());
        assertTrue(historial.contains(orden1));
        assertTrue(historial.contains(orden2));
        assertEquals(nuevoDueno, carro.getDueno());
    }
}