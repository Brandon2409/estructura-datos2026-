package Logistica.algoritmos;

import Logistica.LogisticaException;
import Logistica.estructuras.ListaDoble;
import Logistica.modelos.EstadoEnvio;
import Logistica.modelos.Paquete;
import Logistica.modelos.Prioridad;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class ConsolaLogistica {
    private final GestorLogistica gestor;
    private final BufferedReader reader;
    private final String archivoPorDefecto;

    public ConsolaLogistica(GestorLogistica gestor, String archivoPorDefecto) {
        this.gestor = gestor;
        this.reader = new BufferedReader(new InputStreamReader(System.in));
        this.archivoPorDefecto = archivoPorDefecto;
    }

    public void iniciarMenu() {
        boolean ejecutando = true;
        while (ejecutando) {
            mostrarMenu();
            try {
                int opcion = leerEntero("Seleccione una opcion: ");
                switch (opcion) {
                    case 1:
                        menuAdministracionPaquetes();
                        break;
                    case 2:
                        registrarSolicitudEnvio();
                        break;
                    case 3:
                        procesarEnviosPrioritarios();
                        break;
                    case 4:
                        menuCentrosDistribucion();
                        break;
                    case 5:
                        menuRutas();
                        break;
                    case 6:
                        calcularRutaOptima();
                        break;
                    case 7:
                        buscarPaquete();
                        break;
                    case 8:
                        ordenarPaquetes();
                        break;
                    case 9:
                        recorridosArbol();
                        break;
                    case 10:
                        consultarHistorial();
                        break;
                    case 11:
                        deshacerUltimaModificacion();
                        break;
                    case 12:
                        System.out.println(gestor.generarEstadisticas());
                        break;
                    case 13:
                        guardarInformacion();
                        break;
                    case 14:
                        cargarInformacion();
                        break;
                    case 0:
                        ejecutando = false;
                        System.out.println("Saliendo del sistema de logistica...");
                        break;
                    default:
                        System.out.println("Opcion no valida. Intente de nuevo.");
                        break;
                }
            } catch (LogisticaException e) {
                System.out.println("Error de logica: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Entrada invalida: ingrese un numero entero.");
            } catch (IOException e) {
                System.out.println("Error de lectura en consola: " + e.getMessage());
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("\n================ SISTEMA DE LOGISTICA ================");
        System.out.println("1. Administracion de paquetes");
        System.out.println("2. Administracion de solicitudes de envio");
        System.out.println("3. Procesar envios prioritarios");
        System.out.println("4. Administracion de centros de distribucion");
        System.out.println("5. Administracion de rutas");
        System.out.println("6. Calcular ruta optima");
        System.out.println("7. Buscar paquetes");
        System.out.println("8. Ordenar paquetes");
        System.out.println("9. Recorridos del arbol");
        System.out.println("10. Consultar historial");
        System.out.println("11. Deshacer ultima modificacion");
        System.out.println("12. Generar estadisticas");
        System.out.println("13. Guardar informacion");
        System.out.println("14. Cargar informacion");
        System.out.println("0. Salir");
        System.out.println("======================================================");
    }

    private void menuAdministracionPaquetes() throws IOException, LogisticaException {
        System.out.println("\n--- Administracion de Paquetes ---");
        System.out.println("a) Registrar paquete");
        System.out.println("b) Actualizar paquete");
        System.out.println("c) Eliminar paquete");
        System.out.println("d) Consultar paquete por ID");
        System.out.println("e) Clasificar (listar inorden del ABB)");
        String sub = leerTexto("Elija una accion (a-e): ").toLowerCase();

        if ("a".equals(sub)) {
            registrarSolicitudEnvio();
        } else if ("b".equals(sub)) {
            String id = leerTexto("ID del paquete a actualizar: ");
            String rem = leerTexto("Nuevo remitente: ");
            String dest = leerTexto("Nuevo destinatario: ");
            String orig = leerTexto("Nuevo origen: ");
            String fin = leerTexto("Nuevo destino: ");
            double peso = leerDouble("Nuevo peso (kg): ");
            Prioridad prio = leerPrioridad();
            EstadoEnvio est = leerEstado();
            gestor.actualizarPaquete(id, rem, dest, orig, fin, peso, prio, est);
            System.out.println("Paquete actualizado correctamente.");
        } else if ("c".equals(sub)) {
            String id = leerTexto("ID del paquete a eliminar: ");
            gestor.eliminarPaquete(id);
            System.out.println("Paquete eliminado correctamente.");
        } else if ("d".equals(sub)) {
            buscarPaquete();
        } else if ("e".equals(sub)) {
            imprimirListaPaquetes("Clasificacion ABB (Inorden)", gestor.recorridoInorden());
        } else {
            System.out.println("Subopcion no valida.");
        }
    }

    private void registrarSolicitudEnvio() throws IOException, LogisticaException {
        String id = leerTexto("ID del paquete (ej. PKG-100): ");
        String rem = leerTexto("Remitente: ");
        String dest = leerTexto("Destinatario: ");
        String orig = leerTexto("Centro de origen: ");
        String fin = leerTexto("Centro de destino: ");
        double peso = leerDouble("Peso (kg): ");
        Prioridad prio = leerPrioridad();
        Paquete p = new Paquete(id, rem, dest, orig, fin, peso, prio, EstadoEnvio.PENDIENTE);
        gestor.registrarPaquete(p);
        System.out.println("Solicitud de envio registrada: " + p);
    }

    private void procesarEnviosPrioritarios() throws IOException, LogisticaException {
        int cantidad = leerEntero("Cuantos envios desea despachar ahora?: ");
        for (int i = 0; i < cantidad; i++) {
            Paquete despachado = gestor.despacharSiguiente();
            System.out.println("Despachado [" + (i + 1) + "]: " + despachado);
        }
    }

    private void menuCentrosDistribucion() throws IOException, LogisticaException {
        System.out.println("\n1) Registrar centro de distribucion");
        System.out.println("2) Listar centros registrados");
        int op = leerEntero("Opcion: ");
        if (op == 1) {
            String centro = leerTexto("Nombre del centro: ");
            gestor.registrarCentro(centro);
            System.out.println("Centro registrado.");
        } else if (op == 2) {
            ListaDoble<String> centros = gestor.obtenerCentros();
            System.out.println("Centros (" + centros.tamanio() + "):");
            for (int i = 0; i < centros.tamanio(); i++) {
                System.out.println(" - " + centros.obtener(i));
            }
        }
    }

    private void menuRutas() throws IOException, LogisticaException {
        String origen = leerTexto("Centro origen: ");
        String destino = leerTexto("Centro destino: ");
        double distancia = leerDouble("Distancia (km): ");
        String bidi = leerTexto("Bidireccional? (s/n): ");
        gestor.registrarRuta(origen, destino, distancia, "s".equalsIgnoreCase(bidi));
        System.out.println("Ruta registrada con exito.");
    }

    private void calcularRutaOptima() throws IOException, LogisticaException {
        String origen = leerTexto("Origen: ");
        String destino = leerTexto("Destino: ");
        RutaMasCorta.ResultadoRuta res = gestor.calcularMejorRuta(origen, destino);
        System.out.println("Distancia minima: " + res.distanciaTotal + " km");
        System.out.print("Ruta: ");
        for (int i = 0; i < res.camino.tamanio(); i++) {
            System.out.print(res.camino.obtener(i));
            if (i < res.camino.tamanio() - 1) {
                System.out.print(" -> ");
            }
        }
        System.out.println();
    }

    private void buscarPaquete() throws IOException {
        String id = leerTexto("Ingrese el ID del paquete a buscar: ");
        Paquete p = gestor.buscarPorId(id);
        System.out.println(p != null ? "Encontrado: " + p : "No se encontro ningun paquete con ID " + id);
    }

    private void ordenarPaquetes() throws IOException, LogisticaException {
        System.out.println("Algoritmo: 1) Seleccion  2) Insercion  3) QuickSort");
        int alg = leerEntero("Elija algoritmo: ");
        String nombreAlg = (alg == 2) ? "INSERCION" : (alg == 3) ? "QUICKSORT" : "SELECCION";
        String dir = leerTexto("Orden ascendente? (s/n): ");
        boolean asc = "s".equalsIgnoreCase(dir);

        Paquete[] ordenados = gestor.listarOrdenadosPorPeso(asc, nombreAlg);
        System.out.println("--- Paquetes ordenados por peso (" + nombreAlg + ", " + (asc ? "ASC" : "DESC") + ") ---");
        for (int i = 0; i < ordenados.length; i++) {
            System.out.println((i + 1) + ". " + ordenados[i]);
        }
    }

    private void recorridosArbol() throws IOException, LogisticaException {
        System.out.println("Recorrido: 1) Preorden  2) Inorden  3) Postorden");
        int tipo = leerEntero("Elija recorrido: ");
        if (tipo == 1) {
            imprimirListaPaquetes("Recorrido Preorden", gestor.recorridoPreorden());
        } else if (tipo == 2) {
            imprimirListaPaquetes("Recorrido Inorden", gestor.recorridoInorden());
        } else if (tipo == 3) {
            imprimirListaPaquetes("Recorrido Postorden", gestor.recorridoPostorden());
        } else {
            System.out.println("Opcion no valida.");
        }
    }

    private void consultarHistorial() throws LogisticaException {
        ListaDoble<String> hist = gestor.getHistorialOperaciones();
        System.out.println("--- Historial de Operaciones (" + hist.tamanio() + ") ---");
        for (int i = 0; i < hist.tamanio(); i++) {
            System.out.println((i + 1) + ". " + hist.obtener(i));
        }
    }

    private void deshacerUltimaModificacion() throws LogisticaException {
        String mensaje = gestor.deshacerUltimaModificacion();
        System.out.println(mensaje);
    }

    private void guardarInformacion() throws IOException, LogisticaException {
        String ruta = leerTexto("Ruta de archivo (enter para '" + archivoPorDefecto + "'): ");
        if (ruta.trim().isEmpty()) {
            ruta = archivoPorDefecto;
        }
        gestor.guardarInformacion(ruta.trim());
        System.out.println("Informacion guardada en " + ruta.trim());
    }

    private void cargarInformacion() throws IOException, LogisticaException {
        String ruta = leerTexto("Ruta de archivo (enter para '" + archivoPorDefecto + "'): ");
        if (ruta.trim().isEmpty()) {
            ruta = archivoPorDefecto;
        }
        gestor.cargarInformacion(ruta.trim());
        System.out.println("Informacion cargada desde " + ruta.trim());
    }

    private void imprimirListaPaquetes(String titulo, ListaDoble<Paquete> lista) throws LogisticaException {
        System.out.println("--- " + titulo + " (" + lista.tamanio() + ") ---");
        for (int i = 0; i < lista.tamanio(); i++) {
            System.out.println((i + 1) + ". " + lista.obtener(i));
        }
    }

    private String leerTexto(String prompt) throws IOException {
        System.out.print(prompt);
        String linea = reader.readLine();
        return linea != null ? linea.trim() : "";
    }

    private int leerEntero(String prompt) throws IOException {
        return Integer.parseInt(leerTexto(prompt));
    }

    private double leerDouble(String prompt) throws IOException {
        return Double.parseDouble(leerTexto(prompt));
    }

    private Prioridad leerPrioridad() throws IOException {
        String p = leerTexto("Prioridad (ALTA, MEDIA, BAJA): ").toUpperCase();
        return Prioridad.valueOf(p);
    }

    private EstadoEnvio leerEstado() throws IOException {
        String e = leerTexto("Estado (PENDIENTE, EN_TRANSITO, ENTREGADO, CANCELADO): ").toUpperCase();
        return EstadoEnvio.valueOf(e);
    }
}