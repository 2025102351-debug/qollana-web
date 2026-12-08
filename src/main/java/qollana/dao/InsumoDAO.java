package qollana.dao;

import java.math.BigDecimal;
import java.util.List;
import qollana.model.Insumo;
import qollana.model.Movimiento;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-15 Control de stock.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class InsumoDAO {
    /** Crea el acceso a datos. */
    public InsumoDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE = "SELECT id,nombre,categoria,area,unidad,stock_actual,stock_minimo FROM insumos ";

    /** Áreas que tienen su propio stock. */
    public static final java.util.List<String> AREAS = java.util.List.of("cocina", "bar", "general");

    /**
     * Insumos que coinciden con la búsqueda; opcionalmente solo los que están bajo el mínimo y solo los de un área.
     *
     * @param buscar texto a buscar en el nombre
     * @param soloBajos true para ver solo los insumos bajo el mínimo
     * @param area "cocina", "bar" o "general"; null o vacío = todas las áreas
     * @return la lista de insumos
     */
    public List<Insumo> listar(String buscar, boolean soloBajos, String area) {
        String a = area == null ? "" : area;
        return Jdbc.lista(Insumo.class, BASE + "WHERE nombre LIKE ? AND (?=0 OR stock_actual<stock_minimo) AND (?='' OR area=?) "
                + "ORDER BY (stock_actual<stock_minimo) DESC,nombre,area", "%" + buscar + "%", soloBajos ? 1 : 0, a, a);
    }

    /**
     * Cantidad de insumos con stock por debajo del mínimo.
     *
     * @param area "cocina", "bar" o "general"; null o vacío = todas las áreas
     * @return la cantidad de insumos bajos
     */
    public long cuentaBajos(String area) {
        String a = area == null ? "" : area;
        return Jdbc.cuenta("SELECT COUNT(*) FROM insumos WHERE stock_actual<stock_minimo AND (?='' OR area=?)", a, a);
    }

    /**
     * Busca un insumo por su id.
     *
     * @param id id del registro
     * @return el insumo, o null si no existe
     */
    public Insumo porId(int id) { return Jdbc.uno(Insumo.class, BASE + "WHERE id=?", id); }

    /**
     * Valida y guarda un insumo.
     *
     * @param i insumo a guardar
     */
    public void guardar(Insumo i) {
        if (i.getNombre().length() < 3) throw new AppException("Escribe el nombre del insumo (mínimo 3 letras).");
        if (i.getCategoria().isEmpty()) throw new AppException("Escribe la categoría (Carnes, Verduras, Bebidas...).");
        if (i.getUnidad().isEmpty()) throw new AppException("Escribe la unidad (kg, litros, unidades...).");
        if (i.getStockActual() == null || i.getStockActual().signum() < 0) throw new AppException("El stock actual no puede ser negativo.");
        if (i.getStockMinimo() == null || i.getStockMinimo().signum() < 0) throw new AppException("El stock mínimo no puede ser negativo.");
        if (!AREAS.contains(i.getArea())) throw new AppException("Elige el área del insumo: cocina, bar o general.");
        if (Jdbc.cuenta("SELECT COUNT(*) FROM insumos WHERE nombre=? AND area=? AND id<>?", i.getNombre(), i.getArea(), i.getId()) > 0)
            throw new AppException("Ya existe un insumo con ese nombre en esa área.");
        if (i.getId() == 0) Jdbc.inserta("INSERT INTO insumos (nombre,categoria,area,unidad,stock_actual,stock_minimo) VALUES (?,?,?,?,?,?)",
                i.getNombre(), i.getCategoria(), i.getArea(), i.getUnidad(), i.getStockActual(), i.getStockMinimo());
        else Jdbc.actualiza("UPDATE insumos SET nombre=?,categoria=?,area=?,unidad=?,stock_minimo=? WHERE id=?",
                i.getNombre(), i.getCategoria(), i.getArea(), i.getUnidad(), i.getStockMinimo(), i.getId());
    }

    /**
     * Elimina un insumo sin movimientos ni compras.
     *
     * @param id id del registro
     */
    public void eliminar(int id) {
        if (Jdbc.cuenta("SELECT COUNT(*) FROM movimientos_stock WHERE insumo_id=?", id) > 0
                || Jdbc.cuenta("SELECT COUNT(*) FROM compra_detalle WHERE insumo_id=?", id) > 0)
            throw new AppException("El insumo tiene movimientos o compras. No se puede eliminar.");
        Jdbc.actualiza("DELETE FROM insumos WHERE id=?", id);
    }

    /**
     * Ingreso o salida manual de stock (queda en el historial).
     *
     * @param insumoId id del insumo
     * @param tipo tipo
     * @param cantidad cantidad
     * @param motivo motivo
     * @param usuarioId id del usuario
     */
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

    /**
     * Historial de movimientos de stock, del más reciente al más antiguo.
     *
     * @param insumoId id del insumo (0 = todos)
     * @param area "cocina", "bar" o "general"; null o vacío = todas las áreas
     * @return la lista de movimientos
     */
    public List<Movimiento> movimientos(int insumoId, String area) {
        String a = area == null ? "" : area;
        return Jdbc.lista(Movimiento.class,
            "SELECT m.id,m.insumo_id,m.tipo,m.cantidad,m.motivo,m.usuario_id,m.fecha,i.nombre AS insumo_nombre,i.unidad,i.area,u.nombres AS usuario_nombre "
            + "FROM movimientos_stock m JOIN insumos i ON i.id=m.insumo_id JOIN usuarios u ON u.id=m.usuario_id "
            + "WHERE (?=0 OR m.insumo_id=?) AND (?='' OR i.area=?) ORDER BY m.id DESC LIMIT 100", insumoId, insumoId, a, a);
    }
}
