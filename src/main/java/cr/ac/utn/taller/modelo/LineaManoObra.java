package cr.ac.utn.taller.modelo;

public class LineaManoObra extends LineaOrden {
    private double horasTrabajadas;
    private Mecanico mecanico;
    private Cuadrilla cuadrilla;

    public LineaManoObra(String descripcion, double horasTrabajadas, Mecanico mecanico, Cuadrilla cuadrilla) {
        super(descripcion);
        this.horasTrabajadas = horasTrabajadas;
        this.mecanico = mecanico;
        this.cuadrilla = cuadrilla;
    }

    public Cuadrilla getCuadrilla() {
        return cuadrilla;
    }

    public double getCostoXHora() {
        return mecanico != null ? mecanico.getCostoXHora() : 12000.0;
    }

    public double getHorasTrabajadas() {
        return horasTrabajadas;
    }

    public void setHorasTrabajadas(double horasTrabajadas) {
        this.horasTrabajadas = horasTrabajadas;
    }

    public Mecanico getMecanico() {
        return mecanico;
    }

    public void setMecanico(Mecanico mecanico) {
        this.mecanico = mecanico;
    }

    @Override
    public double calcularSubTotal() {
        try {
            if (horasTrabajadas < 0) {
                throw new IllegalArgumentException("Horas reales invalidas");
            }
            return horasTrabajadas * getCostoXHora();
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(e.getMessage());
        }
    }
}