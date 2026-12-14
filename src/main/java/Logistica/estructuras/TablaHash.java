package Logistica.estructuras;

public class TablaHash<K, V> {
    private EntradaHash<K, V>[] tabla;
    private int capacidad;
    private int tamanio;

    @SuppressWarnings("unchecked")
    public TablaHash(int capacidad) {
        this.capacidad = capacidad;
        this.tabla = new EntradaHash[capacidad];
        this.tamanio = 0;
    }

    private int indice(K clave) {
        return Math.abs(clave.hashCode()) % capacidad;
    }

    public int tamanio() {
        return tamanio;
    }

    public void poner(K clave, V valor) {
        int idx = indice(clave);
        EntradaHash<K, V> actual = tabla[idx];

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                actual.valor = valor;
                return;
            }
            actual = actual.siguiente;
        }

        EntradaHash<K, V> nueva = new EntradaHash<>(clave, valor);
        nueva.siguiente = tabla[idx];
        tabla[idx] = nueva;
        tamanio++;
    }

    public V obtener(K clave) {
        int idx = indice(clave);
        EntradaHash<K, V> actual = tabla[idx];

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                return actual.valor;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    public boolean contiene(K clave) {
        return obtener(clave) != null;
    }

    public boolean eliminar(K clave) {
        int idx = indice(clave);
        EntradaHash<K, V> actual = tabla[idx];
        EntradaHash<K, V> anterior = null;

        while (actual != null) {
            if (actual.clave.equals(clave)) {
                if (anterior == null) {
                    tabla[idx] = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }
                tamanio--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    public ListaDoble<V> valores() {
        ListaDoble<V> lista = new ListaDoble<>();
        for (int i = 0; i < capacidad; i++) {
            EntradaHash<K, V> actual = tabla[i];
            while (actual != null) {
                lista.agregarAlFinal(actual.valor);
                actual = actual.siguiente;
            }
        }
        return lista;
    }
}
