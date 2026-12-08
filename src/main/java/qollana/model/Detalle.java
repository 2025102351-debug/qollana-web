package qollana.model;

import java.math.BigDecimal;

/** Modelo Detalle: datos de una fila de la base de datos. */
public class Detalle {
    private int id;
    private int pedidoId;
    private int productoId;
    private int cantidad;
    private BigDecimal precioUnit;
    private String nota;
    private String estado;
    private java.sql.Timestamp enviadoEn;
    private String incidencia;
    private String productoNombre;
    private String destino;
    private String mesaNumero;
    private String mozoNombre;
    private int minutos;
    private BigDecimal importe;
    private boolean productoDisponible;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPedidoId() { return pedidoId; }
    public void setPedidoId(int pedidoId) { this.pedidoId = pedidoId; }
    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnit() { return precioUnit; }
    public void setPrecioUnit(BigDecimal precioUnit) { this.precioUnit = precioUnit; }
    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public java.sql.Timestamp getEnviadoEn() { return enviadoEn; }
    public void setEnviadoEn(java.sql.Timestamp enviadoEn) { this.enviadoEn = enviadoEn; }
    public String getIncidencia() { return incidencia; }
    public void setIncidencia(String incidencia) { this.incidencia = incidencia; }
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public String getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(String mesaNumero) { this.mesaNumero = mesaNumero; }
    public String getMozoNombre() { return mozoNombre; }
    public void setMozoNombre(String mozoNombre) { this.mozoNombre = mozoNombre; }
    public int getMinutos() { return minutos; }
    public void setMinutos(int minutos) { this.minutos = minutos; }
    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }
    public boolean isProductoDisponible() { return productoDisponible; }
    public void setProductoDisponible(boolean productoDisponible) { this.productoDisponible = productoDisponible; }
}
