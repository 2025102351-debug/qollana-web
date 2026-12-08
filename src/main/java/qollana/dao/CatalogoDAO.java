package qollana.dao;

import java.util.List;
import qollana.model.Categoria;
import qollana.model.Modulo;
import qollana.model.Rol;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * Listas de apoyo: roles, módulos y categorías de la carta.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class CatalogoDAO {
    /** Crea el acceso a datos. */
    public CatalogoDAO() {}

    /**
     * Roles del sistema.
     *
     * @return la lista de roles
     */
    public List<Rol> roles() { return Jdbc.lista(Rol.class, "SELECT id,nombre FROM roles ORDER BY id"); }

    /**
     * Módulos del sistema.
     *
     * @return la lista de módulos
     */
    public List<Modulo> modulos() { return Jdbc.lista(Modulo.class, "SELECT id,clave,nombre FROM modulos ORDER BY id"); }

    /**
     * Categorías de la carta con la cantidad de productos de cada una.
     *
     * @return la lista de categorías
     */
    public List<Categoria> categorias() {
        return Jdbc.lista(Categoria.class,
                "SELECT c.id,c.nombre,c.destino,(SELECT COUNT(*) FROM productos p WHERE p.categoria_id=c.id) AS productos "
                + "FROM categorias c ORDER BY c.id");
    }

    /**
     * Busca una categoría por su id.
     *
     * @param id id del registro
     * @return la categoría, o null si no existe
     */
    public Categoria categoria(int id) {
        return Jdbc.uno(Categoria.class, "SELECT id,nombre,destino FROM categorias WHERE id=?", id);
    }

    /**
     * Crea o actualiza una categoría y su destino (cocina o bar).
     *
     * @param id id del registro
     * @param nombre nombre
     * @param destino área: "cocina" o "bar" (vacío = todas)
     */
    public void guardarCategoria(int id, String nombre, String destino) {
        if (nombre.length() < 3) throw new AppException("El nombre de la categoría debe tener al menos 3 letras.");
        if (!destino.equals("cocina") && !destino.equals("bar")) throw new AppException("Elige el destino: cocina o bar.");
        if (id == 0) Jdbc.inserta("INSERT INTO categorias (nombre,destino) VALUES (?,?)", nombre, destino);
        else Jdbc.actualiza("UPDATE categorias SET nombre=?,destino=? WHERE id=?", nombre, destino, id);
    }

    /**
     * Elimina una categoría que no tenga productos.
     *
     * @param id id del registro
     */
    public void eliminarCategoria(int id) {
        if (Jdbc.cuenta("SELECT COUNT(*) FROM productos WHERE categoria_id=?", id) > 0)
            throw new AppException("La categoría tiene productos. Mueve o elimina esos productos primero.");
        Jdbc.actualiza("DELETE FROM categorias WHERE id=?", id);
    }
}
