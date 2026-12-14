package Logistica.estructuras;

import Logistica.LogisticaException;

public class Grafo {
    private static class Vertice {
        String nombre;
        Arista adyacentes;
        Vertice siguiente;

        Vertice(String nombre) {
            this.nombre = nombre;
            this.adyacentes = null;
            this.siguiente = null;
        }
    }

    private Vertice cabeza;
    private int numVertices;

    public Grafo() {
        this.cabeza = null;
        this.numVertices = 0;
    }

    public int getNumVertices() {
        return numVertices;
    }

    public boolean existeVertice(String nombre) {
        return buscarVertice(nombre) != null;
    }

    private Vertice buscarVertice(String nombre) {
        Vertice actual = cabeza;
        while (actual != null) {
            if (actual.nombre.equalsIgnoreCase(nombre)) {
                return actual;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public void agregarVertice(String nombre) {
        if (nombre == null || nombre.trim().isEmpty() || existeVertice(nombre)) {
            return;
        }
        Vertice nuevo = new Vertice(nombre.trim());
        nuevo.siguiente = cabeza;
        cabeza = nuevo;
        numVertices++;
    }

    public void agregarRuta(String origen, String destino, double peso, boolean bidireccional) throws LogisticaException {
        if (peso < 0) {
            throw new LogisticaException("El peso/distancia de la ruta no puede ser negativo.");
        }
        agregarVertice(origen);
        agregarVertice(destino);

        insertarArista(origen.trim(), destino.trim(), peso);
        if (bidireccional) {
            insertarArista(destino.trim(), origen.trim(), peso);
        }
    }

    private void insertarArista(String origen, String destino, double peso) {
        Vertice vOrigen = buscarVertice(origen);
        Arista actual = vOrigen.adyacentes;
        while (actual != null) {
            if (actual.destino.equalsIgnoreCase(destino)) {
                actual.peso = peso;
                return;
            }
            actual = actual.siguiente;
        }
        Arista nueva = new Arista(origen, destino, peso);
        nueva.siguiente = vOrigen.adyacentes;
        vOrigen.adyacentes = nueva;
    }

    public Arista getAdyacentes(String origen) {
        Vertice v = buscarVertice(origen);
        return (v != null) ? v.adyacentes : null;
    }

    public ListaDoble<String> obtenerVertices() {
        ListaDoble<String> lista = new ListaDoble<>();
        Vertice actual = cabeza;
        while (actual != null) {
            lista.agregarAlFinal(actual.nombre);
            actual = actual.siguiente;
        }
        return lista;
    }
}
