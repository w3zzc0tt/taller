package cr.ac.utn.taller.modelo;

public class Mecanico {
    private String codigo;
    private String nombre;
    private Especialidad especialidad;
    private boolean tieneCuadrilla;
    private final double costoXHora = 12000.0;

    public Mecanico(String codigo, String nombre, Especialidad especialidad, boolean tieneCuadrilla) {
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
            this.codigo = codigo;
            this.nombre = nombre;
            this.especialidad = especialidad;
            this.tieneCuadrilla = tieneCuadrilla;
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
        try {
            if (especialidad == null) {
                throw new IllegalArgumentException("La especialidad no puede ser nula");
            }
            this.especialidad = especialidad;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al actualizar especialidad: " + e.getMessage());
        }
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
}