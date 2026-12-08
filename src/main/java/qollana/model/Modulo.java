package qollana.model;

/** Modelo Modulo: datos de una fila de la base de datos. */
public class Modulo {
    private int id;
    private String clave;
    private String nombre;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
