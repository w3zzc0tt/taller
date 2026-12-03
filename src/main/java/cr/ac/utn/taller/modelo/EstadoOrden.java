package cr.ac.utn.taller.modelo;

public enum EstadoOrden {
    RECIBIDA("Recibida"),
    EN_PROCESO("En proceso"),
    LISTA("Lista"),
    ENTREGADA("Entregada"),
    CANCELADA("Cancelada");

    private final String descripcion;

    EstadoOrden(String descripcion) {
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