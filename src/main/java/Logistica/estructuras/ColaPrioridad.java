package Logistica.estructuras;

import Logistica.LogisticaException;

public class ColaPrioridad<T> {
    private NodoPrioridad<T> frente;
    private int tamanio;

    public ColaPrioridad() {
        this.frente = null;
        this.tamanio = 0;
    }

    public boolean estaVacia() {
        return frente == null;
    }

    public int tamanio() {
        return tamanio;
    }

    public NodoPrioridad<T> getFrente() {
        return frente;
    }

    public void encolar(T dato, int prioridad) {
        NodoPrioridad<T> nuevo = new NodoPrioridad<>(dato, prioridad);

        if (estaVacia() || prioridad < frente.prioridad) {
            nuevo.siguiente = frente;
            frente = nuevo;
        } else {
            NodoPrioridad<T> actual = frente;
            while (actual.siguiente != null && actual.siguiente.prioridad <= prioridad) {
                actual = actual.siguiente;
            }
            nuevo.siguiente = actual.siguiente;
            actual.siguiente = nuevo;
        }
        tamanio++;
    }

    public T desencolar() throws LogisticaException {
        if (estaVacia()) {
            throw new LogisticaException("La cola de prioridad está vacía.");
        }
        T dato = frente.dato;
        frente = frente.siguiente;
        tamanio--;
        return dato;
    }

    public T verFrente() throws LogisticaException {
        if (estaVacia()) {
            throw new LogisticaException("La cola de prioridad está vacía.");
        }
        return frente.dato;
    }
}
