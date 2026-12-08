package qollana.dao;

import java.math.BigDecimal;
import java.util.List;
import qollana.model.Promocion;
import qollana.util.AppException;
import qollana.util.Jdbc;

/** CUS-03 Publicidad y promociones. */
public class PromocionDAO {
    private static final String BASE =
        "SELECT id,titulo,descripcion,descuento_pct,desde,hasta,activo,(activo=1 AND CURDATE() BETWEEN desde AND hasta) AS vigente FROM promociones ";

    public List<Promocion> listar() { return Jdbc.lista(Promocion.class, BASE + "ORDER BY hasta DESC,id DESC"); }

    public List<Promocion> vigentes() { return Jdbc.lista(Promocion.class, BASE + "WHERE activo=1 AND CURDATE() BETWEEN desde AND hasta ORDER BY titulo"); }

    public Promocion porId(int id) { return Jdbc.uno(Promocion.class, BASE + "WHERE id=?", id); }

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

    public void eliminar(int id) { Jdbc.actualiza("DELETE FROM promociones WHERE id=?", id); }
}
