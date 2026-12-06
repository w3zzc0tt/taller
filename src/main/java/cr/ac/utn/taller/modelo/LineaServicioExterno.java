package cr.ac.utn.taller.modelo;

public class LineaServicioExterno extends LineaOrden {
    private String proveedor;
    private double costoProveedor;
    final double PORCENTAJE_RECARGO = 0.15f;

    public LineaServicioExterno(String descripcion, String proveedor, double costoProveedor) {
        super(descripcion);
        if (proveedor == null || proveedor.isBlank())
            throw new IllegalArgumentException("El proveedor es obligatorio");
        if (costoProveedor < 0)
            throw new IllegalArgumentException("El costo del proveedor no puede ser negativo");
        this.proveedor = proveedor;
        this.costoProveedor = costoProveedor;
    }

    public String getProveedor() {
        return proveedor;
    }

    public void setProveedor(String proveedor) {
        this.proveedor = proveedor;
    }

    public double getCostoProveedor() {
        return costoProveedor;
    }

    public void setCostoProveedor(double costoProveedor) {
        this.costoProveedor = costoProveedor;
    }

    @Override
    public double calcularSubTotal() {
        try {
            if (costoProveedor < 0) {
                throw new IllegalArgumentException("Costo de proveedor no puede ser menor a 0");
            }
            return costoProveedor + (costoProveedor * PORCENTAJE_RECARGO);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(e.getMessage());
        }


    }
}
