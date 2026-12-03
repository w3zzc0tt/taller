package cr.ac.utn.taller.modelo;

import java.util.Date;
import java.util.List;

public class Orden {
    private String nConsecutivo;
    private Date fecha;
    private String kilometraje;
    private String problema;
    private EstadoOrden estado;
    private List<LineaOrden> lineas;
    private Carro carro;

    public static final double IVA = 0.13;

    public Orden(String nConsecutivo, Date fecha, String kilometraje, String problema, EstadoOrden estado, List<LineaOrden> lineas, Carro carro) {
        this.nConsecutivo = nConsecutivo;
        this.fecha = fecha;
        this.kilometraje = kilometraje;
        this.problema = problema;
        this.estado = estado;
        this.lineas = lineas;
        this.carro = carro;
    }

    public String getnConsecutivo() {
        return nConsecutivo;
    }

    public void setnConsecutivo(String nConsecutivo) {
        this.nConsecutivo = nConsecutivo;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getKilometraje() {
        return kilometraje;
    }

    public void setKilometraje(String kilometraje) {
        this.kilometraje = kilometraje;
    }

    public String getProblema() {
        return problema;
    }

    public void setProblema(String problema) {
        this.problema = problema;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        this.estado = estado;
    }


    public void agregarLinea(LineaOrden linea) {
        try {
            if (this.estado == EstadoOrden.LISTA) {
                throw new IllegalStateException("No se pueden agregar lineas a una orden lista");
            }
            if (linea == null) {
                throw new IllegalArgumentException("La linea no puede ser nula");
            }
            lineas.add(linea);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new IllegalStateException("Error al agregar linea: " + e.getMessage());
        }
    }

    public void quitarLinea(LineaOrden linea) {
        try {
            if (this.estado == EstadoOrden.LISTA) {
                throw new IllegalStateException("No se pueden quitar lineas de una orden lista");
            }
            if (linea == null || !lineas.contains(linea)) {
                throw new IllegalArgumentException("La linea no existe en la orden");
            }
            lineas.remove(linea);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new IllegalStateException("Error al quitar linea: " + e.getMessage());
        }
    }

    public double calcularSubtotal() {
        try {
            double subtotal = 0.0;
            for (LineaOrden linea : lineas) {
                if (linea == null) {
                    throw new IllegalStateException("Existe una linea nula en la orden");
                }
                subtotal += linea.calcularSubTotal();
            }
            return subtotal;
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Error al calcular subtotal: " + e.getMessage());
        }
    }

    public double calcularIVA() {
        return 0.0;
    }

    public double calcularTotal() {
        return 0.0;
    }

    public void cambiarEstado(EstadoOrden nuevoEstado) {
    }

    public void cancelar() {
    }
}
