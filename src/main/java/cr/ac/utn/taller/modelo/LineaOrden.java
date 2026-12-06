package cr.ac.utn.taller.modelo;

public abstract class LineaOrden {
    private String descripcion;

    public LineaOrden(String descripcion) {
        this.descripcion = descripcion;
    }

    public abstract double calcularSubTotal();

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
