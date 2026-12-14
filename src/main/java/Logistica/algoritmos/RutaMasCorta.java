package Logistica.algoritmos;

import Logistica.LogisticaException;
import Logistica.estructuras.Arista;
import Logistica.estructuras.Grafo;
import Logistica.estructuras.ListaDoble;
import Logistica.estructuras.Pila;

public class RutaMasCorta {

    public static class ResultadoRuta {
        public final ListaDoble<String> camino;
        public final double distanciaTotal;

        public ResultadoRuta(ListaDoble<String> camino, double distanciaTotal) {
            this.camino = camino;
            this.distanciaTotal = distanciaTotal;
        }
    }

    public static ResultadoRuta calcularDijkstra(Grafo grafo, String origen, String destino) throws LogisticaException {
        if (grafo == null || !grafo.existeVertice(origen) || !grafo.existeVertice(destino)) {
            throw new LogisticaException("Origen o destino inexistente en el grafo de rutas.");
        }

        ListaDoble<String> vertices = grafo.obtenerVertices();
        int n = vertices.tamanio();

        String[] nombres = new String[n];
        double[] dist = new double[n];
        String[] previo = new String[n];
        boolean[] visitado = new boolean[n];

        int idxOrigen = -1;
        int idxDestino = -1;

        for (int i = 0; i < n; i++) {
            nombres[i] = vertices.obtener(i);
            dist[i] = Double.POSITIVE_INFINITY;
            previo[i] = null;
            visitado[i] = false;
            if (nombres[i].equalsIgnoreCase(origen.trim())) {
                idxOrigen = i;
            }
            if (nombres[i].equalsIgnoreCase(destino.trim())) {
                idxDestino = i;
            }
        }

        dist[idxOrigen] = 0.0;

        for (int iter = 0; iter < n; iter++) {
            int u = -1;
            double minDist = Double.POSITIVE_INFINITY;
            for (int i = 0; i < n; i++) {
                if (!visitado[i] && dist[i] < minDist) {
                    minDist = dist[i];
                    u = i;
                }
            }

            if (u == -1 || dist[u] == Double.POSITIVE_INFINITY) {
                break;
            }

            visitado[u] = true;
            if (u == idxDestino) {
                break;
            }

            Arista arista = grafo.getAdyacentes(nombres[u]);
            while (arista != null) {
                int v = buscarIndice(nombres, arista.destino);
                if (v != -1 && !visitado[v]) {
                    double nuevaDist = dist[u] + arista.peso;
                    if (nuevaDist < dist[v]) {
                        dist[v] = nuevaDist;
                        previo[v] = nombres[u];
                    }
                }
                arista = arista.siguiente;
            }
        }

        if (dist[idxDestino] == Double.POSITIVE_INFINITY) {
            throw new LogisticaException("No existe una ruta disponible entre " + origen + " y " + destino + ".");
        }

        Pila<String> pilaCamino = new Pila<>();
        String actual = nombres[idxDestino];
        while (actual != null) {
            pilaCamino.apilar(actual);
            int idxActual = buscarIndice(nombres, actual);
            actual = (idxActual != -1) ? previo[idxActual] : null;
        }

        ListaDoble<String> caminoOrdenado = new ListaDoble<>();
        while (!pilaCamino.estaVacia()) {
            caminoOrdenado.agregarAlFinal(pilaCamino.desapilar());
        }

        return new ResultadoRuta(caminoOrdenado, dist[idxDestino]);
    }

    private static int buscarIndice(String[] nombres, String objetivo) {
        for (int i = 0; i < nombres.length; i++) {
            if (nombres[i].equalsIgnoreCase(objetivo)) {
                return i;
            }
        }
        return -1;
    }
}
