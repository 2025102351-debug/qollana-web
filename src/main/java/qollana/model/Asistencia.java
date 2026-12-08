package qollana.model;

/** Modelo Asistencia: datos de una fila de la base de datos. */
public class Asistencia {
    private int id;
    private int usuarioId;
    private java.sql.Date fecha;
    private java.sql.Time horaIngreso;
    private java.sql.Time horaSalida;
    private boolean fueraHorario;
    private String nombres;
    private String rolNombre;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public java.sql.Date getFecha() { return fecha; }
    public void setFecha(java.sql.Date fecha) { this.fecha = fecha; }
    public java.sql.Time getHoraIngreso() { return horaIngreso; }
    public void setHoraIngreso(java.sql.Time horaIngreso) { this.horaIngreso = horaIngreso; }
    public java.sql.Time getHoraSalida() { return horaSalida; }
    public void setHoraSalida(java.sql.Time horaSalida) { this.horaSalida = horaSalida; }
    public boolean isFueraHorario() { return fueraHorario; }
    public void setFueraHorario(boolean fueraHorario) { this.fueraHorario = fueraHorario; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getRolNombre() { return rolNombre; }
    public void setRolNombre(String rolNombre) { this.rolNombre = rolNombre; }
}
