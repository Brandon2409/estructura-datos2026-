package Logistica.modelos;

public class Paquete implements Comparable<Paquete> {
    private String id;
    private String remitente;
    private String destinatario;
    private String origen;
    private String destino;
    private double peso;
    private Prioridad prioridad;
    private EstadoEnvio estado;

    public Paquete(String id, String remitente, String destinatario, String origen,
                   String destino, double peso, Prioridad prioridad, EstadoEnvio estado) {
        this.id = id;
        this.remitente = remitente;
        this.destinatario = destinatario;
        this.origen = origen;
        this.destino = destino;
        this.peso = peso;
        this.prioridad = prioridad;
        this.estado = estado;
    }

    // Constructor copia para poder deshacer cambios en el historial
    public Paquete(Paquete otro) {
        this.id = otro.id;
        this.remitente = otro.remitente;
        this.destinatario = otro.destinatario;
        this.origen = otro.origen;
        this.destino = otro.destino;
        this.peso = otro.peso;
        this.prioridad = otro.prioridad;
        this.estado = otro.estado;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRemitente() { return remitente; }
    public void setRemitente(String remitente) { this.remitente = remitente; }

    public String getDestinatario() { return destinatario; }
    public void setDestinatario(String destinatario) { this.destinatario = destinatario; }

    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }

    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }

    public Prioridad getPrioridad() { return prioridad; }
    public void setPrioridad(Prioridad prioridad) { this.prioridad = prioridad; }

    public EstadoEnvio getEstado() { return estado; }
    public void setEstado(EstadoEnvio estado) { this.estado = estado; }

    @Override
    public int compareTo(Paquete otro) {
        return this.id.compareToIgnoreCase(otro.id);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s | Ruta: %s -> %s | %.2f kg | Prioridad: %s | Estado: %s",
                id, remitente, destinatario, origen, destino, peso, prioridad, estado);
    }
}
