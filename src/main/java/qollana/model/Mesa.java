package qollana.model;

import java.math.BigDecimal;

/**
 * Modelo Mesa: datos de una fila de la base de datos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class Mesa {
    /** Crea un objeto vacío; lo llena Mapeador con los datos de la base o el controlador con el formulario. */
    public Mesa() {}

    /** Identificador en la base de datos. */
    private int id;
    /** Número. */
    private int numero;
    /** Zona (Salón principal, Barra o Balcón). */
    private String zona;
    /** Cantidad de personas que entran en la mesa. */
    private int capacidad;
    /** Estado. */
    private String estado;
    /** Id del pedido. */
    private int pedidoId;
    /** Total. */
    private BigDecimal total;
    /** Hora de la reserva de hoy. */
    private java.sql.Time reservaHora;
    /** Cliente de la reserva de hoy. */
    private String reservaCliente;
    /** Etiqueta de la mesa en el croquis (1–12, B1–B3, A1–A2). */
    private String etiqueta;          // nombre en el croquis (1..12, B1..B3, A1..A2)
    /** Posición horizontal (X) de la mesa en el plano. */
    private Integer posX, posY, ancho, alto;  // ubicación en el plano; null = sin ubicar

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
     * Devuelve: número.
     *
     * @return número
     */
    public int getNumero() { return numero; }
    /**
     * Asigna: número.
     *
     * @param numero número
     */
    public void setNumero(int numero) { this.numero = numero; }
    /**
     * Devuelve: zona (Salón principal, Barra o Balcón).
     *
     * @return zona (Salón principal, Barra o Balcón)
     */
    public String getZona() { return zona; }
    /**
     * Asigna: zona (Salón principal, Barra o Balcón).
     *
     * @param zona zona (salón principal, barra o balcón)
     */
    public void setZona(String zona) { this.zona = zona; }
    /**
     * Devuelve: cantidad de personas que entran en la mesa.
     *
     * @return cantidad de personas que entran en la mesa
     */
    public int getCapacidad() { return capacidad; }
    /**
     * Asigna: cantidad de personas que entran en la mesa.
     *
     * @param capacidad cantidad de personas que entran en la mesa
     */
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }
    /**
     * Devuelve: estado.
     *
     * @return estado
     */
    public String getEstado() { return estado; }
    /**
     * Asigna: estado.
     *
     * @param estado estado
     */
    public void setEstado(String estado) { this.estado = estado; }
    /**
     * Devuelve: id del pedido.
     *
     * @return id del pedido
     */
    public int getPedidoId() { return pedidoId; }
    /**
     * Asigna: id del pedido.
     *
     * @param pedidoId id del pedido
     */
    public void setPedidoId(int pedidoId) { this.pedidoId = pedidoId; }
    /**
     * Devuelve: total.
     *
     * @return total
     */
    public BigDecimal getTotal() { return total; }
    /**
     * Asigna: total.
     *
     * @param total total
     */
    public void setTotal(BigDecimal total) { this.total = total; }
    /**
     * Devuelve: hora de la reserva de hoy.
     *
     * @return hora de la reserva de hoy
     */
    public java.sql.Time getReservaHora() { return reservaHora; }
    /**
     * Asigna: hora de la reserva de hoy.
     *
     * @param reservaHora hora de la reserva de hoy
     */
    public void setReservaHora(java.sql.Time reservaHora) { this.reservaHora = reservaHora; }
    /**
     * Devuelve: cliente de la reserva de hoy.
     *
     * @return cliente de la reserva de hoy
     */
    public String getReservaCliente() { return reservaCliente; }
    /**
     * Asigna: cliente de la reserva de hoy.
     *
     * @param reservaCliente cliente de la reserva de hoy
     */
    public void setReservaCliente(String reservaCliente) { this.reservaCliente = reservaCliente; }

    /**
     * Devuelve: etiqueta de la mesa en el croquis (1–12, B1–B3, A1–A2).
     *
     * @return etiqueta de la mesa en el croquis (1–12, B1–B3, A1–A2)
     */
    public String getEtiqueta() { return etiqueta; }
    /**
     * Asigna: etiqueta de la mesa en el croquis (1–12, B1–B3, A1–A2).
     *
     * @param etiqueta etiqueta de la mesa en el croquis (1–12, b1–b3, a1–a2)
     */
    public void setEtiqueta(String etiqueta) { this.etiqueta = etiqueta; }
    /**
     * Devuelve: posición horizontal (X) de la mesa en el plano.
     *
     * @return posición horizontal (X) de la mesa en el plano
     */
    public Integer getPosX() { return posX; }
    /**
     * Asigna: posición horizontal (X) de la mesa en el plano.
     *
     * @param posX posición horizontal (x) de la mesa en el plano
     */
    public void setPosX(Integer posX) { this.posX = posX; }
    /**
     * Devuelve: posición vertical (Y) de la mesa en el plano.
     *
     * @return posición vertical (Y) de la mesa en el plano
     */
    public Integer getPosY() { return posY; }
    /**
     * Asigna: posición vertical (Y) de la mesa en el plano.
     *
     * @param posY posición vertical (y) de la mesa en el plano
     */
    public void setPosY(Integer posY) { this.posY = posY; }
    /**
     * Devuelve: ancho de la mesa en el plano.
     *
     * @return ancho de la mesa en el plano
     */
    public Integer getAncho() { return ancho; }
    /**
     * Asigna: ancho de la mesa en el plano.
     *
     * @param ancho ancho de la mesa en el plano
     */
    public void setAncho(Integer ancho) { this.ancho = ancho; }
    /**
     * Devuelve: alto de la mesa en el plano.
     *
     * @return alto de la mesa en el plano
     */
    public Integer getAlto() { return alto; }
    /**
     * Asigna: alto de la mesa en el plano.
     *
     * @param alto alto de la mesa en el plano
     */
    public void setAlto(Integer alto) { this.alto = alto; }

    /**
     * Nombre visible de la mesa: la etiqueta del croquis o, si no tiene, su número.
     *
     * @return nombre
     */
    public String getNombre() { return etiqueta == null || etiqueta.isBlank() ? String.valueOf(numero) : etiqueta; }
    /**
     * Devuelve: ubicada.
     *
     * @return ubicada
     */
    public boolean isUbicada() { return posX != null && posY != null; }

    /**
     * Devuelve: libre.
     *
     * @return libre
     */
    public boolean isLibre() { return "libre".equals(estado); }
}
