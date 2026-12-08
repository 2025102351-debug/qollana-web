package qollana.dao;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import qollana.model.Cierre;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-13 Cierre de ventas (cierre de caja).
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class CierreDAO {
    /** Crea el acceso a datos. */
    public CierreDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT c.id,c.cajero_id,c.fecha,c.total_sistema,c.total_contado,c.diferencia,c.observacion,c.estado,c.aprobado_por,"
        + "u.nombres AS cajero_nombre,a.nombres AS aprobador_nombre FROM cierres_caja c "
        + "JOIN usuarios u ON u.id=c.cajero_id LEFT JOIN usuarios a ON a.id=c.aprobado_por ";

    /**
     * Lo cobrado hoy por el cajero, por método de pago (solo pagos aprobados).
     *
     * @param cajeroId id del cajero
     * @return una fila por método con cantidad de pagos y total
     */
    public List<Map<String, Object>> resumenHoy(int cajeroId) {
        return Jdbc.filas("SELECT metodo,COUNT(*) AS pagos,SUM(monto) AS total FROM pagos "
                + "WHERE cajero_id=? AND estado='aprobado' AND DATE(pagado_en)=CURDATE() GROUP BY metodo ORDER BY metodo", cajeroId);
    }

    /**
     * Total cobrado hoy por un cajero (solo pagos aprobados).
     *
     * @param cajeroId id del cajero
     * @return el total en soles
     */
    public BigDecimal totalHoy(int cajeroId) {
        return Jdbc.decimal("SELECT COALESCE(SUM(monto),0) FROM pagos WHERE cajero_id=? AND estado='aprobado' AND DATE(pagado_en)=CURDATE()", cajeroId);
    }

    /**
     * Vista en vivo para el administrador: lo que cobró hoy cada cajero, por método, y el estado de su
     * cierre.
     *
     * @return una fila por cajero
     */
    public List<Map<String, Object>> enVivoHoy() {
        return Jdbc.filas("SELECT u.nombres AS cajero,COUNT(*) AS pagos,"
            + "SUM(CASE WHEN pg.metodo='efectivo' THEN pg.monto ELSE 0 END) AS efectivo,"
            + "SUM(CASE WHEN pg.metodo='tarjeta' THEN pg.monto ELSE 0 END) AS tarjeta,"
            + "SUM(CASE WHEN pg.metodo='yape_plin' THEN pg.monto ELSE 0 END) AS yape,"
            + "SUM(pg.monto) AS total,DATE_FORMAT(MAX(pg.pagado_en),'%H:%i') AS ultimo,"
            + "(SELECT c.estado FROM cierres_caja c WHERE c.cajero_id=u.id AND c.fecha=CURDATE() ORDER BY c.id DESC LIMIT 1) AS cierre "
            + "FROM pagos pg JOIN usuarios u ON u.id=pg.cajero_id WHERE pg.estado='aprobado' AND DATE(pg.pagado_en)=CURDATE() "
            + "GROUP BY u.id,u.nombres ORDER BY u.nombres");
    }

    /**
     * Últimos cobros de hoy (aprobados y rechazados), del más reciente al más antiguo.
     *
     * @return la lista de cobros
     */
    public List<Map<String, Object>> ultimosCobrosHoy() {
        return Jdbc.filas("SELECT DATE_FORMAT(pg.pagado_en,'%H:%i') AS hora,u.nombres AS cajero,COALESCE(m.etiqueta,m.numero) AS mesa,"
            + "pg.metodo,pg.monto,pg.estado FROM pagos pg JOIN usuarios u ON u.id=pg.cajero_id JOIN pedidos p ON p.id=pg.pedido_id "
            + "JOIN mesas m ON m.id=p.mesa_id WHERE DATE(pg.pagado_en)=CURDATE() ORDER BY pg.id DESC LIMIT 15");
    }

    /**
     * Cantidad de cuentas abiertas sin cobrar en el restobar.
     *
     * @return la cantidad de pedidos abiertos
     */
    public long pedidosAbiertos() { return Jdbc.cuenta("SELECT COUNT(*) FROM pedidos WHERE estado='abierto'"); }

    /**
     * Último cierre de hoy de un cajero.
     *
     * @param cajeroId id del cajero
     * @return el cierre, o null si aún no cerró
     */
    public Cierre hoyDe(int cajeroId) {
        return Jdbc.uno(Cierre.class, BASE + "WHERE c.cajero_id=? AND c.fecha=CURDATE() ORDER BY c.id DESC LIMIT 1", cajeroId);
    }

    /**
     * Registra el cierre de caja del cajero: compara lo contado con lo cobrado y exige observación si hay
     * diferencia.
     *
     * @param cajeroId id del cajero
     * @param contado dinero contado en caja
     * @param observacion observación
     */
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

    /**
     * Cierres desde una fecha, del más reciente al más antiguo.
     *
     * @param desde fecha inicial
     * @return la lista de cierres
     */
    public List<Cierre> listar(Date desde) {
        return Jdbc.lista(Cierre.class, BASE + "WHERE c.fecha>=? ORDER BY c.fecha DESC,c.id DESC", desde);
    }

    /**
     * El administrador aprueba u observa un cierre pendiente; para observar exige el motivo.
     *
     * @param id id del registro
     * @param aprobar true para aprobar, false para observar
     * @param adminId id del administrador que revisa
     * @param observacion observación
     */
    public void revisar(int id, boolean aprobar, int adminId, String observacion) {
        if (!aprobar && observacion.length() < 3) throw new AppException("Para observar un cierre escribe el motivo.");
        int n = Jdbc.actualiza("UPDATE cierres_caja SET estado=?,aprobado_por=?,observacion=CASE WHEN ?<>'' THEN ? ELSE observacion END WHERE id=? AND estado='pendiente'",
                aprobar ? "aprobado" : "observado", adminId, observacion, observacion, id);
        if (n == 0) throw new AppException("Ese cierre ya fue revisado.");
    }
}
