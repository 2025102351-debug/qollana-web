package qollana.dao;

import java.util.List;
import qollana.model.Detalle;
import qollana.util.AppException;
import qollana.util.Jdbc;

/** Comandas: CUS-07 Entrega, CUS-09 Preparación de alimentos, CUS-10 Preparación de bebidas. */
public class ComandaDAO {
    private static final String BASE =
        "SELECT d.id,d.pedido_id,d.producto_id,d.cantidad,d.precio_unit,d.nota,d.estado,d.enviado_en,d.incidencia,"
        + "pr.nombre AS producto_nombre,pr.disponible AS producto_disponible,c.destino,COALESCE(m.etiqueta,m.numero) AS mesa_numero,u.nombres AS mozo_nombre,"
        + "TIMESTAMPDIFF(MINUTE,d.enviado_en,NOW()) AS minutos "
        + "FROM pedido_detalle d JOIN pedidos p ON p.id=d.pedido_id JOIN mesas m ON m.id=p.mesa_id "
        + "JOIN usuarios u ON u.id=p.mozo_id JOIN productos pr ON pr.id=d.producto_id JOIN categorias c ON c.id=pr.categoria_id "
        + "WHERE d.enviado_en IS NOT NULL AND p.estado IN ('abierto','pagado') "
        + "AND (d.estado<>'entregado' OR d.enviado_en>=NOW()-INTERVAL 3 HOUR) "
        + "AND (?='' OR c.destino=?) ";

    /** destino: "" = todo, "cocina" o "bar". Los más antiguos primero. */
    public List<Detalle> tablero(String destino) {
        return Jdbc.lista(Detalle.class, BASE + "ORDER BY d.enviado_en,d.id", destino, destino);
    }

    public Detalle porId(int id) {
        return Jdbc.uno(Detalle.class,
            "SELECT d.id,d.pedido_id,d.producto_id,d.cantidad,d.precio_unit,d.nota,d.estado,d.enviado_en,d.incidencia,"
            + "pr.nombre AS producto_nombre,c.destino,COALESCE(m.etiqueta,m.numero) AS mesa_numero "
            + "FROM pedido_detalle d JOIN pedidos p ON p.id=d.pedido_id JOIN mesas m ON m.id=p.mesa_id "
            + "JOIN productos pr ON pr.id=d.producto_id JOIN categorias c ON c.id=pr.categoria_id WHERE d.id=?", id);
    }

    private static String siguiente(String actual) {
        switch (actual) {
            case "nuevo": return "en_preparacion";
            case "en_preparacion": return "listo";
            case "listo": return "entregado";
            default: return null;
        }
    }

    /** Avanza un paso: nuevo → en preparación → listo → entregado. */
    public void avanzar(int id) {
        Detalle d = porId(id);
        if (d == null) throw new AppException("Ese producto ya no existe.");
        String sig = siguiente(d.getEstado());
        if (sig == null) throw new AppException("Ese producto ya fue entregado.");
        Jdbc.actualiza("UPDATE pedido_detalle SET estado=?,incidencia=IF(?='en_preparacion',NULL,incidencia) WHERE id=?", sig, sig, id);
    }

    /** CUS-07: el pedido llegó mal a la mesa. Vuelve a la cola con la incidencia anotada. */
    public void devolver(int id, String motivo) {
        if (motivo.length() < 3) throw new AppException("Escribe el motivo de la devolución.");
        int n = Jdbc.actualiza("UPDATE pedido_detalle SET estado='nuevo',enviado_en=NOW(),incidencia=? WHERE id=? AND estado IN ('listo','entregado')",
                "Devuelto: " + motivo, id);
        if (n == 0) throw new AppException("Solo se puede devolver un producto listo o entregado.");
    }

    /** CUS-09/10: falta de insumo u otro problema; opcionalmente marca el producto como agotado. */
    public void incidencia(int id, String texto, boolean agotar) {
        if (texto.length() < 3) throw new AppException("Describe la incidencia (por ejemplo: falta de insumo).");
        Detalle d = porId(id);
        if (d == null) throw new AppException("Ese producto ya no existe.");
        Jdbc.transaccion(() -> {
            Jdbc.actualiza("UPDATE pedido_detalle SET incidencia=? WHERE id=?", texto, id);
            if (agotar) Jdbc.actualiza("UPDATE productos SET disponible=0 WHERE id=?", d.getProductoId());
            return null;
        });
    }
}
