package qollana.model;

/**
 * Modelo Reserva: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Reserva {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Reserva() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del cliente. */
    private int clienteId;
    /** Id de la mesa. */
    private int mesaId;
    /** Fecha. */
    private java.sql.Date fecha;
    /** Hora. */
    private java.sql.Time hora;
    /** Cantidad de personas. */
    private int personas;
    /** Estado. */
    private String estado;
    /** Id del usuario. */
    private int usuarioId;
    /** Nombre del cliente. */
    private String clienteNombre;
    /** Teléfono del cliente. */
    private String clienteTelefono;
    /** Número o etiqueta de la mesa. */
    private String mesaNumero;
    /** Zona (Salón principal, Barra o Balcón). */
    private String zona;

    /**
     * Devuelve: identificador en la base de datos.
     *
     * @return identificador en la base de datos
     */
    public int getId() { return id; }
    /**
     * Asigna: identificador en la base de datos.
     *
     * @param id identificador en la base de datos
     */
    public void setId(int id) { this.id = id; }
    /**
     * Devuelve: id del cliente.
     *
     * @return id del cliente
     */
    public int getClienteId() { return clienteId; }
    /**
     * Asigna: id del cliente.
     *
     * @param clienteId id del cliente
     */
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    /**
     * Devuelve: id de la mesa.
     *
     * @return id de la mesa
     */
    public int getMesaId() { return mesaId; }
    /**
     * Asigna: id de la mesa.
     *
     * @param mesaId id de la mesa
     */
    public void setMesaId(int mesaId) { this.mesaId = mesaId; }
    /**
     * Devuelve: fecha.
     *
     * @return fecha
     */
    public java.sql.Date getFecha() { return fecha; }
    /**
     * Asigna: fecha.
     *
     * @param fecha fecha
     */
    public void setFecha(java.sql.Date fecha) { this.fecha = fecha; }
    /**
     * Devuelve: hora.
     *
     * @return hora
     */
    public java.sql.Time getHora() { return hora; }
    /**
     * Asigna: hora.
     *
     * @param hora hora
     */
    public void setHora(java.sql.Time hora) { this.hora = hora; }
    /**
     * Devuelve: cantidad de personas.
     *
     * @return cantidad de personas
     */
    public int getPersonas() { return personas; }
    /**
     * Asigna: cantidad de personas.
     *
     * @param personas cantidad de personas
     */
    public void setPersonas(int personas) { this.personas = personas; }
    /**
     * Devuelve: estado.
     *
     * @return estado
     */
    public String getEstado() { return estado; }
    /**
     * Asigna: estado.
     *
     * @param estado estado
     */
    public void setEstado(String estado) { this.estado = estado; }
    /**
     * Devuelve: id del usuario.
     *
     * @return id del usuario
     */
    public int getUsuarioId() { return usuarioId; }
    /**
     * Asigna: id del usuario.
     *
     * @param usuarioId id del usuario
     */
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    /**
     * Devuelve: nombre del cliente.
     *
     * @return nombre del cliente
     */
    public String getClienteNombre() { return clienteNombre; }
    /**
     * Asigna: nombre del cliente.
     *
     * @param clienteNombre nombre del cliente
     */
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    /**
     * Devuelve: teléfono del cliente.
     *
     * @return teléfono del cliente
     */
    public String getClienteTelefono() { return clienteTelefono; }
    /**
     * Asigna: teléfono del cliente.
     *
     * @param clienteTelefono teléfono del cliente
     */
    public void setClienteTelefono(String clienteTelefono) { this.clienteTelefono = clienteTelefono; }
    /**
     * Devuelve: número o etiqueta de la mesa.
     *
     * @return número o etiqueta de la mesa
     */
    public String getMesaNumero() { return mesaNumero; }
    /**
     * Asigna: número o etiqueta de la mesa.
     *
     * @param mesaNumero número o etiqueta de la mesa
     */
    public void setMesaNumero(String mesaNumero) { this.mesaNumero = mesaNumero; }
    /**
     * Devuelve: zona (Salón principal, Barra o Balcón).
     *
     * @return zona (Salón principal, Barra o Balcón)
     */
    public String getZona() { return zona; }
    /**
     * Asigna: zona (Salón principal, Barra o Balcón).
     *
     * @param zona zona (salón principal, barra o balcón)
     */
    public void setZona(String zona) { this.zona = zona; }
}
