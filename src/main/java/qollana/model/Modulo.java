package qollana.model;

/**
 * Modelo Modulo: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Modulo {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Modulo() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Clave del módulo en la base de datos. */
    private String clave;
    /** Nombre. */
    private String nombre;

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
     * Devuelve: clave del módulo en la base de datos.
     *
     * @return clave del módulo en la base de datos
     */
    public String getClave() { return clave; }
    /**
     * Asigna: clave del módulo en la base de datos.
     *
     * @param clave clave del módulo en la base de datos
     */
    public void setClave(String clave) { this.clave = clave; }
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
}
