package qollana.dao;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import qollana.model.Compra;
import qollana.model.CompraDetalle;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-17 Registro de compras: cada compra suma stock a los insumos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class CompraDAO {
    /** Crea el acceso a datos. */
    public CompraDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT c.id,c.proveedor_id,c.usuario_id,c.fecha,c.total,c.estado,c.incidencia,p.razon_social AS proveedor_nombre,"
        + "u.nombres AS usuario_nombre,(SELECT COUNT(*) FROM compra_detalle d WHERE d.compra_id=c.id) AS lineas "
        + "FROM compras c JOIN proveedores p ON p.id=c.proveedor_id JOIN usuarios u ON u.id=c.usuario_id ";

    /**
     * Compras registradas, de la más reciente a la más antigua.
     *
     * @return la lista de compras
     */
    public List<Compra> listar() { return Jdbc.lista(Compra.class, BASE + "ORDER BY c.fecha DESC,c.id DESC LIMIT 100"); }

    /**
     * Busca una compra por su id.
     *
     * @param id id del registro
     * @return la compra, o null si no existe
     */
    public Compra porId(int id) { return Jdbc.uno(Compra.class, BASE + "WHERE c.id=?", id); }

    /**
     * Líneas (insumos) de una compra.
     *
     * @param compraId compra id
     * @return la lista de líneas
     */
    public List<CompraDetalle> detalle(int compraId) {
        return Jdbc.lista(CompraDetalle.class,
            "SELECT d.id,d.compra_id,d.insumo_id,d.cantidad,d.costo_unit,i.nombre AS insumo_nombre,i.unidad,d.cantidad*d.costo_unit AS importe "
            + "FROM compra_detalle d JOIN insumos i ON i.id=d.insumo_id WHERE d.compra_id=? ORDER BY d.id", compraId);
    }

    /**
     * insumos[i], cantidades[i], costos[i] describen la línea i.
     *
     * @param proveedorId proveedor id
     * @param usuarioId id del usuario
     * @param fecha fecha
     * @param insumos insumos
     * @param cantidades cantidades
     * @param costos costos
     * @param incidencia incidencia
     * @return el id de la compra creada
     */
    public int registrar(int proveedorId, int usuarioId, Date fecha, int[] insumos, BigDecimal[] cantidades, BigDecimal[] costos, String incidencia) {
        if (proveedorId == 0) throw new AppException("Elige el proveedor.");
        if (Jdbc.cuenta("SELECT COUNT(*) FROM proveedores WHERE id=? AND activo=1", proveedorId) == 0)
            throw new AppException("El proveedor no existe o está inactivo.");
        if (fecha == null) throw new AppException("Escribe una fecha válida.");
        if (fecha.toLocalDate().isAfter(java.time.LocalDate.now())) throw new AppException("La fecha de la compra no puede ser futura.");
        if (insumos.length == 0) throw new AppException("Agrega al menos un insumo a la compra.");
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < insumos.length; i++) {
            if (cantidades[i] == null || cantidades[i].signum() <= 0) throw new AppException("La cantidad de cada insumo debe ser mayor que cero.");
            if (costos[i] == null || costos[i].signum() < 0) throw new AppException("El costo de cada insumo no puede ser negativo.");
            total = total.add(cantidades[i].multiply(costos[i]));
        }
        final BigDecimal t = total;
        final boolean inc = incidencia != null && !incidencia.isBlank();
        return Jdbc.transaccion(() -> {
            int id = Jdbc.inserta("INSERT INTO compras (proveedor_id,usuario_id,fecha,total,estado,incidencia) VALUES (?,?,?,?,?,?)",
                    proveedorId, usuarioId, fecha, t, inc ? "con_incidencia" : "registrada", inc ? incidencia.trim() : null);
            for (int i = 0; i < insumos.length; i++) {
                Jdbc.inserta("INSERT INTO compra_detalle (compra_id,insumo_id,cantidad,costo_unit) VALUES (?,?,?,?)", id, insumos[i], cantidades[i], costos[i]);
                Jdbc.actualiza("UPDATE insumos SET stock_actual=stock_actual+? WHERE id=?", cantidades[i], insumos[i]);
                Jdbc.inserta("INSERT INTO movimientos_stock (insumo_id,tipo,cantidad,motivo,usuario_id) VALUES (?,'ingreso',?,?,?)",
                        insumos[i], cantidades[i], "Compra #" + id, usuarioId);
            }
            return id;
        });
    }

    /**
     * Anota (o quita) una incidencia: proveedor entregó incompleto, producto en mal estado, etc.
     *
     * @param id id del registro
     * @param texto texto
     */
    public void anotarIncidencia(int id, String texto) {
        boolean inc = texto != null && !texto.isBlank();
        Jdbc.actualiza("UPDATE compras SET estado=?,incidencia=? WHERE id=?", inc ? "con_incidencia" : "registrada", inc ? texto.trim() : null, id);
    }
}
