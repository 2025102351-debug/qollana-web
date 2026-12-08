package qollana.model;

/**
 * Modelo Proveedor: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Proveedor {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Proveedor() {}

    /** Identificador en la base de datos. */
    private int id;
    /** RUC. */
    private String ruc;
    /** Razón social. */
    private String razonSocial;
    /** Teléfono. */
    private String telefono;
    /** Dirección. */
    private String direccion;
    /** Si está activo. */
    private boolean activo;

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
     * Devuelve: rUC.
     *
     * @return rUC
     */
    public String getRuc() { return ruc; }
    /**
     * Asigna: rUC.
     *
     * @param ruc ruc
     */
    public void setRuc(String ruc) { this.ruc = ruc; }
    /**
     * Devuelve: razón social.
     *
     * @return razón social
     */
    public String getRazonSocial() { return razonSocial; }
    /**
     * Asigna: razón social.
     *
     * @param razonSocial razón social
     */
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }
    /**
     * Devuelve: teléfono.
     *
     * @return teléfono
     */
    public String getTelefono() { return telefono; }
    /**
     * Asigna: teléfono.
     *
     * @param telefono teléfono
     */
    public void setTelefono(String telefono) { this.telefono = telefono; }
    /**
     * Devuelve: dirección.
     *
     * @return dirección
     */
    public String getDireccion() { return direccion; }
    /**
     * Asigna: dirección.
     *
     * @param direccion dirección
     */
    public void setDireccion(String direccion) { this.direccion = direccion; }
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
}
