package qollana.dao;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import qollana.model.Cierre;
import qollana.util.AppException;
import qollana.util.Jdbc;

/** CUS-13 Cierre de ventas (cierre de caja). */
public class CierreDAO {
    private static final String BASE =
        "SELECT c.id,c.cajero_id,c.fecha,c.total_sistema,c.total_contado,c.diferencia,c.observacion,c.estado,c.aprobado_por,"
        + "u.nombres AS cajero_nombre,a.nombres AS aprobador_nombre FROM cierres_caja c "
        + "JOIN usuarios u ON u.id=c.cajero_id LEFT JOIN usuarios a ON a.id=c.aprobado_por ";

    /** Lo cobrado hoy por el cajero, por método de pago (solo pagos aprobados). */
    public List<Map<String, Object>> resumenHoy(int cajeroId) {
        return Jdbc.filas("SELECT metodo,COUNT(*) AS pagos,SUM(monto) AS total FROM pagos "
                + "WHERE cajero_id=? AND estado='aprobado' AND DATE(pagado_en)=CURDATE() GROUP BY metodo ORDER BY metodo", cajeroId);
    }

    public BigDecimal totalHoy(int cajeroId) {
        return Jdbc.decimal("SELECT COALESCE(SUM(monto),0) FROM pagos WHERE cajero_id=? AND estado='aprobado' AND DATE(pagado_en)=CURDATE()", cajeroId);
    }

    public long pedidosAbiertos() { return Jdbc.cuenta("SELECT COUNT(*) FROM pedidos WHERE estado='abierto'"); }

    public Cierre hoyDe(int cajeroId) {
        return Jdbc.uno(Cierre.class, BASE + "WHERE c.cajero_id=? AND c.fecha=CURDATE() ORDER BY c.id DESC LIMIT 1", cajeroId);
    }

    public void cerrar(int cajeroId, BigDecimal contado, String observacion) {
        if (contado == null || contado.signum() < 0) throw new AppException("Escribe el monto contado (0 o más).");
        Cierre previo = hoyDe(cajeroId);
        if (previo != null && !previo.getEstado().equals("observado"))
            throw new AppException("Ya cerraste tu caja hoy. Espera la revisión del administrador.");
        BigDecimal sistema = totalHoy(cajeroId);
        BigDecimal dif = contado.subtract(sistema);
        if (dif.signum() != 0 && observacion.length() < 3) throw new AppException("Hay diferencia de S/ " + dif + ". Escribe una observación que la explique.");
        Jdbc.inserta("INSERT INTO cierres_caja (cajero_id,fecha,total_sistema,total_contado,diferencia,observacion) VALUES (?,CURDATE(),?,?,?,?)",
                cajeroId, sistema, contado, dif, observacion.isEmpty() ? null : observacion);
    }

    public List<Cierre> listar(Date desde) {
        return Jdbc.lista(Cierre.class, BASE + "WHERE c.fecha>=? ORDER BY c.fecha DESC,c.id DESC", desde);
    }

    public void revisar(int id, boolean aprobar, int adminId, String observacion) {
        if (!aprobar && observacion.length() < 3) throw new AppException("Para observar un cierre escribe el motivo.");
        int n = Jdbc.actualiza("UPDATE cierres_caja SET estado=?,aprobado_por=?,observacion=CASE WHEN ?<>'' THEN ? ELSE observacion END WHERE id=? AND estado='pendiente'",
                aprobar ? "aprobado" : "observado", adminId, observacion, observacion, id);
        if (n == 0) throw new AppException("Ese cierre ya fue revisado.");
    }
}
