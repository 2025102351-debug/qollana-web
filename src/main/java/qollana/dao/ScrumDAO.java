package qollana.dao;

import java.sql.Date;
import java.util.List;
import qollana.model.Scrum;
import qollana.util.AppException;
import qollana.util.Jdbc;

/** CUS-01 Daily Scrum: cada integrante deja su avance del día. */
public class ScrumDAO {
    private static final String BASE =
        "SELECT s.id,s.usuario_id,s.fecha,s.ayer,s.hoy,s.impedimentos,u.nombres,r.nombre AS rol_nombre "
        + "FROM daily_scrum s JOIN usuarios u ON u.id=s.usuario_id JOIN roles r ON r.id=u.rol_id ";

    public Scrum deUsuario(int usuarioId, Date fecha) {
        return Jdbc.uno(Scrum.class, BASE + "WHERE s.usuario_id=? AND s.fecha=?", usuarioId, fecha);
    }

    public List<Scrum> delDia(Date fecha) { return Jdbc.lista(Scrum.class, BASE + "WHERE s.fecha=? ORDER BY u.nombres", fecha); }

    public void guardar(int usuarioId, String ayer, String hoy, String impedimentos) {
        if (ayer.isEmpty() && hoy.isEmpty()) throw new AppException("Cuéntanos qué hiciste ayer o qué harás hoy.");
        Jdbc.actualiza("INSERT INTO daily_scrum (usuario_id,fecha,ayer,hoy,impedimentos) VALUES (?,CURDATE(),?,?,?) "
                + "ON DUPLICATE KEY UPDATE ayer=VALUES(ayer),hoy=VALUES(hoy),impedimentos=VALUES(impedimentos)",
                usuarioId, UsuarioDAO.vacioNulo(ayer), UsuarioDAO.vacioNulo(hoy), UsuarioDAO.vacioNulo(impedimentos));
    }
}
