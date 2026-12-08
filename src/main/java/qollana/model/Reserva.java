package qollana.model;

/** Modelo Reserva: datos de una fila de la base de datos. */
public class Reserva {
    private int id;
    private int clienteId;
    private int mesaId;
    private java.sql.Date fecha;
    private java.sql.Time hora;
    private int personas;
    private String estado;
    private int usuarioId;
    private String clienteNombre;
    private String clienteTelefono;
    private String mesaNumero;
    private String zona;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    public int getMesaId() { return mesaId; }
    public void setMesaId(int mesaId) { this.mesaId = mesaId; }
    public java.sql.Date getFecha() { return fecha; }
    public void setFecha(java.sql.Date fecha) { this.fecha = fecha; }
    public java.sql.Time getHora() { return hora; }
    public void setHora(java.sql.Time hora) { this.hora = hora; }
    public int getPersonas() { return personas; }
    public void setPersonas(int personas) { this.personas = personas; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public String getClienteTelefono() { return clienteTelefono; }
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }
    public String getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(String mesaNumero) { this.mesaNumero = mesaNumero; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
}
