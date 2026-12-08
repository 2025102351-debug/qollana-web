package qollana.model;

import java.math.BigDecimal;

/** Modelo Pedido: datos de una fila de la base de datos. */
public class Pedido {
    private int id;
    private int mesaId;
    private int mozoId;
    private Integer clienteId;
    private String estado;
    private java.sql.Timestamp creadoEn;
    private BigDecimal descuentoPct;
    private Integer promocionId;
    private String mesaNumero;
    private String zona;
    private String mozoNombre;
    private String clienteNombre;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal total;
    private int items;
    private int pendientes;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMesaId() { return mesaId; }
    public void setMesaId(int mesaId) { this.mesaId = mesaId; }
    public int getMozoId() { return mozoId; }
    public void setMozoId(int mozoId) { this.mozoId = mozoId; }
    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public java.sql.Timestamp getCreadoEn() { return creadoEn; }
    public void setCreadoEn(java.sql.Timestamp creadoEn) { this.creadoEn = creadoEn; }
    public BigDecimal getDescuentoPct() { return descuentoPct; }
    public void setDescuentoPct(BigDecimal descuentoPct) { this.descuentoPct = descuentoPct; }
    public Integer getPromocionId() { return promocionId; }
    public void setPromocionId(Integer promocionId) { this.promocionId = promocionId; }
    public String getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(String mesaNumero) { this.mesaNumero = mesaNumero; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public String getMozoNombre() { return mozoNombre; }
    public void setMozoNombre(String mozoNombre) { this.mozoNombre = mozoNombre; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDescuento() { return descuento; }
    public void setDescuento(BigDecimal descuento) { this.descuento = descuento; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public int getItems() { return items; }
    public void setItems(int items) { this.items = items; }
    public int getPendientes() { return pendientes; }
    public void setPendientes(int pendientes) { this.pendientes = pendientes; }
}
