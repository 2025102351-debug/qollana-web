package qollana.model;

/**
 * Modelo Usuario: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Usuario {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Usuario() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Nombres y apellidos. */
    private String nombres;
    /** Nombre de usuario. */
    private String usuario;
    /** Contraseña guardada con hash PBKDF2. */
    private String clave;
    /** DNI. */
    private String dni;
    /** Teléfono. */
    private String telefono;
    /** Id del rol. */
    private int rolId;
    /** Si está activo. */
    private boolean activo;
    /** Fecha y hora de registro. */
    private java.sql.Timestamp creadoEn;
    /** Nombre del rol. */
    private String rolNombre;
    /** Claves de los módulos habilitados, separadas por coma. */
    private String claves;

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
     * Devuelve: nombres y apellidos.
     *
     * @return nombres y apellidos
     */
    public String getNombres() { return nombres; }
    /**
     * Asigna: nombres y apellidos.
     *
     * @param nombres nombres y apellidos
     */
    public void setNombres(String nombres) { this.nombres = nombres; }
    /**
     * Devuelve: nombre de usuario.
     *
     * @return nombre de usuario
     */
    public String getUsuario() { return usuario; }
    /**
     * Asigna: nombre de usuario.
     *
     * @param usuario nombre de usuario
     */
    public void setUsuario(String usuario) { this.usuario = usuario; }
    /**
     * Devuelve: contraseña guardada con hash PBKDF2.
     *
     * @return contraseña guardada con hash PBKDF2
     */
    public String getClave() { return clave; }
    /**
     * Asigna: contraseña guardada con hash PBKDF2.
     *
     * @param clave contraseña guardada con hash PBKDF2
     */
    public void setClave(String clave) { this.clave = clave; }
    /**
     * Devuelve: dNI.
     *
     * @return dNI
     */
    public String getDni() { return dni; }
    /**
     * Asigna: dNI.
     *
     * @param dni dni
     */
    public void setDni(String dni) { this.dni = dni; }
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
     * Devuelve: id del rol.
     *
     * @return id del rol
     */
    public int getRolId() { return rolId; }
    /**
     * Asigna: id del rol.
     *
     * @param rolId id del rol
     */
    public void setRolId(int rolId) { this.rolId = rolId; }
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
     * Devuelve: nombre del rol.
     *
     * @return nombre del rol
     */
    public String getRolNombre() { return rolNombre; }
    /**
     * Asigna: nombre del rol.
     *
     * @param rolNombre nombre del rol
     */
    public void setRolNombre(String rolNombre) { this.rolNombre = rolNombre; }
    /**
     * Devuelve: claves de los módulos habilitados, separadas por coma.
     *
     * @return claves de los módulos habilitados, separadas por coma
     */
    public String getClaves() { return claves; }
    /**
     * Asigna: claves de los módulos habilitados, separadas por coma.
     *
     * @param claves claves de los módulos habilitados, separadas por coma
     */
    public void setClaves(String claves) { this.claves = claves; }

    /**
     * Claves de los módulos habilitados, por ejemplo [VENTA, PAGOS].
     *
     * @return lista modulos
     */
    public java.util.List<String> getListaModulos() {
        return claves == null || claves.isEmpty() ? java.util.List.of() : java.util.List.of(claves.split(","));
    }
    /**
     * Devuelve: primer nombre.
     *
     * @return primer nombre
     */
    public String getPrimerNombre() { return nombres == null ? "" : nombres.trim().split("\\s+")[0]; }
}
