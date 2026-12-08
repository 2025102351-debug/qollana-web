package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Comprobante: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Comprobante {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Comprobante() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del pedido. */
    private int pedidoId;
    /** Tipo. */
    private String tipo;
    /** Serie del comprobante (B001, F001 o N001). */
    private String serie;
    /** Número. */
    private int numero;
    /** DNI o RUC. */
    private String documento;
    /** Nombre o razón social del cliente. */
    private String cliente;
    /** Subtotal sin IGV. */
    private BigDecimal subtotal;
    /** IGV (18 %). */
    private BigDecimal igv;
    /** Total. */
    private BigDecimal total;
    /** Fecha y hora de emisión. */
    private java.sql.Timestamp emitidoEn;
    /** Número o etiqueta de la mesa. */
    private String mesaNumero;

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
     * Devuelve: id del pedido.
     *
     * @return id del pedido
     */
    public int getPedidoId() { return pedidoId; }
    /**
     * Asigna: id del pedido.
     *
     * @param pedidoId id del pedido
     */
    public void setPedidoId(int pedidoId) { this.pedidoId = pedidoId; }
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
     * Devuelve: serie del comprobante (B001, F001 o N001).
     *
     * @return serie del comprobante (B001, F001 o N001)
     */
    public String getSerie() { return serie; }
    /**
     * Asigna: serie del comprobante (B001, F001 o N001).
     *
     * @param serie serie del comprobante (b001, f001 o n001)
     */
    public void setSerie(String serie) { this.serie = serie; }
    /**
     * Devuelve: número.
     *
     * @return número
     */
    public int getNumero() { return numero; }
    /**
     * Asigna: número.
     *
     * @param numero número
     */
    public void setNumero(int numero) { this.numero = numero; }
    /**
     * Devuelve: dNI o RUC.
     *
     * @return dNI o RUC
     */
    public String getDocumento() { return documento; }
    /**
     * Asigna: dNI o RUC.
     *
     * @param documento dni o ruc
     */
    public void setDocumento(String documento) { this.documento = documento; }
    /**
     * Devuelve: nombre o razón social del cliente.
     *
     * @return nombre o razón social del cliente
     */
    public String getCliente() { return cliente; }
    /**
     * Asigna: nombre o razón social del cliente.
     *
     * @param cliente nombre o razón social del cliente
     */
    public void setCliente(String cliente) { this.cliente = cliente; }
    /**
     * Devuelve: subtotal sin IGV.
     *
     * @return subtotal sin IGV
     */
    public BigDecimal getSubtotal() { return subtotal; }
    /**
     * Asigna: subtotal sin IGV.
     *
     * @param subtotal subtotal sin igv
     */
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    /**
     * Devuelve: iGV (18 %).
     *
     * @return iGV (18 %)
     */
    public BigDecimal getIgv() { return igv; }
    /**
     * Asigna: iGV (18 %).
     *
     * @param igv igv (18 %)
     */
    public void setIgv(BigDecimal igv) { this.igv = igv; }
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
     * Devuelve: fecha y hora de emisión.
     *
     * @return fecha y hora de emisión
     */
    public java.sql.Timestamp getEmitidoEn() { return emitidoEn; }
    /**
     * Asigna: fecha y hora de emisión.
     *
     * @param emitidoEn fecha y hora de emisión
     */
    public void setEmitidoEn(java.sql.Timestamp emitidoEn) { this.emitidoEn = emitidoEn; }
    /**
     * Devuelve: número o etiqueta de la mesa.
     *
     * @return número o etiqueta de la mesa
     */
    public String getMesaNumero() { return mesaNumero; }
    /**
     * Asigna: número o etiqueta de la mesa.
     *
     * @param mesaNumero número o etiqueta de la mesa
     */
    public void setMesaNumero(String mesaNumero) { this.mesaNumero = mesaNumero; }

    /**
     * Devuelve: codigo.
     *
     * @return codigo
     */
    public String getCodigo() { return serie + "-" + String.format("%08d", numero); }
    /**
     * Devuelve: tipo texto.
     *
     * @return tipo texto
     */
    public String getTipoTexto() {
        return "boleta".equals(tipo) ? "Boleta de venta" : "factura".equals(tipo) ? "Factura" : "Nota de venta";
    }
}
