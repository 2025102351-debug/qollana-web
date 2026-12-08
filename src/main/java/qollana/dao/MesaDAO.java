package qollana.dao;

import java.util.List;
import qollana.model.Mesa;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * Mapa de salón: mesas y su estado.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class MesaDAO {
    /** Crea el acceso a datos. */
    public MesaDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT m.id,m.numero,m.zona,m.capacidad,m.estado,m.etiqueta,m.pos_x,m.pos_y,m.ancho,m.alto,"
        + "(SELECT p.id FROM pedidos p WHERE p.mesa_id=m.id AND p.estado='abierto' LIMIT 1) AS pedido_id,"
        + "(SELECT ROUND(SUM(d.cantidad*d.precio_unit*(1-p.descuento_pct/100)),2) FROM pedidos p "
        + "   JOIN pedido_detalle d ON d.pedido_id=p.id WHERE p.mesa_id=m.id AND p.estado='abierto') AS total,"
        + "(SELECT r.hora FROM reservas r WHERE r.mesa_id=m.id AND r.fecha=CURDATE() AND r.estado IN ('pendiente','confirmada') "
        + "   ORDER BY r.hora LIMIT 1) AS reserva_hora,"
        + "(SELECT c.nombre FROM reservas r JOIN clientes c ON c.id=r.cliente_id WHERE r.mesa_id=m.id AND r.fecha=CURDATE() "
        + "   AND r.estado IN ('pendiente','confirmada') ORDER BY r.hora LIMIT 1) AS reserva_cliente "
        + "FROM mesas m";

    /**
     * Mesas con su estado, el total de su pedido abierto y la reserva de hoy.
     *
     * @return la lista de mesas
     */
    public List<Mesa> listar() { return Jdbc.lista(Mesa.class, BASE + " ORDER BY m.numero"); }

    /**
     * Busca una mesa por su id.
     *
     * @param id id del registro
     * @return la mesa, o null si no existe
     */
    public Mesa porId(int id) { return Jdbc.uno(Mesa.class, BASE + " WHERE m.id=?", id); }

    /**
     * Valida y guarda una mesa y su ubicación en el croquis.
     *
     * @param m mesa a guardar
     */
    public void guardar(Mesa m) {
        if (m.getNumero() <= 0) throw new AppException("El número de mesa debe ser mayor que cero.");
        if (m.getCapacidad() <= 0 || m.getCapacidad() > 30) throw new AppException("La capacidad debe estar entre 1 y 30 personas.");
        if (!List.of("Salón principal", "Balcón", "Barra").contains(m.getZona())) throw new AppException("Elige una zona válida.");
        if (Jdbc.cuenta("SELECT COUNT(*) FROM mesas WHERE numero=? AND id<>?", m.getNumero(), m.getId()) > 0)
            throw new AppException("Ya existe la mesa " + m.getNumero() + ".");
        String et = m.getEtiqueta() == null ? "" : m.getEtiqueta().trim().toUpperCase();
        if (!et.isEmpty() && !et.matches("[A-Z0-9]{1,4}")) throw new AppException("La etiqueta debe tener de 1 a 4 letras o números (por ejemplo 7, B1 o A2).");
        if (!et.isEmpty() && Jdbc.cuenta("SELECT COUNT(*) FROM mesas WHERE etiqueta=? AND id<>?", et, m.getId()) > 0)
            throw new AppException("Ya hay otra mesa con la etiqueta " + et + ".");
        m.setEtiqueta(et.isEmpty() ? null : et);
        if ((m.getPosX() == null) != (m.getPosY() == null)) throw new AppException("Para ubicar la mesa en el plano indica X e Y (o deja ambos vacíos).");
        if (m.getPosX() != null && (m.getPosX() < 0 || m.getPosX() > 500 || m.getPosY() < 0 || m.getPosY() > 780))
            throw new AppException("La posición debe estar dentro del plano: X entre 0 y 500, Y entre 0 y 780.");
        if (m.getAncho() != null && (m.getAncho() < 20 || m.getAncho() > 150)) throw new AppException("El ancho debe estar entre 20 y 150.");
        if (m.getAlto() != null && (m.getAlto() < 20 || m.getAlto() > 150)) throw new AppException("El alto debe estar entre 20 y 150.");
        if (m.getId() == 0)
            Jdbc.inserta("INSERT INTO mesas (numero,zona,capacidad,etiqueta,pos_x,pos_y,ancho,alto) VALUES (?,?,?,?,?,?,?,?)",
                m.getNumero(), m.getZona(), m.getCapacidad(), m.getEtiqueta(), m.getPosX(), m.getPosY(), m.getAncho(), m.getAlto());
        else
            Jdbc.actualiza("UPDATE mesas SET numero=?,zona=?,capacidad=?,etiqueta=?,pos_x=?,pos_y=?,ancho=?,alto=? WHERE id=?",
                m.getNumero(), m.getZona(), m.getCapacidad(), m.getEtiqueta(), m.getPosX(), m.getPosY(), m.getAncho(), m.getAlto(), m.getId());
    }

    /**
     * Mesas para la página pública: una mesa no está disponible si ese día tiene reserva vigente, o si es hoy
     * y no está libre.
     *
     * @param fecha fecha
     * @param esHoy true si la fecha es hoy
     * @return la lista de mesas
     */
    public List<Mesa> disponibilidad(java.sql.Date fecha, boolean esHoy) {
        List<Mesa> mesas = listar();
        for (Mesa m : mesas) {
            boolean reservada = Jdbc.cuenta("SELECT COUNT(*) FROM reservas WHERE mesa_id=? AND fecha=? AND estado IN ('pendiente','confirmada')", m.getId(), fecha) > 0;
            boolean libre = !reservada && (!esHoy || m.isLibre());
            m.setEstado(libre ? "libre" : "reservada");
            m.setTotal(null); m.setReservaCliente(null); m.setReservaHora(null);   // la página pública no muestra datos internos
        }
        return mesas;
    }

    /**
     * Cambia el estado de una mesa sin pedido abierto (libre o reservada).
     *
     * @param id id del registro
     * @param estado estado
     */
    public void cambiarEstado(int id, String estado) {
        if (!List.of("libre", "ocupada", "reservada").contains(estado)) throw new AppException("Estado no válido.");
        if (!estado.equals("ocupada") && Jdbc.cuenta("SELECT COUNT(*) FROM pedidos WHERE mesa_id=? AND estado='abierto'", id) > 0)
            throw new AppException("La mesa tiene un pedido abierto. Cóbralo o anúlalo antes de cambiar su estado.");
        Jdbc.actualiza("UPDATE mesas SET estado=? WHERE id=?", estado, id);
    }

    /**
     * Elimina una mesa sin pedidos ni reservas.
     *
     * @param id id del registro
     */
    public void eliminar(int id) {
        if (Jdbc.cuenta("SELECT COUNT(*) FROM pedidos WHERE mesa_id=?", id) > 0)
            throw new AppException("La mesa ya tiene pedidos registrados; no se puede eliminar.");
        Jdbc.actualiza("DELETE FROM mesas WHERE id=?", id);
    }

    /**
     * Deja la mesa en 'reservada' si hoy tiene una reserva vigente, o 'libre' si no. Solo si no tiene pedido
     * abierto.
     *
     * @param id id del registro
     */
    public void recalcular(int id) {
        if (Jdbc.cuenta("SELECT COUNT(*) FROM pedidos WHERE mesa_id=? AND estado='abierto'", id) > 0) return;
        long reservas = Jdbc.cuenta("SELECT COUNT(*) FROM reservas WHERE mesa_id=? AND fecha=CURDATE() AND estado IN ('pendiente','confirmada')", id);
        Jdbc.actualiza("UPDATE mesas SET estado=? WHERE id=?", reservas > 0 ? "reservada" : "libre", id);
    }
}
