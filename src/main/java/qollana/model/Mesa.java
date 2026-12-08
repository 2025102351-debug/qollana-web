package qollana.model;

import java.math.BigDecimal;

/** Modelo Mesa: datos de una fila de la base de datos. */
public class Mesa {
    private int id;
    private int numero;
    private String zona;
    private int capacidad;
    private String estado;
    private int pedidoId;
    private BigDecimal total;
    private java.sql.Time reservaHora;
    private String reservaCliente;
    private String etiqueta;          // nombre en el croquis (1..12, B1..B3, A1..A2)
    private Integer posX, posY, ancho, alto;  // ubicación en el plano; null = sin ubicar

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }
    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getPedidoId() { return pedidoId; }
    public void setPedidoId(int pedidoId) { this.pedidoId = pedidoId; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public java.sql.Time getReservaHora() { return reservaHora; }
    public void setReservaHora(java.sql.Time reservaHora) { this.reservaHora = reservaHora; }
    public String getReservaCliente() { return reservaCliente; }
    public void setReservaCliente(String reservaCliente) { this.reservaCliente = reservaCliente; }

    public String getEtiqueta() { return etiqueta; }
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }
    public Integer getPosX() { return posX; }
    public void setPosX(Integer posX) { this.posX = posX; }
    public Integer getPosY() { return posY; }
    public void setPosY(Integer posY) { this.posY = posY; }
    public Integer getAncho() { return ancho; }
    public void setAncho(Integer ancho) { this.ancho = ancho; }
    public Integer getAlto() { return alto; }
    public void setAlto(Integer alto) { this.alto = alto; }

    /** Nombre visible de la mesa: la etiqueta del croquis o, si no tiene, su número. */
    public String getNombre() { return etiqueta == null || etiqueta.isBlank() ? String.valueOf(numero) : etiqueta; }
    public boolean isUbicada() { return posX != null && posY != null; }

    public boolean isLibre() { return "libre".equals(estado); }
}
