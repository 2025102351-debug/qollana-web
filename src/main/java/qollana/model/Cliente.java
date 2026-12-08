package qollana.model;

/**
 * Modelo Cliente: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Cliente {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Cliente() {}

    /** Identificador en la base de datos. */
    private int id;
    /** DNI o RUC. */
    private String documento;
    /** Nombre. */
    private String nombre;
    /** Teléfono. */
    private String telefono;
    /** Correo electrónico. */
    private String email;
    /** Fecha y hora de registro. */
    private java.sql.Timestamp creadoEn;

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
     * Devuelve: dNI o RUC.
     *
     * @return dNI o RUC
     */
    public String getDocumento() { return documento; }

    /**
     * Tipo de cliente según su documento, para distinguirlo en la lista: DNI = persona,
     * RUC 10 = persona con negocio, RUC 20 = empresa.
     *
     * @return «Persona», «Persona con RUC» o «Empresa»
     */
    public String getTipo() {
        if (documento == null || documento.length() != 11) return "Persona";
        return documento.startsWith("20") ? "Empresa" : "Persona con RUC";
    }
    /**
     * Asigna: dNI o RUC.
     *
     * @param documento dni o ruc
     */
    public void setDocumento(String documento) { this.documento = documento; }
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
     * Devuelve: correo electrónico.
     *
     * @return correo electrónico
     */
    public String getEmail() { return email; }
    /**
     * Asigna: correo electrónico.
     *
     * @param email correo electrónico
     */
    public void setEmail(String email) { this.email = email; }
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
}
