package Logistica.estructuras;

public class EntradaHash<K, V> {
    public K clave;
    public V valor;
    public EntradaHash<K, V> siguiente;

    public EntradaHash(K clave, V valor) {
        this.clave = clave;
        this.valor = valor;
        this.siguiente = null;
    }
}