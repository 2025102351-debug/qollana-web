package qollana.model;

/**
 * Modelo Scrum: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Scrum {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Scrum() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del usuario. */
    private int usuarioId;
    /** Fecha. */
    private java.sql.Date fecha;
    /** Lo que hizo ayer. */
    private String ayer;
    /** Lo que hará hoy. */
    private String hoy;
    /** Lo que le impide avanzar. */
    private String impedimentos;
    /** Nombres y apellidos. */
    private String nombres;
    /** Nombre del rol. */
    private String rolNombre;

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
     * Devuelve: id del usuario.
     *
     * @return id del usuario
     */
    public int getUsuarioId() { return usuarioId; }
    /**
     * Asigna: id del usuario.
     *
     * @param usuarioId id del usuario
     */
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    /**
     * Devuelve: fecha.
     *
     * @return fecha
     */
    public java.sql.Date getFecha() { return fecha; }
    /**
     * Asigna: fecha.
     *
     * @param fecha fecha
     */
    public void setFecha(java.sql.Date fecha) { this.fecha = fecha; }
    /**
     * Devuelve: lo que hizo ayer.
     *
     * @return lo que hizo ayer
     */
    public String getAyer() { return ayer; }
    /**
     * Asigna: lo que hizo ayer.
     *
     * @param ayer lo que hizo ayer
     */
    public void setAyer(String ayer) { this.ayer = ayer; }
    /**
     * Devuelve: lo que hará hoy.
     *
     * @return lo que hará hoy
     */
    public String getHoy() { return hoy; }
    /**
     * Asigna: lo que hará hoy.
     *
     * @param hoy lo que hará hoy
     */
    public void setHoy(String hoy) { this.hoy = hoy; }
    /**
     * Devuelve: lo que le impide avanzar.
     *
     * @return lo que le impide avanzar
     */
    public String getImpedimentos() { return impedimentos; }
    /**
     * Asigna: lo que le impide avanzar.
     *
     * @param impedimentos lo que le impide avanzar
     */
    public void setImpedimentos(String impedimentos) { this.impedimentos = impedimentos; }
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
}
