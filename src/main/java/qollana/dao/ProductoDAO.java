package qollana.dao;

import java.util.List;
import qollana.model.Producto;
import qollana.util.Jdbc;

/**
 * CUS-14 Registro de productos (la carta del restobar).
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class ProductoDAO {
    /** Crea el acceso a datos. */
    public ProductoDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT p.id,p.categoria_id,p.nombre,p.precio,p.disponible,p.activo,c.nombre AS categoria_nombre,c.destino "
        + "FROM productos p JOIN categorias c ON c.id=p.categoria_id";

    /**
     * Productos que coinciden con la búsqueda y la categoría.
     *
     * @param buscar texto a buscar (nombre, documento o número)
     * @param categoriaId id de la categoría (0 = todas)
     * @return la lista de productos
     */
    public List<Producto> listar(String buscar, int categoriaId) {
        return Jdbc.lista(Producto.class, BASE + " WHERE p.nombre LIKE ? AND (?=0 OR p.categoria_id=?) ORDER BY c.id,p.nombre",
                "%" + buscar + "%", categoriaId, categoriaId);
    }

    /**
     * Productos que se pueden vender (activos).
     *
     * @return la carta
     */
    public List<Producto> carta() {
        return Jdbc.lista(Producto.class, BASE + " WHERE p.activo=1 ORDER BY c.id,p.nombre");
    }

    /**
     * Busca un producto por su id.
     *
     * @param id id del registro
     * @return el producto, o null si no existe
     */
    public Producto porId(int id) { return Jdbc.uno(Producto.class, BASE + " WHERE p.id=?", id); }

    /**
     * Indica si otro producto ya tiene ese nombre.
     *
     * @param nombre nombre
     * @param exceptoId excepto id
     * @return true si el nombre ya existe
     */
    public boolean nombreRepetido(String nombre, int exceptoId) {
        return Jdbc.cuenta("SELECT COUNT(*) FROM productos WHERE nombre=? AND id<>?", nombre, exceptoId) > 0;
    }

    /**
     * Valida y guarda un producto (precio mayor que cero y nombre único).
     *
     * @param p objeto a guardar
     */
    public void guardar(Producto p) {
        if (p.getId() == 0)
            Jdbc.inserta("INSERT INTO productos (categoria_id,nombre,precio,disponible,activo) VALUES (?,?,?,?,?)",
                    p.getCategoriaId(), p.getNombre(), p.getPrecio(), p.isDisponible(), p.isActivo());
        else
            Jdbc.actualiza("UPDATE productos SET categoria_id=?,nombre=?,precio=?,disponible=?,activo=? WHERE id=?",
                    p.getCategoriaId(), p.getNombre(), p.getPrecio(), p.isDisponible(), p.isActivo(), p.getId());
    }

    /**
     * Marca un producto como agotado o disponible.
     *
     * @param id id del registro
     */
    public void alternarDisponible(int id) { Jdbc.actualiza("UPDATE productos SET disponible=1-disponible WHERE id=?", id); }

    /**
     * Elimina un producto; si ya tiene ventas, la base lo impide y se muestra un aviso para dejarlo fuera de
     * carta.
     *
     * @param id id del registro
     */
    public void eliminar(int id) { Jdbc.actualiza("DELETE FROM productos WHERE id=?", id); }
}
