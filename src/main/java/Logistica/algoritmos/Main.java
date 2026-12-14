package Logistica.algoritmos;

import Logistica.LogisticaException;
import Logistica.modelos.EstadoEnvio;
import Logistica.modelos.Paquete;
import Logistica.modelos.Prioridad;

public class Main {
    public static void main(String[] args) {
        GestorLogistica gestor = new GestorLogistica(128);

        try {
            cargarDatosMinimosPrueba(gestor);
            ConsolaLogistica consola = new ConsolaLogistica(gestor, "datos_logistica.txt");
            consola.iniciarMenu();
        } catch (LogisticaException e) {
            System.out.println("Error inicializando el sistema: " + e.getMessage());
        }
    }

    private static void cargarDatosMinimosPrueba(GestorLogistica gestor) throws LogisticaException {

        String[] centros = {
                "CDMX", "Queretaro", "Monterrey", "Guadalajara", "Puebla",
                "Merida", "Tijuana", "Leon", "Toluca", "Veracruz"
        };
        for (int i = 0; i < centros.length; i++) {
            gestor.registrarCentro(centros[i]);
        }


        gestor.registrarRuta("CDMX", "Queretaro", 215.0, true);
        gestor.registrarRuta("CDMX", "Puebla", 130.0, true);
        gestor.registrarRuta("CDMX", "Toluca", 65.0, true);
        gestor.registrarRuta("CDMX", "Veracruz", 410.0, true);
        gestor.registrarRuta("CDMX", "Guadalajara", 540.0, true);
        gestor.registrarRuta("Queretaro", "Monterrey", 705.0, true);
        gestor.registrarRuta("Queretaro", "Leon", 170.0, true);
        gestor.registrarRuta("Guadalajara", "Monterrey", 930.0, true);
        gestor.registrarRuta("Guadalajara", "Leon", 220.0, true);
        gestor.registrarRuta("Guadalajara", "Tijuana", 2250.0, false);
        gestor.registrarRuta("Leon", "Monterrey", 530.0, false);
        gestor.registrarRuta("Puebla", "Veracruz", 290.0, true);
        gestor.registrarRuta("Veracruz", "Merida", 820.0, false);
        gestor.registrarRuta("Toluca", "Queretaro", 195.0, false);
        gestor.registrarRuta("Monterrey", "Tijuana", 2300.0, false);


        for (int i = 1; i <= 50; i++) {
            String id = String.format("PKG-%03d", i);
            String remitente = "Remitente_" + i;
            String destinatario = "Destinatario_" + i;
            String origen = centros[i % centros.length];
            String destino = centros[(i + 2) % centros.length];
            double peso = 1.5 + ((i * 7) % 35) * 0.75;

            Prioridad prioridad;
            if (i % 3 == 0) {
                prioridad = Prioridad.ALTA;
            } else if (i % 2 == 0) {
                prioridad = Prioridad.MEDIA;
            } else {
                prioridad = Prioridad.BAJA;
            }

            EstadoEnvio estado = (i % 10 == 0) ? EstadoEnvio.ENTREGADO : EstadoEnvio.PENDIENTE;
            gestor.registrarPaquete(new Paquete(id, remitente, destinatario, origen, destino, peso, prioridad, estado));
        }
    }
}
