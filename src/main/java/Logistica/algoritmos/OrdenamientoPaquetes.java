package Logistica.algoritmos;

import Logistica.LogisticaException;
import Logistica.estructuras.ListaDoble;
import Logistica.modelos.Paquete;

public class OrdenamientoPaquetes {

    public static Paquete[] aArreglo(ListaDoble<Paquete> lista) throws LogisticaException {
        if (lista == null) {
            throw new LogisticaException("La lista de paquetes no puede ser nula.");
        }
        int n = lista.tamanio();
        Paquete[] arreglo = new Paquete[n];
        for (int i = 0; i < n; i++) {
            arreglo[i] = lista.obtener(i);
        }
        return arreglo;
    }

    // Ordenamiento por seleccion (por peso)
    public static void ordenarPorPeso(Paquete[] paquetes, boolean ascendente) throws LogisticaException {
        if (paquetes == null) {
            throw new LogisticaException("El arreglo de paquetes no puede ser nulo.");
        }
        int n = paquetes.length;
        for (int i = 0; i < n - 1; i++) {
            int indiceExtremo = i;
            for (int j = i + 1; j < n; j++) {
                boolean esMejor = ascendente
                        ? paquetes[j].getPeso() < paquetes[indiceExtremo].getPeso()
                        : paquetes[j].getPeso() > paquetes[indiceExtremo].getPeso();
                if (esMejor) {
                    indiceExtremo = j;
                }
            }
            if (indiceExtremo != i) {
                Paquete temp = paquetes[i];
                paquetes[i] = paquetes[indiceExtremo];
                paquetes[indiceExtremo] = temp;
            }
        }
    }

    // Ordenamiento por insercion (por peso)
    public static void insercionPorPeso(Paquete[] paquetes, boolean ascendente) throws LogisticaException {
        if (paquetes == null) {
            throw new LogisticaException("El arreglo de paquetes no puede ser nulo.");
        }
        for (int i = 1; i < paquetes.length; i++) {
            Paquete clave = paquetes[i];
            int j = i - 1;
            while (j >= 0) {
                boolean desplazar = ascendente
                        ? paquetes[j].getPeso() > clave.getPeso()
                        : paquetes[j].getPeso() < clave.getPeso();
                if (!desplazar) {
                    break;
                }
                paquetes[j + 1] = paquetes[j];
                j--;
            }
            paquetes[j + 1] = clave;
        }
    }

    // Ordenamiento QuickSort (por peso)
    public static void quickSortPorPeso(Paquete[] paquetes, boolean ascendente) throws LogisticaException {
        if (paquetes == null) {
            throw new LogisticaException("El arreglo de paquetes no puede ser nulo.");
        }
        if (paquetes.length <= 1) {
            return;
        }
        quickSortRecursivo(paquetes, 0, paquetes.length - 1, ascendente);
    }

    private static void quickSortRecursivo(Paquete[] paquetes, int bajo, int alto, boolean ascendente) {
        if (bajo >= alto) {
            return;
        }
        int indiceParticion = particionar(paquetes, bajo, alto, ascendente);
        quickSortRecursivo(paquetes, bajo, indiceParticion - 1, ascendente);
        quickSortRecursivo(paquetes, indiceParticion + 1, alto, ascendente);
    }

    private static int particionar(Paquete[] paquetes, int bajo, int alto, boolean ascendente) {
        double pivote = paquetes[alto].getPeso();
        int i = bajo - 1;

        for (int j = bajo; j < alto; j++) {
            boolean cumple = ascendente
                    ? paquetes[j].getPeso() <= pivote
                    : paquetes[j].getPeso() >= pivote;
            if (cumple) {
                i++;
                Paquete temp = paquetes[i];
                paquetes[i] = paquetes[j];
                paquetes[j] = temp;
            }
        }

        Paquete temp = paquetes[i + 1];
        paquetes[i + 1] = paquetes[alto];
        paquetes[alto] = temp;
        return i + 1;
    }
}
