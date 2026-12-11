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
    private Cliente dueno;

    public static final double IVA = 0.13;

    public Orden(String nConsecutivo, Date fecha, String kilometraje, String problema,
                 EstadoOrden estado, List<LineaOrden> lineas, Carro carro) {
        this(nConsecutivo, fecha, kilometraje, problema, estado, lineas, carro,
                carro != null ? carro.getDueno() : null);
    }

    public Orden(String nConsecutivo, Date fecha, String kilometraje, String problema,
                 EstadoOrden estado, List<LineaOrden> lineas, Carro carro, Cliente dueno) {
        this.nConsecutivo = nConsecutivo;
        this.fecha = fecha;
        this.kilometraje = kilometraje;
        this.problema = problema;
        this.estado = estado;
        this.lineas = lineas;
        this.carro = carro;
        this.dueno = dueno != null ? dueno : (carro != null ? carro.getDueno() : null);
    }

    public List<LineaOrden> getLineas() {
        return lineas;
    }

    public void setLineas(List<LineaOrden> lineas) {
        this.lineas = lineas;
    }

    public void setCarro(Carro carro) {
        this.carro = carro;
    }

    public Cliente getDueno() {
        return dueno != null ? dueno : (carro != null ? carro.getDueno() : null);
    }

    public void setDueno(Cliente dueno) {
        this.dueno = dueno;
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

    public String getProblema() {
        return problema;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public Carro getCarro() {
        return carro;
    }

    public void modificarDatos(String kilometraje, String problema) {
        // Solo se puede modificar mientras la orden está abierta
        if (estado != EstadoOrden.RECIBIDA && estado != EstadoOrden.EN_PROCESO) {
            throw new IllegalStateException("No se puede modificar una orden en estado " + estado);
        }
        if (kilometraje == null || kilometraje.isBlank()) {
            throw new IllegalArgumentException("El kilometraje es obligatorio");
        }
        if (problema == null || problema.isBlank()) {
            throw new IllegalArgumentException("La descripción del problema es obligatoria");
        }
        // Se asigna al final: si algo falla, la orden no queda modificada a medias
        this.kilometraje = kilometraje.trim();
        this.problema = problema.trim();
    }

    public void agregarLinea(LineaOrden linea) {
        try {
            if (linea == null) {
                throw new IllegalArgumentException("La linea no puede ser nula");
            }
            if (this.estado != EstadoOrden.RECIBIDA && this.estado != EstadoOrden.EN_PROCESO) {
                throw new IllegalStateException(
                        "No se pueden agregar lineas a una orden en estado " + this.estado
                );
            }
            if (lineas == null) {
                throw new IllegalStateException("La lista de lineas no esta inicializada");
            }

            if (linea instanceof LineaRepuesto lr) {
                if (lr.getRepuesto() == null) {
                    throw new IllegalArgumentException("El repuesto de la linea no puede ser nulo");
                }
                lr.getRepuesto().actualizarStock(-lr.getCantUnidad());
            }

            lineas.add(linea);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new IllegalStateException("Error al agregar linea: " + e.getMessage());
        }
    }

    public void quitarLinea(LineaOrden linea) {
        try {
            if (linea == null) {
                throw new IllegalArgumentException("La linea no puede ser nula");
            }
            if (this.estado != EstadoOrden.RECIBIDA && this.estado != EstadoOrden.EN_PROCESO) {
                throw new IllegalStateException(
                        "No se pueden quitar lineas a una orden en estado " + this.estado
                );
            }
            if (lineas == null || !lineas.contains(linea)) {
                throw new IllegalArgumentException("La linea no existe en la orden");
            }

            if (linea instanceof LineaRepuesto lr) {
                if (lr.getRepuesto() == null) {
                    throw new IllegalArgumentException("El repuesto de la linea no puede ser nulo");
                }
                lr.getRepuesto().actualizarStock(lr.getCantUnidad());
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
        try {
            return calcularSubtotal() * IVA;
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Error al calcular IVA: " + e.getMessage());
        }
    }

    public double calcularTotal() {
        try {
            return calcularSubtotal() + calcularIVA();
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Error al calcular total: " + e.getMessage());
        }
    }

    public void cambiarEstado(EstadoOrden nuevoEstado) {
        try {
            if (nuevoEstado == null) {
                throw new IllegalArgumentException("El nuevo estado no puede ser nulo");
            }
            if (nuevoEstado == EstadoOrden.CANCELADA) {
                cancelar();
                return;
            }
            if (this.estado == null) {
                throw new IllegalStateException("La orden no tiene un estado actual definido");
            }
            if (!esTransicionValida(this.estado, nuevoEstado)) {
                throw new IllegalStateException(
                        "Transición no permitida: de " + this.estado + " a " + nuevoEstado
                );
            }
            this.estado = nuevoEstado;
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new IllegalStateException("Error al cambiar estado: " + e.getMessage());
        }
    }

    public void cancelar() {
        try {
            if (this.estado == EstadoOrden.LISTA || this.estado == EstadoOrden.ENTREGADA) {
                throw new IllegalStateException(
                        "No se puede cancelar una orden en estado " + this.estado
                );
            }
            if (this.estado == EstadoOrden.CANCELADA) {
                throw new IllegalStateException("La orden ya está cancelada");
            }

            if (lineas != null) {
                for (LineaOrden linea : lineas) {
                    if (linea == null) {
                        throw new IllegalStateException("Existe una línea nula en la orden");
                    }
                    if (linea instanceof LineaRepuesto lr) {
                        lr.getRepuesto().actualizarStock(lr.getCantUnidad());
                    }
                }
            }

            this.estado = EstadoOrden.CANCELADA;
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Error al cancelar orden: " + e.getMessage());
        }
    }

    private boolean esTransicionValida(EstadoOrden actual, EstadoOrden siguiente) {
        return switch (actual) {
            case RECIBIDA -> siguiente == EstadoOrden.EN_PROCESO;
            case EN_PROCESO -> siguiente == EstadoOrden.LISTA;
            case LISTA -> siguiente == EstadoOrden.ENTREGADA;
            case ENTREGADA, CANCELADA -> false;
        };
    }
}