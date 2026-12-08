package qollana.model;

import java.math.BigDecimal;

/** Modelo Comprobante: datos de una fila de la base de datos. */
public class Comprobante {
    private int id;
    private int pedidoId;
    private String tipo;
    private String serie;
    private int numero;
    private String documento;
    private String cliente;
    private BigDecimal subtotal;
    private BigDecimal igv;
    private BigDecimal total;
    private java.sql.Timestamp emitidoEn;
    private String mesaNumero;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPedidoId() { return pedidoId; }
    public void setPedidoId(int pedidoId) { this.pedidoId = pedidoId; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getSerie() { return serie; }
    public void setSerie(String serie) { this.serie = serie; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getIgv() { return igv; }
    public void setIgv(BigDecimal igv) { this.igv = igv; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public java.sql.Timestamp getEmitidoEn() { return emitidoEn; }
    public void setEmitidoEn(java.sql.Timestamp emitidoEn) { this.emitidoEn = emitidoEn; }
    public String getMesaNumero() { return mesaNumero; }
    public void setMesaNumero(String mesaNumero) { this.mesaNumero = mesaNumero; }

    public String getCodigo() { return serie + "-" + String.format("%08d", numero); }
    public String getTipoTexto() {
        return "boleta".equals(tipo) ? "Boleta de venta" : "factura".equals(tipo) ? "Factura" : "Nota de venta";
    }
}
