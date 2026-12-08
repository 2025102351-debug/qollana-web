package qollana.dao;

import java.util.List;
import qollana.model.Detalle;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * Comandas: CUS-07 Entrega, CUS-09 Preparación de alimentos, CUS-10 Preparación de bebidas.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class ComandaDAO {
    /** Crea el acceso a datos. */
    public ComandaDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT d.id,d.pedido_id,d.producto_id,d.cantidad,d.precio_unit,d.nota,d.estado,d.enviado_en,d.incidencia,"
        + "pr.nombre AS producto_nombre,pr.disponible AS producto_disponible,c.destino,COALESCE(m.etiqueta,m.numero) AS mesa_numero,u.nombres AS mozo_nombre,"
        + "TIMESTAMPDIFF(MINUTE,d.enviado_en,NOW()) AS minutos "
        + "FROM pedido_detalle d JOIN pedidos p ON p.id=d.pedido_id JOIN mesas m ON m.id=p.mesa_id "
        + "JOIN usuarios u ON u.id=p.mozo_id JOIN productos pr ON pr.id=d.producto_id JOIN categorias c ON c.id=pr.categoria_id "
        + "WHERE d.enviado_en IS NOT NULL AND p.estado IN ('abierto','pagado') "
        // lo entregado se ve solo mientras la mesa no paga; al cobrar desaparece (lo que falta servir se queda)
        + "AND (d.estado<>'entregado' OR (p.estado='abierto' AND d.enviado_en>=NOW()-INTERVAL 3 HOUR)) "
        + "AND (?='' OR c.destino=?) ";

    /**
     * destino: "" = todo, "cocina" o "bar". Los más antiguos primero.
     *
     * @param destino área: "cocina" o "bar" (vacío = todas)
     * @return la lista de productos
     */
    public List<Detalle> tablero(String destino) {
        return Jdbc.lista(Detalle.class, BASE + "ORDER BY d.enviado_en,d.id", destino, destino);
    }

    /**
     * Busca un producto de comanda por su id.
     *
     * @param id id del registro
     * @return el producto, o null si no existe
     */
    public Detalle porId(int id) {
        return Jdbc.uno(Detalle.class,
            "SELECT d.id,d.pedido_id,d.producto_id,d.cantidad,d.precio_unit,d.nota,d.estado,d.enviado_en,d.incidencia,"
            + "pr.nombre AS producto_nombre,c.destino,COALESCE(m.etiqueta,m.numero) AS mesa_numero "
            + "FROM pedido_detalle d JOIN pedidos p ON p.id=d.pedido_id JOIN mesas m ON m.id=p.mesa_id "
            + "JOIN productos pr ON pr.id=d.producto_id JOIN categorias c ON c.id=pr.categoria_id WHERE d.id=?", id);
    }

    /**
     * Cambia el estado de un producto solo si está en el estado esperado
     * (evita saltarse pasos o que dos personas lo cambien a la vez).
     *
     * @param id id del producto en el pedido
     * @param desde estado en el que debe estar ahora (nuevo, en_preparacion o listo)
     * @param hacia estado nuevo
     */
    public void cambiar(int id, String desde, String hacia) {
        int n = Jdbc.actualiza("UPDATE pedido_detalle SET estado=?,incidencia=IF(?='en_preparacion',NULL,incidencia) WHERE id=? AND estado=?",
                hacia, hacia, id, desde);
        if (n == 0) throw new AppException("Ese producto ya cambió de estado. Revisa el tablero actualizado.");
    }

    /**
     * Productos listos para servir de los pedidos de un mozo (para avisarle).
     *
     * @param mozoId id del mozo
     * @return la lista de productos listos
     */
    public List<Detalle> listosDeMozo(int mozoId) {
        return Jdbc.lista(Detalle.class, BASE + "AND d.estado='listo' AND p.mozo_id=? ORDER BY d.enviado_en", "", "", mozoId);
    }

    /**
     * Cantidad de productos nuevos (sin empezar) de un área: "cocina" o "bar".
     *
     * @param destino área: "cocina" o "bar" (vacío = todas)
     * @return la cantidad de productos nuevos
     */
    public long nuevos(String destino) {
        return Jdbc.cuenta("SELECT COUNT(*) FROM pedido_detalle d JOIN pedidos p ON p.id=d.pedido_id JOIN productos pr ON pr.id=d.producto_id "
            + "JOIN categorias c ON c.id=pr.categoria_id WHERE d.enviado_en IS NOT NULL AND d.estado='nuevo' AND p.estado='abierto' AND c.destino=?", destino);
    }

    /**
     * CUS-07: el pedido llegó mal a la mesa. Vuelve a la cola con la incidencia anotada.
     *
     * @param id id del registro
     * @param motivo motivo
     */
    public void devolver(int id, String motivo) {
        if (motivo.length() < 3) throw new AppException("Escribe el motivo de la devolución.");
        int n = Jdbc.actualiza("UPDATE pedido_detalle SET estado='nuevo',enviado_en=NOW(),incidencia=? WHERE id=? AND estado IN ('listo','entregado')",
                "Devuelto: " + motivo, id);
        if (n == 0) throw new AppException("Solo se puede devolver un producto listo o entregado.");
    }
}
