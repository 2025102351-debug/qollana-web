package qollana.model;

import java.math.BigDecimal;

/** Modelo Cierre: datos de una fila de la base de datos. */
public class Cierre {
    private int id;
    private int cajeroId;
    private java.sql.Date fecha;
    private BigDecimal totalSistema;
    private BigDecimal totalContado;
    private BigDecimal diferencia;
    private String observacion;
    private String estado;
    private Integer aprobadoPor;
    private String cajeroNombre;
    private String aprobadorNombre;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCajeroId() { return cajeroId; }
    public void setCajeroId(int cajeroId) { this.cajeroId = cajeroId; }
    public java.sql.Date getFecha() { return fecha; }
    public void setFecha(java.sql.Date fecha) { this.fecha = fecha; }
    public BigDecimal getTotalSistema() { return totalSistema; }
    public void setTotalSistema(BigDecimal totalSistema) { this.totalSistema = totalSistema; }
    public BigDecimal getTotalContado() { return totalContado; }
    public void setTotalContado(BigDecimal totalContado) { this.totalContado = totalContado; }
    public BigDecimal getDiferencia() { return diferencia; }
    public void setDiferencia(BigDecimal diferencia) { this.diferencia = diferencia; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Integer getAprobadoPor() { return aprobadoPor; }
    public void setAprobadoPor(Integer aprobadoPor) { this.aprobadoPor = aprobadoPor; }
    public String getCajeroNombre() { return cajeroNombre; }
    public void setCajeroNombre(String cajeroNombre) { this.cajeroNombre = cajeroNombre; }
    public String getAprobadorNombre() { return aprobadorNombre; }
    public void setAprobadorNombre(String aprobadorNombre) { this.aprobadorNombre = aprobadorNombre; }
}
