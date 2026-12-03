package cr.ac.utn.taller.modelo;

import java.util.List;
import java.util.ArrayList;

public class Cuadrilla {
    private int numero;
    private List<Mecanico> mecanicos;

    public Cuadrilla(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El numero de cuadrilla debe ser mayor que 0");
        }
        this.numero = numero;
        this.mecanicos = new ArrayList<>();
    }

    public int getNumero() {
        return numero;
    }

    public List<Mecanico> getMecanicos() {
        return mecanicos;
    }

    public void agregarMecanico(Mecanico mecanico) {
        if (mecanico == null) {
            throw new IllegalArgumentException("El mecanico no puede ser nulo");
        }
        if (mecanicos.contains(mecanico)) {
            throw new IllegalArgumentException("El mecanico ya esta en la cuadrilla");
        }
        mecanicos.add(mecanico);
    }

    public void eliminarMecanico(Mecanico mecanico) {
        if (mecanico == null || !mecanicos.contains(mecanico)) {
            throw new IllegalArgumentException("El mecanico no existe en la cuadrilla");
        }
        mecanicos.remove(mecanico);
    }

    public void trasladarMecanico(int cOrigen, int cDestino, Mecanico mecanico) {
        try {
            if (this.numero != cOrigen) {
                throw new IllegalArgumentException("Esta cuadrilla no corresponde al origen indicado");
            }
            if (cOrigen == cDestino) {
                throw new IllegalArgumentException("La cuadrilla de origen y destino no pueden ser iguales");
            }
            eliminarMecanico(mecanico);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al trasladar mecanico: " + e.getMessage());
        }
    }
}
