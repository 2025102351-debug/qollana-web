package qollana.dao;

import java.sql.Date;
import java.util.List;
import qollana.model.Scrum;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-01 Daily Scrum: cada integrante deja su avance del día.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class ScrumDAO {
    /** Crea el acceso a datos. */
    public ScrumDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT s.id,s.usuario_id,s.fecha,s.ayer,s.hoy,s.impedimentos,u.nombres,r.nombre AS rol_nombre "
        + "FROM daily_scrum s JOIN usuarios u ON u.id=s.usuario_id JOIN roles r ON r.id=u.rol_id ";

    /**
     * Daily Scrum de un usuario en una fecha.
     *
     * @param usuarioId id del usuario
     * @param fecha fecha
     * @return el registro, o null si no existe
     */
    public Scrum deUsuario(int usuarioId, Date fecha) {
        return Jdbc.uno(Scrum.class, BASE + "WHERE s.usuario_id=? AND s.fecha=?", usuarioId, fecha);
    }

    /**
     * Daily Scrum de todo el equipo en una fecha.
     *
     * @param fecha fecha
     * @return la lista de registros
     */
    public List<Scrum> delDia(Date fecha) { return Jdbc.lista(Scrum.class, BASE + "WHERE s.fecha=? ORDER BY u.nombres", fecha); }

    /**
     * Guarda o actualiza el Daily Scrum del usuario para hoy; exige escribir lo de ayer o lo de hoy.
     *
     * @param usuarioId id del usuario
     * @param ayer lo que hizo ayer
     * @param hoy lo que hará hoy
     * @param impedimentos lo que le impide avanzar
     */
    public void guardar(int usuarioId, String ayer, String hoy, String impedimentos) {
        if (ayer.isEmpty() && hoy.isEmpty()) throw new AppException("Cuéntanos qué hiciste ayer o qué harás hoy.");
        Jdbc.actualiza("INSERT INTO daily_scrum (usuario_id,fecha,ayer,hoy,impedimentos) VALUES (?,CURDATE(),?,?,?) "
                + "ON DUPLICATE KEY UPDATE ayer=VALUES(ayer),hoy=VALUES(hoy),impedimentos=VALUES(impedimentos)",
                usuarioId, UsuarioDAO.vacioNulo(ayer), UsuarioDAO.vacioNulo(hoy), UsuarioDAO.vacioNulo(impedimentos));
    }
}
