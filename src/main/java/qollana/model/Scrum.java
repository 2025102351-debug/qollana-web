package qollana.model;

/** Modelo Scrum: datos de una fila de la base de datos. */
public class Scrum {
    private int id;
    private int usuarioId;
    private java.sql.Date fecha;
    private String ayer;
    private String hoy;
    private String impedimentos;
    private String nombres;
    private String rolNombre;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public java.sql.Date getFecha() { return fecha; }
    public void setFecha(java.sql.Date fecha) { this.fecha = fecha; }
    public String getAyer() { return ayer; }
    public void setAyer(String ayer) { this.ayer = ayer; }
    public String getHoy() { return hoy; }
    public void setHoy(String hoy) { this.hoy = hoy; }
    public String getImpedimentos() { return impedimentos; }
    public void setImpedimentos(String impedimentos) { this.impedimentos = impedimentos; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getRolNombre() { return rolNombre; }
    public void setRolNombre(String rolNombre) { this.rolNombre = rolNombre; }
}
