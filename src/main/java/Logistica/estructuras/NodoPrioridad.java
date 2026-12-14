package Logistica.estructuras;

public class NodoPrioridad<T> {
    public T dato;
    public int prioridad;
    public NodoPrioridad<T> siguiente;

    public NodoPrioridad(T dato, int prioridad) {
        this.dato = dato;
        this.prioridad = prioridad;
        this.siguiente = null;
    }
}