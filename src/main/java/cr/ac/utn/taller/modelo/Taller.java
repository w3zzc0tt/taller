package cr.ac.utn.taller.modelo;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Taller {
    private List<Cliente> clientes;
    private List<Carro> carros;
    private List<Orden> ordenes;
    private List<Repuesto> stockRepuestos;
    private int contadorConsecutivo;

    public Taller() {
        this.clientes = new ArrayList<>();
        this.carros = new ArrayList<>();
        this.ordenes = new ArrayList<>();
        this.stockRepuestos = new ArrayList<>();
        this.contadorConsecutivo = 1;
    }

    // -- Gestión de Clientes --

    public void registrarCliente(Cliente cliente) {
        try {
            if (cliente == null) {
                throw new IllegalArgumentException("El cliente no puede ser nulo");
            }
            if (buscarCliente(cliente.getCedula()) != null) {
                throw new IllegalArgumentException("Ya existe un cliente con la cédula " + cliente.getCedula());
            }
            clientes.add(cliente);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al registrar cliente: " + e.getMessage());
        }
    }

    public Cliente buscarCliente(String cedula) {
        if (cedula == null || cedula.trim().isEmpty()) {
            return null;
        }
        for (Cliente c : clientes) {
            if (cedula.equalsIgnoreCase(c.getCedula())) {
                return c;
            }
        }
        return null;
    }

    public void modificarCliente(String cedula, String nombre, String telefono, String correo) {
        try {
            Cliente cliente = buscarCliente(cedula);
            if (cliente == null) {
                throw new IllegalArgumentException("No se encontró un cliente con la cédula " + cedula);
            }
            if (nombre == null || nombre.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre es obligatorio");
            }
            if (correo == null || correo.trim().isEmpty()) {
                throw new IllegalArgumentException("El correo es obligatorio");
            }
            cliente.setNombre(nombre.trim());
            cliente.setTelefono(telefono);
            cliente.setCorreo(correo.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al modificar cliente: " + e.getMessage());
        }
    }

    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes);
    }

    // -- Gestión de carros --
    public void agregarCarro(Taller taller, String placa, String marca, String modelo,
                                     int anio, String cedula) {
        taller.registrarCarro(new Carro(placa, marca, modelo, anio, taller.buscarCliente(cedula)));
    }

    public void registrarCarro(Carro carro) {
        try {
            if (carro == null) {
                throw new IllegalArgumentException("El carro no puede ser nulo");
            }
            if (buscarCarro(carro.getPlaca()) != null) {
                throw new IllegalArgumentException("Ya existe un carro con la placa " + carro.getPlaca());
            }
            carros.add(carro);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al registrar carro: " + e.getMessage());
        }
    }

    public Carro buscarCarro(String placa) {
        if (placa == null || placa.trim().isEmpty()) {
            return null;
        }
        for (Carro c : carros) {
            if (placa.equalsIgnoreCase(c.getPlaca())) {
                return c;
            }
        }
        return null;
    }

    public void realizarTraspaso(String placa, String cedulaNuevoDueno) {
        try {
            Carro carro = buscarCarro(placa);
            if (carro == null) {
                throw new IllegalArgumentException("No se encontró un carro con la placa " + placa);
            }
            Cliente nuevoDueno = buscarCliente(cedulaNuevoDueno);
            if (nuevoDueno == null) {
                throw new IllegalArgumentException("No se encontró un cliente con la cédula " + cedulaNuevoDueno);
            }
            carro.cambiarDueno(nuevoDueno);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new IllegalStateException("Error al realizar traspaso: " + e.getMessage());
        }
    }

    public List<Carro> obtenerCarrosDeCliente(String cedula) {
        List<Carro> resultado = new ArrayList<>();
        if (cedula == null || cedula.trim().isEmpty()) {
            return resultado;
        }
        for (Carro c : carros) {
            if (c.getDueno() != null && cedula.equalsIgnoreCase(c.getDueno().getCedula())) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public List<Carro> getCarros() {
        return new ArrayList<>(carros);
    }

    // -- Gestión de órdenes --

    public Orden abrirOrden(String placa, Date fecha, String kilometraje, String problema) {
        try {
            Carro carro = buscarCarro(placa);
            if (carro == null) {
                throw new IllegalArgumentException("No se encontró un carro con la placa " + placa);
            }
            if (fecha == null) {
                throw new IllegalArgumentException("La fecha es obligatoria");
            }
            if (kilometraje == null || kilometraje.trim().isEmpty()) {
                throw new IllegalArgumentException("El kilometraje es obligatorio");
            }
            if (problema == null || problema.trim().isEmpty()) {
                throw new IllegalArgumentException("La descripción del problema es obligatoria");
            }

            String consecutivo = String.format("ORD-%04d", contadorConsecutivo++);
            Orden nuevaOrden = new Orden(
                    consecutivo,
                    fecha,
                    kilometraje.trim(),
                    problema.trim(),
                    EstadoOrden.RECIBIDA,
                    new ArrayList<>(),
                    carro
            );
            ordenes.add(nuevaOrden);
            return nuevaOrden;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al abrir orden: " + e.getMessage());
        }
    }

    public List<Orden> consultarHistorialCarro(String placa) {
        List<Orden> historial = new ArrayList<>();
        if (placa == null || placa.trim().isEmpty()) {
            return historial;
        }
        for (Orden o : ordenes) {
            if (o.getCarro() != null && placa.equalsIgnoreCase(o.getCarro().getPlaca())) {
                historial.add(o);
            }
        }
        return historial;
    }

    public List<Orden> filtrarOrdenesPorEstado(EstadoOrden estado) {
        List<Orden> filtradas = new ArrayList<>();
        if (estado == null) {
            return filtradas;
        }
        for (Orden o : ordenes) {
            if (o.getEstado() == estado) {
                filtradas.add(o);
            }
        }
        return filtradas;
    }

    public List<Orden> getOrdenes() {
        return new ArrayList<>(ordenes);
    }
    // -- Gestión de repuestos --

    public void agregarRepuesto(Repuesto repuesto) {
        try {
            if (repuesto == null) {
                throw new IllegalArgumentException("El repuesto no puede ser nulo");
            }
            if (buscarRepuesto(repuesto.getCodigo()) != null) {
                throw new IllegalArgumentException("Ya existe un repuesto con el código " + repuesto.getCodigo());
            }
            stockRepuestos.add(repuesto);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al agregar repuesto: " + e.getMessage());
        }
    }

    public Repuesto buscarRepuesto(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        for (Repuesto r : stockRepuestos) {
            if (codigo.equalsIgnoreCase(r.getCodigo())) {
                return r;
            }
        }
        return null;
    }

    public void actualizarPrecioRepuesto(String codigo, double nuevoPrecio) {
        try {
            Repuesto repuesto = buscarRepuesto(codigo);
            if (repuesto == null) {
                throw new IllegalArgumentException("No se encontró un repuesto con el código " + codigo);
            }
            repuesto.setPrecioUnitario(nuevoPrecio);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new IllegalStateException("Error al actualizar precio de repuesto: " + e.getMessage());
        }
    }

    public List<Repuesto> getStockRepuestos() {
        return new ArrayList<>(stockRepuestos);
    }
}
