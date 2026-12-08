package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Pedido: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Pedido {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Pedido() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id de la mesa. */
    private int mesaId;
    /** Id del mozo. */
    private int mozoId;
    /** Id del cliente. */
    private Integer clienteId;
    /** Estado. */
    private String estado;
    /** Fecha y hora de registro. */
    private java.sql.Timestamp creadoEn;
    /** Porcentaje de descuento. */
    private BigDecimal descuentoPct;
    /** Id de la promoción. */
    private Integer promocionId;
    /** Número o etiqueta de la mesa. */
    private String mesaNumero;
    /** Zona (Salón principal, Barra o Balcón). */
    private String zona;
    /** Nombre del mozo. */
    private String mozoNombre;
    /** Nombre del cliente. */
    private String clienteNombre;
    /** Subtotal sin IGV. */
    private BigDecimal subtotal;
    /** Monto descontado. */
    private BigDecimal descuento;
    /** Total. */
    private BigDecimal total;
    /** Cantidad de productos. */
    private int items;
    /** Productos sin enviar. */
    private int pendientes;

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
     * Devuelve: id de la mesa.
     *
     * @return id de la mesa
     */
    public int getMesaId() { return mesaId; }
    /**
     * Asigna: id de la mesa.
     *
     * @param mesaId id de la mesa
     */
    public void setMesaId(int mesaId) { this.mesaId = mesaId; }
    /**
     * Devuelve: id del mozo.
     *
     * @return id del mozo
     */
    public int getMozoId() { return mozoId; }
    /**
     * Asigna: id del mozo.
     *
     * @param mozoId id del mozo
     */
    public void setMozoId(int mozoId) { this.mozoId = mozoId; }
    /**
     * Devuelve: id del cliente.
     *
     * @return id del cliente
     */
    public Integer getClienteId() { return clienteId; }
    /**
     * Asigna: id del cliente.
     *
     * @param clienteId id del cliente
     */
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }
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
     * Devuelve: fecha y hora de registro.
     *
     * @return fecha y hora de registro
     */
    public java.sql.Timestamp getCreadoEn() { return creadoEn; }
    /**
     * Asigna: fecha y hora de registro.
     *
     * @param creadoEn fecha y hora de registro
     */
    public void setCreadoEn(java.sql.Timestamp creadoEn) { this.creadoEn = creadoEn; }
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
     * Devuelve: id de la promoción.
     *
     * @return id de la promoción
     */
    public Integer getPromocionId() { return promocionId; }
    /**
     * Asigna: id de la promoción.
     *
     * @param promocionId id de la promoción
     */
    public void setPromocionId(Integer promocionId) { this.promocionId = promocionId; }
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
     * Devuelve: zona (Salón principal, Barra o Balcón).
     *
     * @return zona (Salón principal, Barra o Balcón)
     */
    public String getZona() { return zona; }
    /**
     * Asigna: zona (Salón principal, Barra o Balcón).
     *
     * @param zona zona (salón principal, barra o balcón)
     */
    public void setZona(String zona) { this.zona = zona; }
    /**
     * Devuelve: nombre del mozo.
     *
     * @return nombre del mozo
     */
    public String getMozoNombre() { return mozoNombre; }
    /**
     * Asigna: nombre del mozo.
     *
     * @param mozoNombre nombre del mozo
     */
    public void setMozoNombre(String mozoNombre) { this.mozoNombre = mozoNombre; }
    /**
     * Devuelve: nombre del cliente.
     *
     * @return nombre del cliente
     */
    public String getClienteNombre() { return clienteNombre; }
    /**
     * Asigna: nombre del cliente.
     *
     * @param clienteNombre nombre del cliente
     */
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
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
     * Devuelve: monto descontado.
     *
     * @return monto descontado
     */
    public BigDecimal getDescuento() { return descuento; }
    /**
     * Asigna: monto descontado.
     *
     * @param descuento monto descontado
     */
    public void setDescuento(BigDecimal descuento) { this.descuento = descuento; }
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
     * Devuelve: cantidad de productos.
     *
     * @return cantidad de productos
     */
    public int getItems() { return items; }
    /**
     * Asigna: cantidad de productos.
     *
     * @param items cantidad de productos
     */
    public void setItems(int items) { this.items = items; }
    /**
     * Devuelve: productos sin enviar.
     *
     * @return productos sin enviar
     */
    public int getPendientes() { return pendientes; }
    /**
     * Asigna: productos sin enviar.
     *
     * @param pendientes productos sin enviar
     */
    public void setPendientes(int pendientes) { this.pendientes = pendientes; }
}
