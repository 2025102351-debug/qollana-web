package qollana.dao;

import java.math.BigDecimal;
import java.util.List;
import qollana.model.Detalle;
import qollana.model.Pedido;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-06 Registro de pedidos y CUS-08 Envío de pedidos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class PedidoDAO {
    /** Crea el acceso a datos. */
    public PedidoDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT p.id,p.mesa_id,p.mozo_id,p.cliente_id,p.estado,p.creado_en,p.descuento_pct,p.promocion_id,"
        + "COALESCE(m.etiqueta,m.numero) AS mesa_numero,m.zona,u.nombres AS mozo_nombre,c.nombre AS cliente_nombre,"
        + "COALESCE(SUM(d.cantidad*d.precio_unit),0) AS subtotal,"
        + "ROUND(COALESCE(SUM(d.cantidad*d.precio_unit),0)*p.descuento_pct/100,2) AS descuento,"
        + "ROUND(COALESCE(SUM(d.cantidad*d.precio_unit),0)*(1-p.descuento_pct/100),2) AS total,"
        + "COUNT(d.id) AS items,COALESCE(SUM(d.enviado_en IS NULL),0) AS pendientes "
        + "FROM pedidos p JOIN mesas m ON m.id=p.mesa_id JOIN usuarios u ON u.id=p.mozo_id "
        + "LEFT JOIN clientes c ON c.id=p.cliente_id LEFT JOIN pedido_detalle d ON d.pedido_id=p.id ";
    /** Agrupación común de las consultas de pedidos con total. */
    private static final String GRUPO = " GROUP BY p.id,m.numero,m.etiqueta,m.zona,u.nombres,c.nombre ";

    /**
     * Busca un pedido por su id.
     *
     * @param id id del registro
     * @return el pedido, o null si no existe
     */
    public Pedido porId(int id) { return Jdbc.uno(Pedido.class, BASE + "WHERE p.id=?" + GRUPO, id); }

    /**
     * Pedido abierto de una mesa.
     *
     * @param mesaId id de la mesa
     * @return el pedido, o null si la mesa no tiene pedido abierto
     */
    public Pedido abiertoDeMesa(int mesaId) {
        return Jdbc.uno(Pedido.class, BASE + "WHERE p.estado='abierto' AND p.mesa_id=?" + GRUPO, mesaId);
    }

    /**
     * Pedidos abiertos con productos, para cobrar en Pagos.
     *
     * @return la lista de pedidos abiertos
     */
    public List<Pedido> abiertos() {
        return Jdbc.lista(Pedido.class, BASE + "WHERE p.estado='abierto'" + GRUPO + "HAVING COUNT(d.id)>0 ORDER BY m.numero");
    }

    /**
     * Productos de un pedido.
     *
     * @param pedidoId id del pedido
     * @return la lista de productos del pedido
     */
    public List<Detalle> detalles(int pedidoId) {
        return Jdbc.lista(Detalle.class,
            "SELECT d.id,d.pedido_id,d.producto_id,d.cantidad,d.precio_unit,d.nota,d.estado,d.enviado_en,d.incidencia,"
            + "pr.nombre AS producto_nombre,c.destino,d.cantidad*d.precio_unit AS importe "
            + "FROM pedido_detalle d JOIN productos pr ON pr.id=d.producto_id JOIN categorias c ON c.id=pr.categoria_id "
            + "WHERE d.pedido_id=? ORDER BY d.id", pedidoId);
    }

    /**
     * Abre el pedido de una mesa (si ya hay uno abierto, lo devuelve). La mesa queda ocupada.
     *
     * @param mesaId id de la mesa
     * @param mozoId id del mozo
     * @param clienteId id del cliente (o null)
     * @return el id del pedido creado
     */
    public int abrir(int mesaId, int mozoId, Integer clienteId) {
        return Jdbc.transaccion(() -> {
            Pedido ya = abiertoDeMesa(mesaId);
            if (ya != null) return ya.getId();
            int id = Jdbc.inserta("INSERT INTO pedidos (mesa_id,mozo_id,cliente_id) VALUES (?,?,?)", mesaId, mozoId, clienteId);
            Jdbc.actualiza("UPDATE mesas SET estado='ocupada' WHERE id=?", mesaId);
            return id;
        });
    }

    /**
     * Verifica que el pedido exista y siga abierto; si no, lanza un aviso.
     *
     * @param pedidoId id del pedido
     */
    private void exigirAbierto(int pedidoId) {
        Object e = Jdbc.escalar("SELECT estado FROM pedidos WHERE id=?", pedidoId);
        if (!"abierto".equals(e)) throw new AppException("Ese pedido ya no está abierto.");
    }

    /**
     * Agrega un producto al pedido (o suma la cantidad si ya estaba sin enviar).
     *
     * @param pedidoId id del pedido
     * @param productoId id del producto
     * @param cantidad cantidad
     * @param nota nota para cocina o bar
     */
    public void agregar(int pedidoId, int productoId, int cantidad, String nota) {
        if (cantidad <= 0 || cantidad > 50) throw new AppException("La cantidad debe estar entre 1 y 50.");
        exigirAbierto(pedidoId);
        ProductoDAO pd = new ProductoDAO();
        var p = pd.porId(productoId);
        if (p == null || !p.isActivo()) throw new AppException("Ese producto no está en la carta.");
        if (!p.isDisponible()) throw new AppException(p.getNombre() + " está agotado.");
        String n = nota == null || nota.isBlank() ? null : nota.trim();
        Jdbc.transaccion(() -> {
            Integer existente = (Integer) Jdbc.escalar(
                "SELECT id FROM pedido_detalle WHERE pedido_id=? AND producto_id=? AND enviado_en IS NULL AND COALESCE(nota,'')=COALESCE(?,'') LIMIT 1",
                pedidoId, productoId, n);
            if (existente != null) Jdbc.actualiza("UPDATE pedido_detalle SET cantidad=cantidad+? WHERE id=?", cantidad, existente);
            else Jdbc.inserta("INSERT INTO pedido_detalle (pedido_id,producto_id,cantidad,precio_unit,nota) VALUES (?,?,?,?,?)",
                    pedidoId, productoId, cantidad, p.getPrecio(), n);
            return null;
        });
    }

    /**
     * Suma o resta cantidad a un producto aún no enviado.
     *
     * @param detalleId id del producto en el pedido
     * @param delta unidades a sumar (o restar si es negativo)
     */
    public void cambiarCantidad(int detalleId, int delta) {
        int filas = Jdbc.actualiza("UPDATE pedido_detalle SET cantidad=cantidad+? WHERE id=? AND enviado_en IS NULL AND cantidad+?>0",
                delta, detalleId, delta);
        if (filas == 0) quitar(detalleId);
    }

    /**
     * Quita un producto que aún no se envió a cocina o bar.
     *
     * @param detalleId id del producto en el pedido
     */
    public void quitar(int detalleId) {
        int filas = Jdbc.actualiza("DELETE FROM pedido_detalle WHERE id=? AND enviado_en IS NULL", detalleId);
        if (filas == 0) throw new AppException("Ese producto ya fue enviado a cocina/bar; no se puede quitar desde aquí.");
    }

    /**
     * CUS-08: envía a cocina/bar todo lo que aún no se envió.
     *
     * @param pedidoId id del pedido
     * @return la cantidad de productos enviados
     */
    public int enviar(int pedidoId) {
        exigirAbierto(pedidoId);
        int n = Jdbc.actualiza("UPDATE pedido_detalle SET enviado_en=NOW() WHERE pedido_id=? AND enviado_en IS NULL", pedidoId);
        if (n == 0) throw new AppException("No hay productos nuevos para enviar.");
        return n;
    }

    /**
     * Asocia un cliente al pedido (o lo quita).
     *
     * @param pedidoId id del pedido
     * @param clienteId id del cliente (o null)
     */
    public void asignarCliente(int pedidoId, Integer clienteId) {
        exigirAbierto(pedidoId);
        Jdbc.actualiza("UPDATE pedidos SET cliente_id=? WHERE id=?", clienteId, pedidoId);
    }

    /**
     * Aplica una promoción vigente al pedido (o la quita).
     *
     * @param pedidoId id del pedido
     * @param promocionId id de la promoción (o null)
     */
    public void aplicarPromocion(int pedidoId, int promocionId) {
        exigirAbierto(pedidoId);
        if (promocionId == 0) {
            Jdbc.actualiza("UPDATE pedidos SET promocion_id=NULL,descuento_pct=0 WHERE id=?", pedidoId);
            return;
        }
        BigDecimal pct = (BigDecimal) Jdbc.escalar(
            "SELECT descuento_pct FROM promociones WHERE id=? AND activo=1 AND CURDATE() BETWEEN desde AND hasta", promocionId);
        if (pct == null) throw new AppException("Esa promoción no está vigente.");
        Jdbc.actualiza("UPDATE pedidos SET promocion_id=?,descuento_pct=? WHERE id=?", promocionId, pct, pedidoId);
    }

    /**
     * Anula un pedido abierto y libera la mesa.
     *
     * @param pedidoId id del pedido
     */
    public void anular(int pedidoId) {
        Jdbc.transaccion(() -> {
            exigirAbierto(pedidoId);
            Pedido p = porId(pedidoId);
            Jdbc.actualiza("UPDATE pedidos SET estado='anulado' WHERE id=?", pedidoId);
            new MesaDAO().recalcular(p.getMesaId());
            return null;
        });
    }
}
