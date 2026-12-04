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
        return new ArrayList<>(mecanicos);
    }

    public void agregarMecanico(Mecanico mecanico) {
        if (mecanico == null) {
            throw new IllegalArgumentException("El mecanico no puede ser nulo");
        }
        if (mecanico.tieneCuadrilla()) {
            throw new IllegalArgumentException("El mecanico ya pertenece a una cuadrilla");
        }
        if (mecanicos.contains(mecanico)) {
            throw new IllegalArgumentException("El mecanico ya esta en la cuadrilla");
        }
        mecanicos.add(mecanico);
        mecanico.settTieneCuadrilla(true);
    }

    public void eliminarMecanico(Mecanico mecanico) {
        if (mecanico == null || !mecanicos.contains(mecanico)) {
            throw new IllegalArgumentException("El mecanico no existe en la cuadrilla");
        }
        mecanicos.remove(mecanico);
        mecanico.settTieneCuadrilla(false);
    }

    public void trasladarMecanico(Cuadrilla destino, Mecanico mecanico) {
        try {
            if (destino == null) {
                throw new IllegalArgumentException("La cuadrilla destino no puede ser nula");
            }
            if (this.numero == destino.getNumero()) {
                throw new IllegalArgumentException("La cuadrilla de origen y destino no pueden ser iguales");
            }
            eliminarMecanico(mecanico);
            destino.agregarMecanico(mecanico);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Error al trasladar mecanico: " + e.getMessage());
        }
    }

    public void deshacer() {
        for (Mecanico m : mecanicos) {
            m.settTieneCuadrilla(false);
        }
        mecanicos.clear();
    }
}
