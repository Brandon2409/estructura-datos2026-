package Logistica.algoritmos;

import Logistica.LogisticaException;
import Logistica.estructuras.ArbolBinarioBusqueda;
import Logistica.estructuras.Cola;
import Logistica.estructuras.ColaPrioridad;
import Logistica.estructuras.Grafo;
import Logistica.estructuras.ListaDoble;
import Logistica.estructuras.Pila;
import Logistica.estructuras.TablaHash;
import Logistica.modelos.EstadoEnvio;
import Logistica.modelos.Paquete;
import Logistica.modelos.Prioridad;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class GestorLogistica {

    private static class CambioPaquete {
        final String tipo; // "ACTUALIZAR", "ELIMINAR", "DESPACHO"
        final Paquete estadoAnterior;

        CambioPaquete(String tipo, Paquete estadoAnterior) {
            this.tipo = tipo;
            this.estadoAnterior = estadoAnterior != null ? new Paquete(estadoAnterior) : null;
        }
    }

    private final TablaHash<String, Paquete> registroPaquetes;
    private final ArbolBinarioBusqueda<Paquete> indicePaquetes;
    private final Cola<Paquete> colaNormal;
    private final ColaPrioridad<Paquete> colaUrgente;
    private final Pila<Paquete> historialDespachados;
    private final Pila<CambioPaquete> historialModificaciones;
    private final ListaDoble<String> registroOperaciones;
    private final Grafo mapaRutas;
    private double distanciaAcumuladaRutas;

    public GestorLogistica(int capacidadHash) {
        this.registroPaquetes = new TablaHash<>(capacidadHash);
        this.indicePaquetes = new ArbolBinarioBusqueda<>();
        this.colaNormal = new Cola<>();
        this.colaUrgente = new ColaPrioridad<>();
        this.historialDespachados = new Pila<>();
        this.historialModificaciones = new Pila<>();
        this.registroOperaciones = new ListaDoble<>();
        this.mapaRutas = new Grafo();
        this.distanciaAcumuladaRutas = 0.0;
    }

    public void registrarCentro(String centro) throws LogisticaException {
        if (centro == null || centro.trim().isEmpty()) {
            throw new LogisticaException("El nombre del centro de distribucion no puede estar vacio.");
        }
        mapaRutas.agregarVertice(centro.trim());
        registroOperaciones.agregarAlFinal("Centro registrado: " + centro.trim());
    }

    public ListaDoble<String> obtenerCentros() {
        return mapaRutas.obtenerVertices();
    }

    public int getNumCentros() {
        return mapaRutas.getNumVertices();
    }

    public void registrarRuta(String origen, String destino, double distancia, boolean bidireccional) throws LogisticaException {
        if (distancia <= 0) {
            throw new LogisticaException("La distancia de la ruta debe ser mayor a cero.");
        }
        mapaRutas.agregarRuta(origen, destino, distancia, bidireccional);
        distanciaAcumuladaRutas += bidireccional ? distancia * 2.0 : distancia;
        registroOperaciones.agregarAlFinal("Ruta registrada: " + origen + " -> " + destino + " (" + distancia + " km)");
    }

    public void registrarPaquete(Paquete paquete) throws LogisticaException {
        if (paquete == null) {
            throw new LogisticaException("El paquete no puede ser nulo.");
        }
        if (paquete.getId() == null || paquete.getId().trim().isEmpty()) {
            throw new LogisticaException("El ID del paquete es obligatorio.");
        }
        if (paquete.getPeso() <= 0) {
            throw new LogisticaException("El peso del paquete debe ser mayor a cero.");
        }
        if (registroPaquetes.contiene(paquete.getId())) {
            throw new LogisticaException("Ya existe un paquete con el ID: " + paquete.getId());
        }

        registroPaquetes.poner(paquete.getId(), paquete);
        indicePaquetes.insertar(paquete);

        if (paquete.getPrioridad() == Prioridad.ALTA) {
            colaUrgente.encolar(paquete, paquete.getPrioridad().getNivel());
        } else {
            colaNormal.encolar(paquete);
        }

        registroOperaciones.agregarAlFinal("Paquete registrado: " + paquete.getId());
    }

    public Paquete buscarPorId(String id) {
        if (id == null) {
            return null;
        }
        return registroPaquetes.obtener(id);
    }

    public void actualizarPaquete(String id, String remitente, String destinatario, String origen,
                                  String destino, double peso, Prioridad prioridad, EstadoEnvio estado) throws LogisticaException {
        Paquete actual = buscarPorId(id);
        if (actual == null) {
            throw new LogisticaException("No se encontro ningun paquete con el ID: " + id);
        }
        if (peso <= 0) {
            throw new LogisticaException("El peso del paquete debe ser mayor a cero.");
        }

        historialModificaciones.apilar(new CambioPaquete("ACTUALIZAR", actual));

        actual.setRemitente(remitente);
        actual.setDestinatario(destinatario);
        actual.setOrigen(origen);
        actual.setDestino(destino);
        actual.setPeso(peso);
        actual.setPrioridad(prioridad);
        actual.setEstado(estado);

        registroOperaciones.agregarAlFinal("Paquete actualizado: " + id);
    }

    public void eliminarPaquete(String id) throws LogisticaException {
        Paquete actual = buscarPorId(id);
        if (actual == null) {
            throw new LogisticaException("No se encontro ningun paquete con el ID: " + id);
        }

        historialModificaciones.apilar(new CambioPaquete("ELIMINAR", actual));
        registroPaquetes.eliminar(id);
        indicePaquetes.eliminar(actual);
        registroOperaciones.agregarAlFinal("Paquete eliminado: " + id);
    }

    public Paquete despacharSiguiente() throws LogisticaException {
        Paquete siguiente = null;
        if (!colaUrgente.estaVacia()) {
            siguiente = colaUrgente.desencolar();
        } else if (!colaNormal.estaVacia()) {
            siguiente = colaNormal.desencolar();
        } else {
            throw new LogisticaException("No hay paquetes pendientes por despachar.");
        }

        historialModificaciones.apilar(new CambioPaquete("DESPACHO", siguiente));
        siguiente.setEstado(EstadoEnvio.EN_TRANSITO);
        historialDespachados.apilar(siguiente);
        registroOperaciones.agregarAlFinal("Paquete despachado: " + siguiente.getId());
        return siguiente;
    }

    public Paquete deshacerUltimoDespacho() throws LogisticaException {
        Paquete ultimo = historialDespachados.desapilar();
        ultimo.setEstado(EstadoEnvio.PENDIENTE);
        if (ultimo.getPrioridad() == Prioridad.ALTA) {
            colaUrgente.encolar(ultimo, ultimo.getPrioridad().getNivel());
        } else {
            colaNormal.encolar(ultimo);
        }
        registroOperaciones.agregarAlFinal("Despacho revertido: " + ultimo.getId());
        return ultimo;
    }

    public String deshacerUltimaModificacion() throws LogisticaException {
        if (historialModificaciones.estaVacia()) {
            throw new LogisticaException("No hay modificaciones registradas para deshacer.");
        }

        CambioPaquete cambio = historialModificaciones.desapilar();
        Paquete respaldo = cambio.estadoAnterior;

        if ("ACTUALIZAR".equals(cambio.tipo)) {
            Paquete actual = buscarPorId(respaldo.getId());
            if (actual != null) {
                actual.setRemitente(respaldo.getRemitente());
                actual.setDestinatario(respaldo.getDestinatario());
                actual.setOrigen(respaldo.getOrigen());
                actual.setDestino(respaldo.getDestino());
                actual.setPeso(respaldo.getPeso());
                actual.setPrioridad(respaldo.getPrioridad());
                actual.setEstado(respaldo.getEstado());
            }
            registroOperaciones.agregarAlFinal("Se deshizo actualizacion de: " + respaldo.getId());
            return "Se revirtio la actualizacion del paquete " + respaldo.getId();
        }

        if ("ELIMINAR".equals(cambio.tipo)) {
            registroPaquetes.poner(respaldo.getId(), respaldo);
            indicePaquetes.insertar(respaldo);
            if (respaldo.getPrioridad() == Prioridad.ALTA) {
                colaUrgente.encolar(respaldo, respaldo.getPrioridad().getNivel());
            } else {
                colaNormal.encolar(respaldo);
            }
            registroOperaciones.agregarAlFinal("Se restauro paquete eliminado: " + respaldo.getId());
            return "Se restauro el paquete eliminado " + respaldo.getId();
        }

        if ("DESPACHO".equals(cambio.tipo)) {
            Paquete actual = buscarPorId(respaldo.getId());
            if (actual != null) {
                actual.setEstado(respaldo.getEstado());
            }
            registroOperaciones.agregarAlFinal("Se deshizo despacho de: " + respaldo.getId());
            return "Se revirtio el despacho del paquete " + respaldo.getId();
        }

        return "Sin cambios aplicados.";
    }

    public RutaMasCorta.ResultadoRuta calcularMejorRuta(String origen, String destino) throws LogisticaException {
        return RutaMasCorta.calcularDijkstra(mapaRutas, origen, destino);
    }

    public Paquete[] listarOrdenadosPorPeso(boolean ascendente, String algoritmo) throws LogisticaException {
        ListaDoble<Paquete> todos = registroPaquetes.valores();
        Paquete[] arreglo = OrdenamientoPaquetes.aArreglo(todos);

        if ("INSERCION".equalsIgnoreCase(algoritmo)) {
            OrdenamientoPaquetes.insercionPorPeso(arreglo, ascendente);
        } else if ("QUICKSORT".equalsIgnoreCase(algoritmo)) {
            OrdenamientoPaquetes.quickSortPorPeso(arreglo, ascendente);
        } else {
            OrdenamientoPaquetes.ordenarPorPeso(arreglo, ascendente);
        }
        return arreglo;
    }

    public ListaDoble<Paquete> recorridoPreorden() {
        return indicePaquetes.recorridoPreorden();
    }

    public ListaDoble<Paquete> recorridoInorden() {
        return indicePaquetes.recorridoInorden();
    }

    public ListaDoble<Paquete> recorridoPostorden() {
        return indicePaquetes.recorridoPostorden();
    }

    public ListaDoble<String> getHistorialOperaciones() {
        return registroOperaciones;
    }

    public String generarEstadisticas() throws LogisticaException {
        ListaDoble<Paquete> todos = registroPaquetes.valores();
        int pendientes = 0;
        int enTransito = 0;
        int entregados = 0;
        int cancelados = 0;
        int urgentes = 0;

        for (int i = 0; i < todos.tamanio(); i++) {
            Paquete p = todos.obtener(i);
            if (p.getPrioridad() == Prioridad.ALTA) {
                urgentes++;
            }
            if (p.getEstado() == EstadoEnvio.PENDIENTE) {
                pendientes++;
            } else if (p.getEstado() == EstadoEnvio.EN_TRANSITO) {
                enTransito++;
            } else if (p.getEstado() == EstadoEnvio.ENTREGADO) {
                entregados++;
            } else if (p.getEstado() == EstadoEnvio.CANCELADO) {
                cancelados++;
            }
        }

        return "=== ESTADISTICAS DEL SISTEMA ===\n"
                + "Total de paquetes: " + todos.tamanio() + "\n"
                + "Pendientes: " + pendientes + "\n"
                + "En transito: " + enTransito + "\n"
                + "Entregados: " + entregados + "\n"
                + "Cancelados: " + cancelados + "\n"
                + "Urgentes (Prioridad ALTA): " + urgentes + "\n"
                + "Distancia total registrada en rutas: " + distanciaAcumuladaRutas + " km";
    }

    public void guardarInformacion(String rutaArchivo) throws LogisticaException {
        ListaDoble<Paquete> todos = registroPaquetes.valores();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            bw.write("TOTAL_PAQUETES;" + todos.tamanio());
            bw.newLine();
            for (int i = 0; i < todos.tamanio(); i++) {
                Paquete p = todos.obtener(i);
                bw.write("PAQUETE;" + p.getId() + ";" + p.getRemitente() + ";" + p.getDestinatario()
                        + ";" + p.getOrigen() + ";" + p.getDestino() + ";" + p.getPeso()
                        + ";" + p.getPrioridad().name() + ";" + p.getEstado().name());
                bw.newLine();
            }
            registroOperaciones.agregarAlFinal("Informacion guardada en: " + rutaArchivo);
        } catch (IOException e) {
            throw new LogisticaException("Error al guardar informacion en archivo: " + e.getMessage());
        }
    }

    public void cargarInformacion(String rutaArchivo) throws LogisticaException {
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty() || linea.startsWith("TOTAL_PAQUETES;")) {
                    continue;
                }
                if (linea.startsWith("PAQUETE;")) {
                    String[] partes = linea.split(";");
                    if (partes.length == 9) {
                        String id = partes[1];
                        String remitente = partes[2];
                        String destinatario = partes[3];
                        String origen = partes[4];
                        String destino = partes[5];
                        double peso = Double.parseDouble(partes[6]);
                        Prioridad prioridad = Prioridad.valueOf(partes[7]);
                        EstadoEnvio estado = EstadoEnvio.valueOf(partes[8]);

                        if (!registroPaquetes.contiene(id)) {
                            registrarPaquete(new Paquete(id, remitente, destinatario, origen, destino, peso, prioridad, estado));
                        }
                    }
                }
            }
            registroOperaciones.agregarAlFinal("Informacion cargada desde: " + rutaArchivo);
        } catch (IOException e) {
            throw new LogisticaException("Error al cargar informacion desde archivo: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new LogisticaException("Formato invalido en archivo de persistencia: " + e.getMessage());
        }
    }
}