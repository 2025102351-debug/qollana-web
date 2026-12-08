package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Pago: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Pago {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Pago() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del pedido. */
    private int pedidoId;
    /** Método de pago. */
    private String metodo;
    /** Monto. */
    private BigDecimal monto;
    /** Monto recibido. */
    private BigDecimal recibido;
    /** Vuelto. */
    private BigDecimal vuelto;
    /** Estado. */
    private String estado;
    /** Id del cajero. */
    private int cajeroId;
    /** Fecha y hora del pago. */
    private java.sql.Timestamp pagadoEn;
    /** Nombre del cajero. */
    private String cajeroNombre;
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
     * Devuelve: método de pago.
     *
     * @return método de pago
     */
    public String getMetodo() { return metodo; }
    /**
     * Asigna: método de pago.
     *
     * @param metodo método de pago
     */
    public void setMetodo(String metodo) { this.metodo = metodo; }
    /**
     * Devuelve: monto.
     *
     * @return monto
     */
    public BigDecimal getMonto() { return monto; }
    /**
     * Asigna: monto.
     *
     * @param monto monto
     */
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    /**
     * Devuelve: monto recibido.
     *
     * @return monto recibido
     */
    public BigDecimal getRecibido() { return recibido; }
    /**
     * Asigna: monto recibido.
     *
     * @param recibido monto recibido
     */
    public void setRecibido(BigDecimal recibido) { this.recibido = recibido; }
    /**
     * Devuelve: vuelto.
     *
     * @return vuelto
     */
    public BigDecimal getVuelto() { return vuelto; }
    /**
     * Asigna: vuelto.
     *
     * @param vuelto vuelto
     */
    public void setVuelto(BigDecimal vuelto) { this.vuelto = vuelto; }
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
     * Devuelve: fecha y hora del pago.
     *
     * @return fecha y hora del pago
     */
    public java.sql.Timestamp getPagadoEn() { return pagadoEn; }
    /**
     * Asigna: fecha y hora del pago.
     *
     * @param pagadoEn fecha y hora del pago
     */
    public void setPagadoEn(java.sql.Timestamp pagadoEn) { this.pagadoEn = pagadoEn; }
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
}
