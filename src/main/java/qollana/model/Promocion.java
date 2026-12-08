package qollana.model;

import java.math.BigDecimal;

/** Modelo Promocion: datos de una fila de la base de datos. */
public class Promocion {
    private int id;
    private String titulo;
    private String descripcion;
    private BigDecimal descuentoPct;
    private java.sql.Date desde;
    private java.sql.Date hasta;
    private boolean activo;
    private boolean vigente;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getDescuentoPct() { return descuentoPct; }
    public void setDescuentoPct(BigDecimal descuentoPct) { this.descuentoPct = descuentoPct; }
    public java.sql.Date getDesde() { return desde; }
    public void setDesde(java.sql.Date desde) { this.desde = desde; }
    public java.sql.Date getHasta() { return hasta; }
    public void setHasta(java.sql.Date hasta) { this.hasta = hasta; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public boolean isVigente() { return vigente; }
    public void setVigente(boolean vigente) { this.vigente = vigente; }
}
