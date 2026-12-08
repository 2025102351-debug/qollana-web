package qollana.dao;

import java.math.BigDecimal;
import java.util.List;
import qollana.model.Promocion;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-03 Publicidad y promociones.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class PromocionDAO {
    /** Crea el acceso a datos. */
    public PromocionDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT id,titulo,descripcion,descuento_pct,desde,hasta,activo,(activo=1 AND CURDATE() BETWEEN desde AND hasta) AS vigente FROM promociones ";

    /**
     * Todas las promociones, de la más reciente a la más antigua.
     *
     * @return la lista de promociones
     */
    public List<Promocion> listar() { return Jdbc.lista(Promocion.class, BASE + "ORDER BY hasta DESC,id DESC"); }

    /**
     * Promociones activas y vigentes hoy.
     *
     * @return la lista de promociones vigentes
     */
    public List<Promocion> vigentes() { return Jdbc.lista(Promocion.class, BASE + "WHERE activo=1 AND CURDATE() BETWEEN desde AND hasta ORDER BY titulo"); }

    /**
     * Busca una promoción por su id.
     *
     * @param id id del registro
     * @return la promoción, o null si no existe
     */
    public Promocion porId(int id) { return Jdbc.uno(Promocion.class, BASE + "WHERE id=?", id); }

    /**
     * Valida y guarda una promoción (descuento entre 1 y 100 % y fechas válidas).
     *
     * @param p objeto a guardar
     */
    public void guardar(Promocion p) {
        if (p.getTitulo().length() < 3) throw new AppException("Escribe un título para la promoción.");
        if (p.getDescuentoPct() == null || p.getDescuentoPct().signum() < 0 || p.getDescuentoPct().compareTo(new BigDecimal("100")) > 0)
            throw new AppException("El descuento debe estar entre 0 y 100 %.");
        if (p.getDesde() == null || p.getHasta() == null) throw new AppException("Escribe la fecha de inicio y de fin.");
        if (p.getHasta().before(p.getDesde())) throw new AppException("La fecha de fin no puede ser anterior a la de inicio.");
        if (p.getId() == 0) Jdbc.inserta("INSERT INTO promociones (titulo,descripcion,descuento_pct,desde,hasta,activo) VALUES (?,?,?,?,?,?)",
                p.getTitulo(), UsuarioDAO.vacioNulo(p.getDescripcion()), p.getDescuentoPct(), p.getDesde(), p.getHasta(), p.isActivo());
        else Jdbc.actualiza("UPDATE promociones SET titulo=?,descripcion=?,descuento_pct=?,desde=?,hasta=?,activo=? WHERE id=?",
                p.getTitulo(), UsuarioDAO.vacioNulo(p.getDescripcion()), p.getDescuentoPct(), p.getDesde(), p.getHasta(), p.isActivo(), p.getId());
    }

    /**
     * Elimina una promoción; si ya se usó en pedidos, la base lo impide y se muestra un aviso.
     *
     * @param id id del registro
     */
    public void eliminar(int id) { Jdbc.actualiza("DELETE FROM promociones WHERE id=?", id); }
}
