package cr.ac.utn.taller.modelo;

public class Carro {
    private String placa;
    private String marca;
    private String modelo;
    private int anio;
    private Cliente dueno;

    public Carro(String placa, String marca, String modelo, int anio, Cliente dueno) {
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.dueno = dueno;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        if (anio <= 0)
            throw new IllegalArgumentException("El año no puede ser menor o igual a 0");
        this.anio = anio;
    }

    public Cliente getDueno() {
        return dueno;
    }

    public void setDueno(Cliente dueno) {
        this.dueno = dueno;
    }

    public void cambiarDueno(Cliente nuevoDueno){
        this.dueno = nuevoDueno;
    }
}
