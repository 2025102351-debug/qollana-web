package qollana.model;

import java.math.BigDecimal;

/** Modelo Pago: datos de una fila de la base de datos. */
public class Pago {
    private int id;
    private int pedidoId;
    private String metodo;
    private BigDecimal monto;
    private BigDecimal recibido;
    private BigDecimal vuelto;
    private String estado;
    private int cajeroId;
    private java.sql.Timestamp pagadoEn;
    private String cajeroNombre;
    private String mesaNumero;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPedidoId() { return pedidoId; }
    public void setPedidoId(int pedidoId) { this.pedidoId = pedidoId; }
    public String getMetodo() { return metodo; }
    public void setMetodo(String metodo) { this.metodo = metodo; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public BigDecimal getRecibido() { return recibido; }
    public void setRecibido(BigDecimal recibido) { this.recibido = recibido; }
    public BigDecimal getVuelto() { return vuelto; }
    public void setVuelto(BigDecimal vuelto) { this.vuelto = vuelto; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getCajeroId() { return cajeroId; }
    public void setCajeroId(int cajeroId) { this.cajeroId = cajeroId; }
    public java.sql.Timestamp getPagadoEn() { return pagadoEn; }
    public void setPagadoEn(java.sql.Timestamp pagadoEn) { this.pagadoEn = pagadoEn; }
    public String getCajeroNombre() { return cajeroNombre; }
    public void setCajeroNombre(String cajeroNombre) { this.cajeroNombre = cajeroNombre; }
    public String getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(String mesaNumero) { this.mesaNumero = mesaNumero; }
}
