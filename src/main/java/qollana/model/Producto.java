package qollana.model;

import java.math.BigDecimal;

/** Modelo Producto: datos de una fila de la base de datos. */
public class Producto {
    private int id;
    private int categoriaId;
    private String nombre;
    private BigDecimal precio;
    private boolean disponible;
    private boolean activo;
    private String categoriaNombre;
    private String destino;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
}
