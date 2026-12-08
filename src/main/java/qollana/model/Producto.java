package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Producto: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Producto {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Producto() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id de la categoría. */
    private int categoriaId;
    /** Nombre. */
    private String nombre;
    /** Precio con IGV. */
    private BigDecimal precio;
    /** Si está disponible (no agotado). */
    private boolean disponible;
    /** Si está activo. */
    private boolean activo;
    /** Nombre de la categoría. */
    private String categoriaNombre;
    /** Área que prepara: cocina o bar. */
    private String destino;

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
     * Devuelve: id de la categoría.
     *
     * @return id de la categoría
     */
    public int getCategoriaId() { return categoriaId; }
    /**
     * Asigna: id de la categoría.
     *
     * @param categoriaId id de la categoría
     */
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }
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
     * Devuelve: precio con IGV.
     *
     * @return precio con IGV
     */
    public BigDecimal getPrecio() { return precio; }
    /**
     * Asigna: precio con IGV.
     *
     * @param precio precio con igv
     */
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    /**
     * Devuelve: si está disponible (no agotado).
     *
     * @return si está disponible (no agotado)
     */
    public boolean isDisponible() { return disponible; }
    /**
     * Asigna: si está disponible (no agotado).
     *
     * @param disponible si está disponible (no agotado)
     */
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    /**
     * Devuelve: si está activo.
     *
     * @return si está activo
     */
    public boolean isActivo() { return activo; }
    /**
     * Asigna: si está activo.
     *
     * @param activo si está activo
     */
    public void setActivo(boolean activo) { this.activo = activo; }
    /**
     * Devuelve: nombre de la categoría.
     *
     * @return nombre de la categoría
     */
    public String getCategoriaNombre() { return categoriaNombre; }
    /**
     * Asigna: nombre de la categoría.
     *
     * @param categoriaNombre nombre de la categoría
     */
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }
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
}
