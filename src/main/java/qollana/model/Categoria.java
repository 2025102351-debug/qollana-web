package qollana.model;

/** Modelo Categoria: datos de una fila de la base de datos. */
public class Categoria {
    private int id;
    private String nombre;
    private String destino;
    private int productos;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public int getProductos() { return productos; }
    public void setProductos(int productos) { this.productos = productos; }
}
