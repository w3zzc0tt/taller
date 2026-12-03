package cr.ac.utn.taller.modelo;

public class Mecanico {
    private String codigo;
    private String nombre;
    private Especialidad especialidad;
    private boolean tieneCuadrilla;
    private double costoXHora;

    public Mecanico(String codigo, String nombre, Especialidad especialidad, boolean tieneCuadrilla, double costoXHora) {
        try {
            if (codigo == null || codigo.trim().isEmpty()) {
                throw new IllegalArgumentException("El codigo del mecanico es obligatorio");
            }
            if (nombre == null || nombre.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del mecanico es obligatorio");
            }
            if (especialidad == null) {
                throw new IllegalArgumentException("La especialidad es obligatoria");
            }
            if (costoXHora < 0) {
                throw new IllegalArgumentException("El costo por hora no puede ser negativo");
            }
            this.codigo = codigo;
            this.nombre = nombre;
            this.especialidad = especialidad;
            this.tieneCuadrilla = tieneCuadrilla;
            this.costoXHora = costoXHora;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al crear mecanico: " + e.getMessage());
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(Especialidad especialidad) {
        if (especialidad == null) {
            throw new IllegalArgumentException("La especialidad no puede ser nula");
        }
        this.especialidad = especialidad;
    }

    public boolean tieneCuadrilla() {
        return tieneCuadrilla;
    }

    public void settTieneCuadrilla(boolean tieneCuadrilla) {
        this.tieneCuadrilla = tieneCuadrilla;
    }

    public double getCostoXHora() {
        return costoXHora;
    }

    public void setCostoXHora(double costoXHora) {
        if (costoXHora < 0) {
            throw new IllegalArgumentException("El costo por hora no puede ser negativo");
        }
        this.costoXHora = costoXHora;
    }
}


