package qollana.dao;

import java.math.BigDecimal;
import java.util.List;
import qollana.model.Insumo;
import qollana.model.Movimiento;
import qollana.util.AppException;
import qollana.util.Jdbc;

/** CUS-15 Control de stock. */
public class InsumoDAO {
    private static final String BASE = "SELECT id,nombre,categoria,unidad,stock_actual,stock_minimo FROM insumos ";

    public List<Insumo> listar(String buscar, boolean soloBajos) {
        return Jdbc.lista(Insumo.class, BASE + "WHERE nombre LIKE ? AND (?=0 OR stock_actual<stock_minimo) ORDER BY (stock_actual<stock_minimo) DESC,nombre",
                "%" + buscar + "%", soloBajos ? 1 : 0);
    }

    public long cuentaBajos() { return Jdbc.cuenta("SELECT COUNT(*) FROM insumos WHERE stock_actual<stock_minimo"); }

    public Insumo porId(int id) { return Jdbc.uno(Insumo.class, BASE + "WHERE id=?", id); }

    public void guardar(Insumo i) {
        if (i.getNombre().length() < 3) throw new AppException("Escribe el nombre del insumo (mínimo 3 letras).");
        if (i.getCategoria().isEmpty()) throw new AppException("Escribe la categoría (Carnes, Verduras, Bebidas...).");
        if (i.getUnidad().isEmpty()) throw new AppException("Escribe la unidad (kg, litros, unidades...).");
        if (i.getStockActual() == null || i.getStockActual().signum() < 0) throw new AppException("El stock actual no puede ser negativo.");
        if (i.getStockMinimo() == null || i.getStockMinimo().signum() < 0) throw new AppException("El stock mínimo no puede ser negativo.");
        if (Jdbc.cuenta("SELECT COUNT(*) FROM insumos WHERE nombre=? AND id<>?", i.getNombre(), i.getId()) > 0)
            throw new AppException("Ya existe un insumo con ese nombre.");
        if (i.getId() == 0) Jdbc.inserta("INSERT INTO insumos (nombre,categoria,unidad,stock_actual,stock_minimo) VALUES (?,?,?,?,?)",
                i.getNombre(), i.getCategoria(), i.getUnidad(), i.getStockActual(), i.getStockMinimo());
        else Jdbc.actualiza("UPDATE insumos SET nombre=?,categoria=?,unidad=?,stock_minimo=? WHERE id=?",
                i.getNombre(), i.getCategoria(), i.getUnidad(), i.getStockMinimo(), i.getId());
    }

    public void eliminar(int id) {
        if (Jdbc.cuenta("SELECT COUNT(*) FROM movimientos_stock WHERE insumo_id=?", id) > 0
                || Jdbc.cuenta("SELECT COUNT(*) FROM compra_detalle WHERE insumo_id=?", id) > 0)
            throw new AppException("El insumo tiene movimientos o compras. No se puede eliminar.");
        Jdbc.actualiza("DELETE FROM insumos WHERE id=?", id);
    }

    /** Ingreso o salida manual de stock (queda en el historial). */
    public void mover(int insumoId, String tipo, BigDecimal cantidad, String motivo, int usuarioId) {
        if (!tipo.equals("ingreso") && !tipo.equals("salida")) throw new AppException("Elige ingreso o salida.");
        if (cantidad == null || cantidad.signum() <= 0) throw new AppException("La cantidad debe ser mayor que cero.");
        if (motivo.length() < 3) throw new AppException("Escribe el motivo del movimiento.");
        Jdbc.transaccion(() -> {
            Insumo i = porId(insumoId);
            if (i == null) throw new AppException("El insumo no existe.");
            if (tipo.equals("salida") && cantidad.compareTo(i.getStockActual()) > 0)
                throw new AppException("No hay suficiente stock: quedan " + i.getStockActual() + " " + i.getUnidad() + ".");
            Jdbc.actualiza("UPDATE insumos SET stock_actual=stock_actual" + (tipo.equals("ingreso") ? "+" : "-") + "? WHERE id=?", cantidad, insumoId);
            Jdbc.inserta("INSERT INTO movimientos_stock (insumo_id,tipo,cantidad,motivo,usuario_id) VALUES (?,?,?,?,?)",
                    insumoId, tipo, cantidad, motivo, usuarioId);
            return null;
        });
    }

    public List<Movimiento> movimientos(int insumoId) {
        return Jdbc.lista(Movimiento.class,
            "SELECT m.id,m.insumo_id,m.tipo,m.cantidad,m.motivo,m.usuario_id,m.fecha,i.nombre AS insumo_nombre,i.unidad,u.nombres AS usuario_nombre "
            + "FROM movimientos_stock m JOIN insumos i ON i.id=m.insumo_id JOIN usuarios u ON u.id=m.usuario_id "
            + "WHERE (?=0 OR m.insumo_id=?) ORDER BY m.id DESC LIMIT 100", insumoId, insumoId);
    }
}
