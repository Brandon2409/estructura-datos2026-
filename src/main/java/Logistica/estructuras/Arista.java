package Logistica.estructuras;

public class Arista {
    public String origen;
    public String destino;
    public double peso;
    public Arista siguiente;

    public Arista(String origen, String destino, double peso) {
        this.origen = origen;
        this.destino = destino;
        this.peso = peso;
        this.siguiente = null;
    }
}