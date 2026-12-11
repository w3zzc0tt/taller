package cr.ac.utn.taller.modelo;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Taller {
    private List<Cliente> clientes;
    private List<Carro> carros;
    private List<Orden> ordenes;
    private List<Repuesto> stockRepuestos;
    private List<Mecanico> mecanicos;
    private List<Cuadrilla> cuadrillas;

    public Taller() {
        this.clientes = new ArrayList<>();
        this.carros = new ArrayList<>();
        this.ordenes = new ArrayList<>();
        this.stockRepuestos = new ArrayList<>();
        this.mecanicos = new ArrayList<>();
        this.cuadrillas = new ArrayList<>();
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
            if (carro.getPlaca() == null || carro.getPlaca().trim().isEmpty()) {
                throw new IllegalArgumentException("La placa del carro es obligatoria");
            }
            carro.setPlaca(carro.getPlaca().trim().toUpperCase());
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
            if (placa.trim().equalsIgnoreCase(c.getPlaca())) {
                return c;
            }
        }
        return null;
    }

    public void modificarCarro(Carro carro, String nuevaPlaca, String marca, String modelo,
                               int anio, Cliente dueno) {
        try {
            if (carro == null) {
                throw new IllegalArgumentException("Debe seleccionar un carro");
            }
            if (nuevaPlaca == null || nuevaPlaca.trim().isEmpty()) {
                throw new IllegalArgumentException("La placa es obligatoria");
            }
            if (marca == null || marca.trim().isEmpty()) {
                throw new IllegalArgumentException("La marca es obligatoria");
            }
            if (modelo == null || modelo.trim().isEmpty()) {
                throw new IllegalArgumentException("El modelo es obligatorio");
            }
            if (anio <= 0) {
                throw new IllegalArgumentException("El año no puede ser menor o igual a 0");
            }
            if (dueno == null) {
                throw new IllegalArgumentException("El dueño es obligatorio");
            }

            String placaLimpia = nuevaPlaca.trim().toUpperCase();
            for (Carro existente : carros) {
                if (existente != carro && placaLimpia.equalsIgnoreCase(existente.getPlaca())) {
                    throw new IllegalArgumentException("Ya existe otro carro con la placa " + placaLimpia);
                }
            }

            carro.setPlaca(placaLimpia);
            carro.setMarca(marca.trim());
            carro.setModelo(modelo.trim());
            carro.setAnio(anio);
            carro.setDueno(dueno);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al modificar carro: " + e.getMessage());
        }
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

    public List<Carro> obtenerCarrosDeCliente(Cliente cliente) {
        List<Carro> resultado = new ArrayList<>();
        if (cliente == null) {
            return resultado;
        }
        for (Carro c : carros) {
            if (c != null && cliente.equals(c.getDueno())) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public List<Carro> obtenerCarrosDeCliente(String cedula) {
        List<Carro> resultado = new ArrayList<>();
        if (cedula == null || cedula.trim().isEmpty()) {
            return resultado;
        }
        for (Carro c : carros) {
            if (c.getDueno() != null && cedula.trim().equalsIgnoreCase(c.getDueno().getCedula())) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public List<Carro> getCarros() {
        return new ArrayList<>(carros);
    }

    // -- Gestión de órdenes --

    public String generarSiguienteConsecutivo() {
        try {
            int maxNumero = 0;
            for (Orden o : ordenes) {
                if (o != null && o.getnConsecutivo() != null) {
                    String digitos = o.getnConsecutivo().replaceAll("\\D+", "");
                    if (!digitos.isEmpty()) {
                        int valor = Integer.parseInt(digitos);
                        if (valor > maxNumero) {
                            maxNumero = valor;
                        }
                    }
                }
            }
            return String.format("ORD-%04d", maxNumero + 1);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Error al calcular el siguiente consecutivo: " + e.getMessage());
        }
    }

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

            String consecutivo = generarSiguienteConsecutivo();
            Orden nuevaOrden = new Orden(
                    consecutivo,
                    fecha,
                    kilometraje.trim(),
                    problema.trim(),
                    EstadoOrden.RECIBIDA,
                    new ArrayList<>(),
                    carro,
                    carro.getDueno()
            );
            ordenes.add(nuevaOrden);
            return nuevaOrden;
        } catch (IllegalArgumentException | IllegalStateException e) {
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

    // -- Gestión de mecánicos y cuadrillas --

    public void registrarMecanico(Mecanico mecanico) {
        try {
            if (mecanico == null) {
                throw new IllegalArgumentException("El mecánico no puede ser nulo");
            }
            if (buscarMecanico(mecanico.getCodigo()) != null) {
                throw new IllegalArgumentException("Ya existe un mecánico con el código " + mecanico.getCodigo());
            }
            mecanicos.add(mecanico);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al registrar mecánico: " + e.getMessage());
        }
    }

    public Mecanico buscarMecanico(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        for (Mecanico m : mecanicos) {
            if (codigo.trim().equalsIgnoreCase(m.getCodigo())) {
                return m;
            }
        }
        return null;
    }

    public void modificarMecanico(String codigo, String nombre, Especialidad especialidad) {
        try {
            Mecanico mecanico = buscarMecanico(codigo);
            if (mecanico == null) {
                throw new IllegalArgumentException("No se encontró un mecánico con el código " + codigo);
            }
            if (nombre == null || nombre.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del mecánico es obligatorio");
            }
            if (especialidad == null) {
                throw new IllegalArgumentException("La especialidad es obligatoria");
            }
            mecanico.setEspecialidad(especialidad);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new IllegalStateException("Error al modificar mecánico: " + e.getMessage());
        }
    }

    public List<Mecanico> getMecanicos() {
        return new ArrayList<>(mecanicos);
    }

    public Cuadrilla crearCuadrilla(int numero) {
        try {
            if (buscarCuadrilla(numero) != null) {
                throw new IllegalArgumentException("Ya existe la cuadrilla #" + numero);
            }
            Cuadrilla nueva = new Cuadrilla(numero);
            cuadrillas.add(nueva);
            return nueva;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al crear cuadrilla: " + e.getMessage());
        }
    }

    public Cuadrilla buscarCuadrilla(int numero) {
        for (Cuadrilla c : cuadrillas) {
            if (c.getNumero() == numero) {
                return c;
            }
        }
        return null;
    }

    public void agregarMecanicoACuadrilla(Cuadrilla cuadrilla, Mecanico mecanico) {
        try {
            if (cuadrilla == null) {
                throw new IllegalArgumentException("Debe seleccionar una cuadrilla");
            }
            cuadrilla.agregarMecanico(mecanico);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al agregar mecánico a cuadrilla: " + e.getMessage());
        }
    }

    public void eliminarMecanicoDeCuadrilla(Cuadrilla cuadrilla, Mecanico mecanico) {
        try {
            if (cuadrilla == null) {
                throw new IllegalArgumentException("Debe seleccionar una cuadrilla");
            }
            cuadrilla.eliminarMecanico(mecanico);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al eliminar mecánico de cuadrilla: " + e.getMessage());
        }
    }

    public void trasladarMecanico(Cuadrilla origen, Cuadrilla destino, Mecanico mecanico) {
        try {
            if (origen == null) {
                throw new IllegalArgumentException("Debe seleccionar la cuadrilla de origen");
            }
            origen.trasladarMecanico(destino, mecanico);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new IllegalStateException("Error al trasladar mecánico: " + e.getMessage());
        }
    }

    public void deshacerCuadrilla(Cuadrilla cuadrilla) {
        try {
            if (cuadrilla == null) {
                throw new IllegalArgumentException("Debe seleccionar una cuadrilla");
            }
            cuadrilla.deshacer();
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al deshacer cuadrilla: " + e.getMessage());
        }
    }

    public double calcularHorasRealesMecanico(Mecanico mecanico) {
        try {
            if (mecanico == null) {
                throw new IllegalArgumentException("El mecánico no puede ser nulo");
            }
            double totalHoras = 0.0;
            for (Orden o : ordenes) {
                if (o != null && o.getEstado() != EstadoOrden.CANCELADA && o.getLineas() != null) {
                    for (LineaOrden linea : o.getLineas()) {
                        if (linea instanceof LineaManoObra lm && mecanico.equals(lm.getMecanico())) {
                            totalHoras += lm.getHorasTrabajadas();
                        }
                    }
                }
            }
            return totalHoras;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al calcular horas del mecánico: " + e.getMessage());
        }
    }

    public List<Repuesto> obtenerRepuestosPorAgotarse() {
        List<Repuesto> bajos = new ArrayList<>();
        for (Repuesto r : stockRepuestos) {
            if (r != null && r.getExistencias() < 5) {
                bajos.add(r);
            }
        }
        return bajos;
    }

    public List<Cuadrilla> getCuadrillas() {
        return new ArrayList<>(cuadrillas);
    }
}