package qollana.model;

/** Modelo Cliente: datos de una fila de la base de datos. */
public class Cliente {
    private int id;
    private String documento;
    private String nombre;
    private String telefono;
    private String email;
    private java.sql.Timestamp creadoEn;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public java.sql.Timestamp getCreadoEn() { return creadoEn; }
    public void setCreadoEn(java.sql.Timestamp creadoEn) { this.creadoEn = creadoEn; }
}
