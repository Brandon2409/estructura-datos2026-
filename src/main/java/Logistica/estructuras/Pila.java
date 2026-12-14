package Logistica.estructuras;

import Logistica.LogisticaException;

public class Pila<T> {
    private Nodo<T> cima;
    private int tamanio;

    public Pila() {
        this.cima = null;
        this.tamanio = 0;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int tamanio() {
        return tamanio;
    }

    public Nodo<T> getCima() {
        return cima;
    }

    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.siguiente = cima;
        cima = nuevo;
        tamanio++;
    }

    public T desapilar() throws LogisticaException {
        if (estaVacia()) {
            throw new LogisticaException("La pila está vacía.");
        }
        T dato = cima.dato;
        cima = cima.siguiente;
        tamanio--;
        return dato;
    }

    public T verCima() throws LogisticaException {
        if (estaVacia()) {
            throw new LogisticaException("La pila está vacía.");
        }
        return cima.dato;
    }
}