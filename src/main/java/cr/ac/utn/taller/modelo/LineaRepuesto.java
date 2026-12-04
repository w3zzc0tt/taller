package cr.ac.utn.taller.modelo;

public class LineaRepuesto extends LineaOrden {
    Repuesto repuesto;
    int cantUnidad;
    private double precioUnidad;

    public LineaRepuesto(String descripcion, Repuesto repuesto, int cantUnidad, double precioUnidad) {
        super(descripcion);
        this.repuesto = repuesto;
        this.cantUnidad = cantUnidad;
        this.precioUnidad = precioUnidad;
    }

    @Override
    public double calcularSubTotal() {
        return cantUnidad * precioUnidad;
    }

    public Repuesto getRepuesto() {
        return repuesto;
    }

    public int getCantUnidad() {
        return cantUnidad;
    }

    public double getPrecioUnidad() {
        return precioUnidad;
    }
}
