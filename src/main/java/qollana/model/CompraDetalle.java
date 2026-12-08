package qollana.model;

import java.math.BigDecimal;

/** Modelo CompraDetalle: datos de una fila de la base de datos. */
public class CompraDetalle {
    private int id;
    private int compraId;
    private int insumoId;
    private BigDecimal cantidad;
    private BigDecimal costoUnit;
    private String insumoNombre;
    private String unidad;
    private BigDecimal importe;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCompraId() { return compraId; }
    public void setCompraId(int compraId) { this.compraId = compraId; }
    public int getInsumoId() { return insumoId; }
    public void setInsumoId(int insumoId) { this.insumoId = insumoId; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
    public BigDecimal getCostoUnit() { return costoUnit; }
    public void setCostoUnit(BigDecimal costoUnit) { this.costoUnit = costoUnit; }
    public String getInsumoNombre() { return insumoNombre; }
    public void setInsumoNombre(String insumoNombre) { this.insumoNombre = insumoNombre; }
    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }
    public BigDecimal getImporte() { return importe; }
    public void setImporte(BigDecimal importe) { this.importe = importe; }
}
