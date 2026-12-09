package cr.ac.utn.taller.modelo;

public class LineaManoObra extends LineaOrden {
    private final double TARIFA_POR_HORA = 12000f;
    private double horasTrabajadas;
    Mecanico mecanico;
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

    public double getTARIFA_POR_HORA() {
        return TARIFA_POR_HORA;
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
            return horasTrabajadas * TARIFA_POR_HORA;
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(e.getMessage());
        }
    }
}