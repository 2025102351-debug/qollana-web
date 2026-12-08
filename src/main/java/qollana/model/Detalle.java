package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Detalle: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Detalle {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Detalle() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del pedido. */
    private int pedidoId;
    /** Id del producto. */
    private int productoId;
    /** Cantidad. */
    private int cantidad;
    /** Precio unitario. */
    private BigDecimal precioUnit;
    /** Nota. */
    private String nota;
    /** Estado. */
    private String estado;
    /** Fecha y hora en que se envió a cocina o bar. */
    private java.sql.Timestamp enviadoEn;
    /** Incidencia anotada. */
    private String incidencia;
    /** Nombre del producto. */
    private String productoNombre;
    /** Área que prepara: cocina o bar. */
    private String destino;
    /** Número o etiqueta de la mesa. */
    private String mesaNumero;
    /** Nombre del mozo. */
    private String mozoNombre;
    /** Minutos desde que se envió. */
    private int minutos;
    /** Importe de la línea. */
    private BigDecimal importe;
    /** Si el producto está disponible. */
    private boolean productoDisponible;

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
     * Devuelve: id del producto.
     *
     * @return id del producto
     */
    public int getProductoId() { return productoId; }
    /**
     * Asigna: id del producto.
     *
     * @param productoId id del producto
     */
    public void setProductoId(int productoId) { this.productoId = productoId; }
    /**
     * Devuelve: cantidad.
     *
     * @return cantidad
     */
    public int getCantidad() { return cantidad; }
    /**
     * Asigna: cantidad.
     *
     * @param cantidad cantidad
     */
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    /**
     * Devuelve: precio unitario.
     *
     * @return precio unitario
     */
    public BigDecimal getPrecioUnit() { return precioUnit; }
    /**
     * Asigna: precio unitario.
     *
     * @param precioUnit precio unitario
     */
    public void setPrecioUnit(BigDecimal precioUnit) { this.precioUnit = precioUnit; }
    /**
     * Devuelve: nota.
     *
     * @return nota
     */
    public String getNota() { return nota; }
    /**
     * Asigna: nota.
     *
     * @param nota nota
     */
    public void setNota(String nota) { this.nota = nota; }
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
     * Devuelve: fecha y hora en que se envió a cocina o bar.
     *
     * @return fecha y hora en que se envió a cocina o bar
     */
    public java.sql.Timestamp getEnviadoEn() { return enviadoEn; }
    /**
     * Asigna: fecha y hora en que se envió a cocina o bar.
     *
     * @param enviadoEn fecha y hora en que se envió a cocina o bar
     */
    public void setEnviadoEn(java.sql.Timestamp enviadoEn) { this.enviadoEn = enviadoEn; }
    /**
     * Devuelve: incidencia anotada.
     *
     * @return incidencia anotada
     */
    public String getIncidencia() { return incidencia; }
    /**
     * Asigna: incidencia anotada.
     *
     * @param incidencia incidencia anotada
     */
    public void setIncidencia(String incidencia) { this.incidencia = incidencia; }
    /**
     * Devuelve: nombre del producto.
     *
     * @return nombre del producto
     */
    public String getProductoNombre() { return productoNombre; }
    /**
     * Asigna: nombre del producto.
     *
     * @param productoNombre nombre del producto
     */
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    /**
     * Devuelve: área que prepara: cocina o bar.
     *
     * @return área que prepara: cocina o bar
     */
    public String getDestino() { return destino; }
    /**
     * Asigna: área que prepara: cocina o bar.
     *
     * @param destino área que prepara: cocina o bar
     */
    public void setDestino(String destino) { this.destino = destino; }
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
     * Devuelve: minutos desde que se envió.
     *
     * @return minutos desde que se envió
     */
    public int getMinutos() { return minutos; }
    /**
     * Asigna: minutos desde que se envió.
     *
     * @param minutos minutos desde que se envió
     */
    public void setMinutos(int minutos) { this.minutos = minutos; }
    /**
     * Devuelve: importe de la línea.
     *
     * @return importe de la línea
     */
    public BigDecimal getImporte() { return importe; }
    /**
     * Asigna: importe de la línea.
     *
     * @param importe importe de la línea
     */
    public void setImporte(BigDecimal importe) { this.importe = importe; }
    /**
     * Devuelve: si el producto está disponible.
     *
     * @return si el producto está disponible
     */
    public boolean isProductoDisponible() { return productoDisponible; }
    /**
     * Asigna: si el producto está disponible.
     *
     * @param productoDisponible si el producto está disponible
     */
    public void setProductoDisponible(boolean productoDisponible) { this.productoDisponible = productoDisponible; }
}
