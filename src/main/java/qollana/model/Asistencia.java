package qollana.model;

/**
 * Modelo Asistencia: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Asistencia {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Asistencia() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Id del usuario. */
    private int usuarioId;
    /** Fecha. */
    private java.sql.Date fecha;
    /** Hora de ingreso. */
    private java.sql.Time horaIngreso;
    /** Hora de salida. */
    private java.sql.Time horaSalida;
    /** Si la marcación fue fuera del horario. */
    private boolean fueraHorario;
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
     * Devuelve: hora de ingreso.
     *
     * @return hora de ingreso
     */
    public java.sql.Time getHoraIngreso() { return horaIngreso; }
    /**
     * Asigna: hora de ingreso.
     *
     * @param horaIngreso hora de ingreso
     */
    public void setHoraIngreso(java.sql.Time horaIngreso) { this.horaIngreso = horaIngreso; }
    /**
     * Devuelve: hora de salida.
     *
     * @return hora de salida
     */
    public java.sql.Time getHoraSalida() { return horaSalida; }
    /**
     * Asigna: hora de salida.
     *
     * @param horaSalida hora de salida
     */
    public void setHoraSalida(java.sql.Time horaSalida) { this.horaSalida = horaSalida; }
    /**
     * Devuelve: si la marcación fue fuera del horario.
     *
     * @return si la marcación fue fuera del horario
     */
    public boolean isFueraHorario() { return fueraHorario; }
    /**
     * Asigna: si la marcación fue fuera del horario.
     *
     * @param fueraHorario si la marcación fue fuera del horario
     */
    public void setFueraHorario(boolean fueraHorario) { this.fueraHorario = fueraHorario; }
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
