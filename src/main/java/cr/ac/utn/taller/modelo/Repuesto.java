package cr.ac.utn.taller.modelo;

public class Repuesto {
    private String codigo;
    private String descripcion;
    private double precioUnitario;
    private int existencias;

    public Repuesto(String codigo, String descripcion, double precioUnitario, int existencias) {
        try {
            if (codigo == null || codigo.trim().isEmpty()) {
                throw new IllegalArgumentException("El codigo del repuesto es obligatorio");
            }
            if (descripcion == null || descripcion.trim().isEmpty()) {
                throw new IllegalArgumentException("La descripcion del repuesto es obligatoria");
            }
            if (precioUnitario < 0) {
                throw new IllegalArgumentException("El precio unitario no puede ser negativo");
            }
            if (existencias < 0) {
                throw new IllegalArgumentException("Las existencias no pueden ser negativas");
            }
            this.codigo = codigo;
            this.descripcion = descripcion;
            this.precioUnitario = precioUnitario;
            this.existencias = existencias;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al crear repuesto: " + e.getMessage());
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(double nuevoPrecio) {
        try {
            if (nuevoPrecio < 0) {
                throw new IllegalArgumentException("El precio unitario no puede ser negativo");
            }
            this.precioUnitario = nuevoPrecio;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al actualizar precio: " + e.getMessage());
        }
    }

    public int getExistencias() {
        return existencias;
    }

    public void actualizarStock(int cambio) {
        try {
            int nuevoStock = this.existencias + cambio;
            if (nuevoStock < 0) {
                throw new IllegalArgumentException("No hay suficientes existencias disponibles");
            }
            this.existencias = nuevoStock;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al actualizar stock: " + e.getMessage());
        }
    }
}
