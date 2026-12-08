package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Promocion: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Promocion {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Promocion() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Título. */
    private String titulo;
    /** Descripción. */
    private String descripcion;
    /** Porcentaje de descuento. */
    private BigDecimal descuentoPct;
    /** Fecha de inicio. */
    private java.sql.Date desde;
    /** Fecha de fin. */
    private java.sql.Date hasta;
    /** Si está activo. */
    private boolean activo;
    /** Si está vigente hoy. */
    private boolean vigente;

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
     * Devuelve: título.
     *
     * @return título
     */
    public String getTitulo() { return titulo; }
    /**
     * Asigna: título.
     *
     * @param titulo título
     */
    public void setTitulo(String titulo) { this.titulo = titulo; }
    /**
     * Devuelve: descripción.
     *
     * @return descripción
     */
    public String getDescripcion() { return descripcion; }
    /**
     * Asigna: descripción.
     *
     * @param descripcion descripción
     */
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    /**
     * Devuelve: porcentaje de descuento.
     *
     * @return porcentaje de descuento
     */
    public BigDecimal getDescuentoPct() { return descuentoPct; }
    /**
     * Asigna: porcentaje de descuento.
     *
     * @param descuentoPct porcentaje de descuento
     */
    public void setDescuentoPct(BigDecimal descuentoPct) { this.descuentoPct = descuentoPct; }
    /**
     * Devuelve: fecha de inicio.
     *
     * @return fecha de inicio
     */
    public java.sql.Date getDesde() { return desde; }
    /**
     * Asigna: fecha de inicio.
     *
     * @param desde fecha de inicio
     */
    public void setDesde(java.sql.Date desde) { this.desde = desde; }
    /**
     * Devuelve: fecha de fin.
     *
     * @return fecha de fin
     */
    public java.sql.Date getHasta() { return hasta; }
    /**
     * Asigna: fecha de fin.
     *
     * @param hasta fecha de fin
     */
    public void setHasta(java.sql.Date hasta) { this.hasta = hasta; }
    /**
     * Devuelve: si está activo.
     *
     * @return si está activo
     */
    public boolean isActivo() { return activo; }
    /**
     * Asigna: si está activo.
     *
     * @param activo si está activo
     */
    public void setActivo(boolean activo) { this.activo = activo; }
    /**
     * Devuelve: si está vigente hoy.
     *
     * @return si está vigente hoy
     */
    public boolean isVigente() { return vigente; }
    /**
     * Asigna: si está vigente hoy.
     *
     * @param vigente si está vigente hoy
     */
    public void setVigente(boolean vigente) { this.vigente = vigente; }
}
