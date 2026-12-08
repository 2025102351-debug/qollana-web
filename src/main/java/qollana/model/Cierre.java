package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Cierre: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Cierre {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Cierre() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del cajero. */
    private int cajeroId;
    /** Fecha. */
    private java.sql.Date fecha;
    /** Total cobrado según el sistema. */
    private BigDecimal totalSistema;
    /** Dinero contado en caja. */
    private BigDecimal totalContado;
    /** Diferencia entre lo contado y lo cobrado. */
    private BigDecimal diferencia;
    /** Observación. */
    private String observacion;
    /** Estado. */
    private String estado;
    /** Id del administrador que revisó el cierre. */
    private Integer aprobadoPor;
    /** Nombre del cajero. */
    private String cajeroNombre;
    /** Nombre del administrador que revisó el cierre. */
    private String aprobadorNombre;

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
     * Devuelve: id del cajero.
     *
     * @return id del cajero
     */
    public int getCajeroId() { return cajeroId; }
    /**
     * Asigna: id del cajero.
     *
     * @param cajeroId id del cajero
     */
    public void setCajeroId(int cajeroId) { this.cajeroId = cajeroId; }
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
     * Devuelve: total cobrado según el sistema.
     *
     * @return total cobrado según el sistema
     */
    public BigDecimal getTotalSistema() { return totalSistema; }
    /**
     * Asigna: total cobrado según el sistema.
     *
     * @param totalSistema total cobrado según el sistema
     */
    public void setTotalSistema(BigDecimal totalSistema) { this.totalSistema = totalSistema; }
    /**
     * Devuelve: dinero contado en caja.
     *
     * @return dinero contado en caja
     */
    public BigDecimal getTotalContado() { return totalContado; }
    /**
     * Asigna: dinero contado en caja.
     *
     * @param totalContado dinero contado en caja
     */
    public void setTotalContado(BigDecimal totalContado) { this.totalContado = totalContado; }
    /**
     * Devuelve: diferencia entre lo contado y lo cobrado.
     *
     * @return diferencia entre lo contado y lo cobrado
     */
    public BigDecimal getDiferencia() { return diferencia; }
    /**
     * Asigna: diferencia entre lo contado y lo cobrado.
     *
     * @param diferencia diferencia entre lo contado y lo cobrado
     */
    public void setDiferencia(BigDecimal diferencia) { this.diferencia = diferencia; }
    /**
     * Devuelve: observación.
     *
     * @return observación
     */
    public String getObservacion() { return observacion; }
    /**
     * Asigna: observación.
     *
     * @param observacion observación
     */
    public void setObservacion(String observacion) { this.observacion = observacion; }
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
     * Devuelve: id del administrador que revisó el cierre.
     *
     * @return id del administrador que revisó el cierre
     */
    public Integer getAprobadoPor() { return aprobadoPor; }
    /**
     * Asigna: id del administrador que revisó el cierre.
     *
     * @param aprobadoPor id del administrador que revisó el cierre
     */
    public void setAprobadoPor(Integer aprobadoPor) { this.aprobadoPor = aprobadoPor; }
    /**
     * Devuelve: nombre del cajero.
     *
     * @return nombre del cajero
     */
    public String getCajeroNombre() { return cajeroNombre; }
    /**
     * Asigna: nombre del cajero.
     *
     * @param cajeroNombre nombre del cajero
     */
    public void setCajeroNombre(String cajeroNombre) { this.cajeroNombre = cajeroNombre; }
    /**
     * Devuelve: nombre del administrador que revisó el cierre.
     *
     * @return nombre del administrador que revisó el cierre
     */
    public String getAprobadorNombre() { return aprobadorNombre; }
    /**
     * Asigna: nombre del administrador que revisó el cierre.
     *
     * @param aprobadorNombre nombre del administrador que revisó el cierre
     */
    public void setAprobadorNombre(String aprobadorNombre) { this.aprobadorNombre = aprobadorNombre; }
}
