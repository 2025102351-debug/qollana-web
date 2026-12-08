package qollana.dao;

import java.util.List;
import qollana.model.Producto;
import qollana.util.Jdbc;

/** CUS-14 Registro de productos (la carta del restobar). */
public class ProductoDAO {
    private static final String BASE =
        "SELECT p.id,p.categoria_id,p.nombre,p.precio,p.disponible,p.activo,c.nombre AS categoria_nombre,c.destino "
        + "FROM productos p JOIN categorias c ON c.id=p.categoria_id";

    public List<Producto> listar(String buscar, int categoriaId) {
        return Jdbc.lista(Producto.class, BASE + " WHERE p.nombre LIKE ? AND (?=0 OR p.categoria_id=?) ORDER BY c.id,p.nombre",
                "%" + buscar + "%", categoriaId, categoriaId);
    }

    /** Productos que se pueden vender (activos). */
    public List<Producto> carta() {
        return Jdbc.lista(Producto.class, BASE + " WHERE p.activo=1 ORDER BY c.id,p.nombre");
    }

    public Producto porId(int id) { return Jdbc.uno(Producto.class, BASE + " WHERE p.id=?", id); }

    public boolean nombreRepetido(String nombre, int exceptoId) {
        return Jdbc.cuenta("SELECT COUNT(*) FROM productos WHERE nombre=? AND id<>?", nombre, exceptoId) > 0;
    }

    public void guardar(Producto p) {
        if (p.getId() == 0)
            Jdbc.inserta("INSERT INTO productos (categoria_id,nombre,precio,disponible,activo) VALUES (?,?,?,?,?)",
                    p.getCategoriaId(), p.getNombre(), p.getPrecio(), p.isDisponible(), p.isActivo());
        else
            Jdbc.actualiza("UPDATE productos SET categoria_id=?,nombre=?,precio=?,disponible=?,activo=? WHERE id=?",
                    p.getCategoriaId(), p.getNombre(), p.getPrecio(), p.isDisponible(), p.isActivo(), p.getId());
    }

    public void alternarDisponible(int id) { Jdbc.actualiza("UPDATE productos SET disponible=1-disponible WHERE id=?", id); }

    public void eliminar(int id) { Jdbc.actualiza("DELETE FROM productos WHERE id=?", id); }
}
