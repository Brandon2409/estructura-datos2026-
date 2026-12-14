package Logistica.estructuras;

import Logistica.LogisticaException;

public class ArbolBinarioBusqueda<T extends Comparable<T>> {
    private NodoArbol<T> raiz;
    private int tamanio;

    public ArbolBinarioBusqueda() {
        this.raiz = null;
        this.tamanio = 0;
    }

    public int getTamanio() {
        return tamanio;
    }

    public boolean estaVacio() {
        return raiz == null;
    }

    public void insertar(T valor) throws LogisticaException {
        if (valor == null) {
            throw new LogisticaException("No se puede insertar un valor nulo en el arbol.");
        }
        raiz = insertarRecursivo(raiz, valor);
    }

    private NodoArbol<T> insertarRecursivo(NodoArbol<T> actual, T valor) throws LogisticaException {
        if (actual == null) {
            tamanio++;
            return new NodoArbol<>(valor);
        }

        int cmp = valor.compareTo(actual.dato);
        if (cmp < 0) {
            actual.izquierdo = insertarRecursivo(actual.izquierdo, valor);
        } else if (cmp > 0) {
            actual.derecho = insertarRecursivo(actual.derecho, valor);
        } else {
            throw new LogisticaException("Elemento duplicado en el arbol binario de busqueda.");
        }

        return actual;
    }

    public T buscar(T objetivo) {
        if (objetivo == null) {
            return null;
        }
        NodoArbol<T> actual = raiz;
        while (actual != null) {
            int cmp = objetivo.compareTo(actual.dato);
            if (cmp == 0) {
                return actual.dato;
            } else if (cmp < 0) {
                actual = actual.izquierdo;
            } else {
                actual = actual.derecho;
            }
        }
        return null;
    }

    public boolean contiene(T objetivo) {
        return buscar(objetivo) != null;
    }

    public void eliminar(T objetivo) {
        if (objetivo == null || raiz == null) {
            return;
        }
        raiz = eliminarRecursivo(raiz, objetivo);
    }

    private NodoArbol<T> eliminarRecursivo(NodoArbol<T> actual, T objetivo) {
        if (actual == null) {
            return null;
        }

        int cmp = objetivo.compareTo(actual.dato);
        if (cmp < 0) {
            actual.izquierdo = eliminarRecursivo(actual.izquierdo, objetivo);
        } else if (cmp > 0) {
            actual.derecho = eliminarRecursivo(actual.derecho, objetivo);
        } else {
            tamanio--;

            if (actual.izquierdo == null) {
                return actual.derecho;
            }
            if (actual.derecho == null) {
                return actual.izquierdo;
            }

            NodoArbol<T> sucesor = obtenerMinimo(actual.derecho);
            actual.dato = sucesor.dato;
            actual.derecho = eliminarMinimo(actual.derecho);
        }

        return actual;
    }

    private NodoArbol<T> obtenerMinimo(NodoArbol<T> nodo) {
        while (nodo.izquierdo != null) {
            nodo = nodo.izquierdo;
        }
        return nodo;
    }

    private NodoArbol<T> eliminarMinimo(NodoArbol<T> nodo) {
        if (nodo.izquierdo == null) {
            return nodo.derecho;
        }
        nodo.izquierdo = eliminarMinimo(nodo.izquierdo);
        return nodo;
    }

    public ListaDoble<T> recorridoPreorden() {
        ListaDoble<T> resultado = new ListaDoble<>();
        preordenRecursivo(raiz, resultado);
        return resultado;
    }

    private void preordenRecursivo(NodoArbol<T> actual, ListaDoble<T> resultado) {
        if (actual == null) {
            return;
        }
        resultado.agregarAlFinal(actual.dato);
        preordenRecursivo(actual.izquierdo, resultado);
        preordenRecursivo(actual.derecho, resultado);
    }

    public ListaDoble<T> recorridoInorden() {
        ListaDoble<T> resultado = new ListaDoble<>();
        inordenRecursivo(raiz, resultado);
        return resultado;
    }

    private void inordenRecursivo(NodoArbol<T> actual, ListaDoble<T> resultado) {
        if (actual == null) {
            return;
        }
        inordenRecursivo(actual.izquierdo, resultado);
        resultado.agregarAlFinal(actual.dato);
        inordenRecursivo(actual.derecho, resultado);
    }

    public ListaDoble<T> recorridoPostorden() {
        ListaDoble<T> resultado = new ListaDoble<>();
        postordenRecursivo(raiz, resultado);
        return resultado;
    }

    private void postordenRecursivo(NodoArbol<T> actual, ListaDoble<T> resultado) {
        if (actual == null) {
            return;
        }
        postordenRecursivo(actual.izquierdo, resultado);
        postordenRecursivo(actual.derecho, resultado);
        resultado.agregarAlFinal(actual.dato);
    }
}