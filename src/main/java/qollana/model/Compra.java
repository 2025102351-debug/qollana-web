package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Compra: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Compra {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Compra() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del proveedor. */
    private int proveedorId;
    /** Id del usuario. */
    private int usuarioId;
    /** Fecha. */
    private java.sql.Date fecha;
    /** Total. */
    private BigDecimal total;
    /** Estado. */
    private String estado;
    /** Incidencia anotada. */
    private String incidencia;
    /** Razón social del proveedor. */
    private String proveedorNombre;
    /** Nombre del usuario. */
    private String usuarioNombre;
    /** Líneas. */
    private int lineas;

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
     * Devuelve: id del proveedor.
     *
     * @return id del proveedor
     */
    public int getProveedorId() { return proveedorId; }
    /**
     * Asigna: id del proveedor.
     *
     * @param proveedorId id del proveedor
     */
    public void setProveedorId(int proveedorId) { this.proveedorId = proveedorId; }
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
     * Devuelve: total.
     *
     * @return total
     */
    public BigDecimal getTotal() { return total; }
    /**
     * Asigna: total.
     *
     * @param total total
     */
    public void setTotal(BigDecimal total) { this.total = total; }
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
     * Devuelve: incidencia anotada.
     *
     * @return incidencia anotada
     */
    public String getIncidencia() { return incidencia; }
    /**
     * Asigna: incidencia anotada.
     *
     * @param incidencia incidencia anotada
     */
    public void setIncidencia(String incidencia) { this.incidencia = incidencia; }
    /**
     * Devuelve: razón social del proveedor.
     *
     * @return razón social del proveedor
     */
    public String getProveedorNombre() { return proveedorNombre; }
    /**
     * Asigna: razón social del proveedor.
     *
     * @param proveedorNombre razón social del proveedor
     */
    public void setProveedorNombre(String proveedorNombre) { this.proveedorNombre = proveedorNombre; }
    /**
     * Devuelve: nombre del usuario.
     *
     * @return nombre del usuario
     */
    public String getUsuarioNombre() { return usuarioNombre; }
    /**
     * Asigna: nombre del usuario.
     *
     * @param usuarioNombre nombre del usuario
     */
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
    /**
     * Devuelve: líneas.
     *
     * @return líneas
     */
    public int getLineas() { return lineas; }
    /**
     * Asigna: líneas.
     *
     * @param lineas líneas
     */
    public void setLineas(int lineas) { this.lineas = lineas; }
}
