package cr.ac.utn.taller.modelo;

public enum Especialidad {
    MOTOR("Motor"),
    FRENOS("Frenos"),
    ELECTRICIDAD("Electricidad"),
    SUSPENSION("Suspensión"),
    GENERAL("General");

    private final String descripcion;

    Especialidad(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}