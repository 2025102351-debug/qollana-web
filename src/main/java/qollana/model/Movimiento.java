package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Movimiento: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Movimiento {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Movimiento() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del insumo. */
    private int insumoId;
    /** Tipo. */
    private String tipo;
    /** Cantidad. */
    private BigDecimal cantidad;
    /** Motivo. */
    private String motivo;
    /** Id del usuario. */
    private int usuarioId;
    /** Fecha. */
    private java.sql.Timestamp fecha;
    /** Nombre del insumo. */
    private String insumoNombre;
    /** Unidad de medida. */
    private String unidad;
    /** Área del insumo: cocina, bar o general. */
    private String area;
    /** Nombre del usuario. */
    private String usuarioNombre;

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
     * Devuelve: id del insumo.
     *
     * @return id del insumo
     */
    public int getInsumoId() { return insumoId; }
    /**
     * Asigna: id del insumo.
     *
     * @param insumoId id del insumo
     */
    public void setInsumoId(int insumoId) { this.insumoId = insumoId; }
    /**
     * Devuelve: tipo.
     *
     * @return tipo
     */
    public String getTipo() { return tipo; }
    /**
     * Asigna: tipo.
     *
     * @param tipo tipo
     */
    public void setTipo(String tipo) { this.tipo = tipo; }
    /**
     * Devuelve: cantidad.
     *
     * @return cantidad
     */
    public BigDecimal getCantidad() { return cantidad; }
    /**
     * Asigna: cantidad.
     *
     * @param cantidad cantidad
     */
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    /**
     * Devuelve: motivo.
     *
     * @return motivo
     */
    public String getMotivo() { return motivo; }
    /**
     * Asigna: motivo.
     *
     * @param motivo motivo
     */
    public void setMotivo(String motivo) { this.motivo = motivo; }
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
    public java.sql.Timestamp getFecha() { return fecha; }
    /**
     * Asigna: fecha.
     *
     * @param fecha fecha
     */
    public void setFecha(java.sql.Timestamp fecha) { this.fecha = fecha; }
    /**
     * Devuelve: nombre del insumo.
     *
     * @return nombre del insumo
     */
    public String getInsumoNombre() { return insumoNombre; }
    /**
     * Asigna: nombre del insumo.
     *
     * @param insumoNombre nombre del insumo
     */
    public void setInsumoNombre(String insumoNombre) { this.insumoNombre = insumoNombre; }
    /**
     * Devuelve: unidad de medida.
     *
     * @return unidad de medida
     */
    public String getUnidad() { return unidad; }
    /**
     * Asigna: unidad de medida.
     *
     * @param unidad unidad de medida
     */
    public void setUnidad(String unidad) { this.unidad = unidad; }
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
     * Devuelve: área del insumo.
     *
     * @return área del insumo: cocina, bar o general
     */
    public String getArea() { return area; }
    /**
     * Asigna: área del insumo.
     *
     * @param area área del insumo: cocina, bar o general
     */
    public void setArea(String area) { this.area = area; }
}
