package cr.ac.utn.taller.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CuadrillaTest {

    @Test
    void trasladarMecanicoEntreCuadrillas() {
        // 1. Preparar (Arrange)
        Cuadrilla origen = new Cuadrilla(1);
        Cuadrilla destino = new Cuadrilla(2);
        Mecanico mecanico = new Mecanico(
                "MEC-01",
                "Carlos Rojas",
                Especialidad.values()[0],
                false,
                12000.0
        );

        origen.agregarMecanico(mecanico);
        assertTrue(origen.getMecanicos().contains(mecanico));
        assertTrue(mecanico.tieneCuadrilla());

        // 2. Actuar (Act)
        origen.trasladarMecanico(destino, mecanico);

        // 3. Verificar (Assert)
        assertFalse(origen.getMecanicos().contains(mecanico));
        assertTrue(destino.getMecanicos().contains(mecanico));
        assertTrue(mecanico.tieneCuadrilla());
    }

    @Test
    void deshacerCuadrillaLiberaMecanicosSinEliminarlos() {
        // 1. Preparar (Arrange)
        Cuadrilla cuadrilla = new Cuadrilla(1);
        Mecanico m1 = new Mecanico("MEC-01", "Carlos Rojas", Especialidad.values()[0], false, 12000.0);
        Mecanico m2 = new Mecanico("MEC-02", "Elena Vargas", Especialidad.values()[0], false, 12000.0);

        cuadrilla.agregarMecanico(m1);
        cuadrilla.agregarMecanico(m2);
        assertEquals(2, cuadrilla.getMecanicos().size());

        // 2. Actuar (Act)
        cuadrilla.deshacer();

        // 3. Verificar (Assert)
        assertTrue(cuadrilla.getMecanicos().isEmpty());
        assertFalse(m1.tieneCuadrilla());
        assertFalse(m2.tieneCuadrilla());
    }

    @Test
    void mecanicoNoPuedeEstarEnDosCuadrillasALaVez() {
        // 1. Preparar (Arrange)
        Cuadrilla cuadrilla1 = new Cuadrilla(1);
        Cuadrilla cuadrilla2 = new Cuadrilla(2);
        Mecanico mecanico = new Mecanico(
                "MEC-01",
                "Carlos Rojas",
                Especialidad.values()[0],
                false,
                12000.0
        );

        cuadrilla1.agregarMecanico(mecanico);
        assertTrue(cuadrilla1.getMecanicos().contains(mecanico));

        // 2. Actuar y 3. Verificar (Act & Assert)
        assertThrows(IllegalArgumentException.class,
                () -> cuadrilla2.agregarMecanico(mecanico));

        assertFalse(cuadrilla2.getMecanicos().contains(mecanico));
        assertTrue(cuadrilla1.getMecanicos().contains(mecanico));
    }
}