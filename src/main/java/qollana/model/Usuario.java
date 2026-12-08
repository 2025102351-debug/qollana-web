package qollana.model;

/** Modelo Usuario: datos de una fila de la base de datos. */
public class Usuario {
    private int id;
    private String nombres;
    private String usuario;
    private String clave;
    private String dni;
    private String telefono;
    private int rolId;
    private boolean activo;
    private java.sql.Timestamp creadoEn;
    private String rolNombre;
    private String claves;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public int getRolId() { return rolId; }
    public void setRolId(int rolId) { this.rolId = rolId; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public java.sql.Timestamp getCreadoEn() { return creadoEn; }
    public void setCreadoEn(java.sql.Timestamp creadoEn) { this.creadoEn = creadoEn; }
    public String getRolNombre() { return rolNombre; }
    public void setRolNombre(String rolNombre) { this.rolNombre = rolNombre; }
    public String getClaves() { return claves; }
    public void setClaves(String claves) { this.claves = claves; }

    /** Claves de los módulos habilitados, por ejemplo [VENTA, PAGOS]. */
    public java.util.List<String> getListaModulos() {
        return claves == null || claves.isEmpty() ? java.util.List.of() : java.util.List.of(claves.split(","));
    }
    public String getPrimerNombre() { return nombres == null ? "" : nombres.trim().split("\\s+")[0]; }
}
