package qollana.model;

/**
 * Modelo Categoria: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Categoria {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Categoria() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Nombre. */
    private String nombre;
    /** Área que prepara: cocina o bar. */
    private String destino;
    /** Cantidad de productos. */
    private int productos;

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
     * Devuelve: cantidad de productos.
     *
     * @return cantidad de productos
     */
    public int getProductos() { return productos; }
    /**
     * Asigna: cantidad de productos.
     *
     * @param productos cantidad de productos
     */
    public void setProductos(int productos) { this.productos = productos; }
}
