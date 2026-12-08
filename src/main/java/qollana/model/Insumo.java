package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Insumo: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Insumo {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Insumo() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Nombre. */
    private String nombre;
    /** Categoría. */
    private String categoria;
    /** Área dueña del stock: cocina, bar o general. */
    private String area;
    /** Unidad de medida. */
    private String unidad;
    /** Stock actual. */
    private BigDecimal stockActual;
    /** Stock mínimo. */
    private BigDecimal stockMinimo;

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
     * Devuelve: nombre.
     *
     * @return nombre
     */
    public String getNombre() { return nombre; }
    /**
     * Asigna: nombre.
     *
     * @param nombre nombre
     */
    public void setNombre(String nombre) { this.nombre = nombre; }
    /**
     * Devuelve: categoría.
     *
     * @return categoría
     */
    public String getCategoria() { return categoria; }
    /**
     * Asigna: categoría.
     *
     * @param categoria categoría
     */
    public void setCategoria(String categoria) { this.categoria = categoria; }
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
     * Devuelve: stock actual.
     *
     * @return stock actual
     */
    public BigDecimal getStockActual() { return stockActual; }
    /**
     * Asigna: stock actual.
     *
     * @param stockActual stock actual
     */
    public void setStockActual(BigDecimal stockActual) { this.stockActual = stockActual; }
    /**
     * Devuelve: stock mínimo.
     *
     * @return stock mínimo
     */
    public BigDecimal getStockMinimo() { return stockMinimo; }
    /**
     * Asigna: stock mínimo.
     *
     * @param stockMinimo stock mínimo
     */
    public void setStockMinimo(BigDecimal stockMinimo) { this.stockMinimo = stockMinimo; }

    /**
     * Devuelve: bajo minimo.
     *
     * @return bajo minimo
     */
    public boolean isBajoMinimo() { return stockActual.compareTo(stockMinimo) < 0; }

    /**
     * Devuelve: área dueña del stock: cocina, bar o general.
     *
     * @return área dueña del stock: cocina, bar o general
     */
    public String getArea() { return area; }
    /**
     * Asigna: área dueña del stock: cocina, bar o general.
     *
     * @param area área dueña del stock: cocina, bar o general
     */
    public void setArea(String area) { this.area = area; }
}
