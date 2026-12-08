package qollana.dao;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import qollana.util.Jdbc;

/** CUS-02 Análisis de ventas: consultas para la Reportería. */
public class ReporteDAO {
    private static final String PAGADO = "p.estado='pagado' AND DATE(pg.pagado_en) BETWEEN ? AND ? ";

    public Map<String, Object> resumen(Date desde, Date hasta) {
        List<Map<String, Object>> f = Jdbc.filas(
            "SELECT COALESCE(SUM(pg.monto),0) AS ventas,COUNT(DISTINCT pg.pedido_id) AS pedidos,"
            + "COALESCE(ROUND(AVG(pg.monto),2),0) AS ticket FROM pagos pg JOIN pedidos p ON p.id=pg.pedido_id "
            + "WHERE pg.estado='aprobado' AND " + PAGADO, desde, hasta);
        return f.get(0);
    }

    public List<Map<String, Object>> porDia(Date desde, Date hasta) {
        return Jdbc.filas("SELECT DATE(pg.pagado_en) AS dia,SUM(pg.monto) AS total,COUNT(*) AS pedidos FROM pagos pg JOIN pedidos p ON p.id=pg.pedido_id "
                + "WHERE pg.estado='aprobado' AND " + PAGADO + "GROUP BY DATE(pg.pagado_en) ORDER BY dia", desde, hasta);
    }

    public List<Map<String, Object>> porMetodo(Date desde, Date hasta) {
        return Jdbc.filas("SELECT pg.metodo,SUM(pg.monto) AS total,COUNT(*) AS pagos FROM pagos pg JOIN pedidos p ON p.id=pg.pedido_id "
                + "WHERE pg.estado='aprobado' AND " + PAGADO + "GROUP BY pg.metodo ORDER BY total DESC", desde, hasta);
    }

    public List<Map<String, Object>> topProductos(Date desde, Date hasta) {
        return Jdbc.filas("SELECT pr.nombre AS producto,c.nombre AS categoria,SUM(d.cantidad) AS cantidad,SUM(d.cantidad*d.precio_unit) AS importe "
                + "FROM pedido_detalle d JOIN pedidos p ON p.id=d.pedido_id JOIN pagos pg ON pg.pedido_id=p.id AND pg.estado='aprobado' "
                + "JOIN productos pr ON pr.id=d.producto_id JOIN categorias c ON c.id=pr.categoria_id WHERE " + PAGADO
                + "GROUP BY pr.id,pr.nombre,c.nombre ORDER BY cantidad DESC,importe DESC LIMIT 10", desde, hasta);
    }

    public List<Map<String, Object>> porMozo(Date desde, Date hasta) {
        return Jdbc.filas("SELECT u.nombres AS mozo,COUNT(*) AS pedidos,SUM(pg.monto) AS total FROM pagos pg JOIN pedidos p ON p.id=pg.pedido_id "
                + "JOIN usuarios u ON u.id=p.mozo_id WHERE pg.estado='aprobado' AND " + PAGADO + "GROUP BY u.id,u.nombres ORDER BY total DESC", desde, hasta);
    }

    public BigDecimal ventasHoy() {
        return Jdbc.decimal("SELECT COALESCE(SUM(monto),0) FROM pagos WHERE estado='aprobado' AND DATE(pagado_en)=CURDATE()");
    }
}
