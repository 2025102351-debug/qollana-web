package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo CompraDetalle: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class CompraDetalle {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public CompraDetalle() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id de la compra. */
    private int compraId;
    /** Id del insumo. */
    private int insumoId;
    /** Cantidad. */
    private BigDecimal cantidad;
    /** Costo unitario. */
    private BigDecimal costoUnit;
    /** Nombre del insumo. */
    private String insumoNombre;
    /** Unidad de medida. */
    private String unidad;
    /** Importe de la línea. */
    private BigDecimal importe;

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
     * Devuelve: id de la compra.
     *
     * @return id de la compra
     */
    public int getCompraId() { return compraId; }
    /**
     * Asigna: id de la compra.
     *
     * @param compraId id de la compra
     */
    public void setCompraId(int compraId) { this.compraId = compraId; }
    /**
     * Devuelve: id del insumo.
     *
     * @return id del insumo
     */
    public int getInsumoId() { return insumoId; }
    /**
     * Asigna: id del insumo.
     *
     * @param insumoId id del insumo
     */
    public void setInsumoId(int insumoId) { this.insumoId = insumoId; }
    /**
     * Devuelve: cantidad.
     *
     * @return cantidad
     */
    public BigDecimal getCantidad() { return cantidad; }
    /**
     * Asigna: cantidad.
     *
     * @param cantidad cantidad
     */
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    /**
     * Devuelve: costo unitario.
     *
     * @return costo unitario
     */
    public BigDecimal getCostoUnit() { return costoUnit; }
    /**
     * Asigna: costo unitario.
     *
     * @param costoUnit costo unitario
     */
    public void setCostoUnit(BigDecimal costoUnit) { this.costoUnit = costoUnit; }
    /**
     * Devuelve: nombre del insumo.
     *
     * @return nombre del insumo
     */
    public String getInsumoNombre() { return insumoNombre; }
    /**
     * Asigna: nombre del insumo.
     *
     * @param insumoNombre nombre del insumo
     */
    public void setInsumoNombre(String insumoNombre) { this.insumoNombre = insumoNombre; }
    /**
     * Devuelve: unidad de medida.
     *
     * @return unidad de medida
     */
    public String getUnidad() { return unidad; }
    /**
     * Asigna: unidad de medida.
     *
     * @param unidad unidad de medida
     */
    public void setUnidad(String unidad) { this.unidad = unidad; }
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
}
