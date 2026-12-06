package cr.ac.utn.taller.modelo;

import java.util.Date;

/** Datos de arranque: el sistema guarda la información en memoria. */
public class DatosPrueba {

    public static Taller crearTaller() {
        Taller taller = new Taller();

        taller.registrarCliente(new Cliente("207890456", "Mario Rojas", "8888-1111", "mario@correo.com"));
        taller.registrarCliente(new Cliente("109870654", "Ana Vargas", "8888-2222", "ana@correo.com"));
        taller.registrarCliente(new Cliente("304560789", "Luis Mora", "8888-3333", "luis@correo.com"));
        taller.registrarCliente(new Cliente("401230987", "Carla Soto", "8888-4444", "carla@correo.com"));
        taller.registrarCliente(new Cliente("502340876", "Diego Arias", "8888-5555", "diego@correo.com"));

        taller.agregarCarro(taller, "ABC-123", "Toyota", "Corolla", 2019, "207890456");
        taller.agregarCarro(taller, "BCD-234", "Hyundai", "Accent", 2017, "109870654");
        taller.agregarCarro(taller, "CDE-345", "Nissan", "Sentra", 2020, "304560789");
        taller.agregarCarro(taller, "DEF-456", "Suzuki", "Vitara", 2018, "401230987");
        taller.agregarCarro(taller, "EFG-567", "Kia", "Rio", 2021, "502340876");
        taller.agregarCarro(taller, "FGH-678", "Honda", "Civic", 2016, "207890456");

        taller.agregarRepuesto(new Repuesto("REP-01", "Filtro de aceite", 8500.0, 15));
        taller.agregarRepuesto(new Repuesto("REP-02", "Pastillas de freno delanteras", 24000.0, 8));
        taller.agregarRepuesto(new Repuesto("REP-03", "Bujías de iridio (set)", 19500.0, 12));
        taller.agregarRepuesto(new Repuesto("REP-04", "Aceite sintético 5W-30 (1L)", 11200.0, 20));
        taller.agregarRepuesto(new Repuesto("REP-05", "Filtro de aire", 7800.0, 10));
        taller.agregarRepuesto(new Repuesto("REP-06", "Batería 12V", 52000.0, 4));
        taller.agregarRepuesto(new Repuesto("REP-07", "Amortiguador trasero", 38000.0, 3));
        taller.agregarRepuesto(new Repuesto("REP-08", "Líquido de frenos", 4500.0, 18));

        taller.abrirOrden("ABC-123", new Date(), "62400", "Cambio de aceite y revisión de frenos");

        Orden enProceso = taller.abrirOrden("BCD-234", new Date(), "88100", "Ruido en la suspensión");
        enProceso.agregarLinea(new LineaManoObra("Revisión de suspensión", 2, null));
        enProceso.cambiarEstado(EstadoOrden.EN_PROCESO);

        Orden lista = taller.abrirOrden("CDE-345", new Date(), "41000", "El motor se recalienta");
        lista.agregarLinea(new LineaServicioExterno("Rectificado de culata", "Rectificadora Norte", 80000));
        lista.cambiarEstado(EstadoOrden.EN_PROCESO);
        lista.cambiarEstado(EstadoOrden.LISTA);

        Orden entregada = taller.abrirOrden("FGH-678", new Date(), "120500", "No enciende");
        entregada.agregarLinea(new LineaManoObra("Cambio de batería", 0.5, null));
        entregada.cambiarEstado(EstadoOrden.EN_PROCESO);
        entregada.cambiarEstado(EstadoOrden.LISTA);
        entregada.cambiarEstado(EstadoOrden.ENTREGADA);

        // Traspaso ya hecho: el historial del carro se conserva
        taller.realizarTraspaso("FGH-678", "109870654");

        return taller;
    }


}
