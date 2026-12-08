package qollana.dao;

import java.sql.Date;
import java.util.List;
import qollana.model.Asistencia;
import qollana.util.AppException;
import qollana.util.Jdbc;

/** CUS-19 Control de asistencia. */
public class AsistenciaDAO {
    /** Horario normal para marcar ingreso (fuera de este rango se anota "fuera de horario"). */
    public static final int HORA_DESDE = 8, HORA_HASTA = 20;

    private static final String BASE =
        "SELECT a.id,a.usuario_id,a.fecha,a.hora_ingreso,a.hora_salida,a.fuera_horario,u.nombres,r.nombre AS rol_nombre "
        + "FROM asistencia a JOIN usuarios u ON u.id=a.usuario_id JOIN roles r ON r.id=u.rol_id ";

    public Asistencia hoyDe(int usuarioId) {
        return Jdbc.uno(Asistencia.class, BASE + "WHERE a.usuario_id=? AND a.fecha=CURDATE()", usuarioId);
    }

    public void marcarIngreso(int usuarioId) {
        if (hoyDe(usuarioId) != null) throw new AppException("Ya marcaste tu ingreso hoy.");
        int h = java.time.LocalTime.now().getHour();
        boolean fuera = h < HORA_DESDE || h >= HORA_HASTA;
        Jdbc.inserta("INSERT INTO asistencia (usuario_id,fecha,hora_ingreso,fuera_horario) VALUES (?,CURDATE(),CURTIME(),?)", usuarioId, fuera);
    }

    public void marcarSalida(int usuarioId) {
        Asistencia a = hoyDe(usuarioId);
        if (a == null) throw new AppException("Primero debes marcar tu ingreso.");
        if (a.getHoraSalida() != null) throw new AppException("Ya marcaste tu salida hoy.");
        Jdbc.actualiza("UPDATE asistencia SET hora_salida=CURTIME() WHERE id=?", a.getId());
    }

    public List<Asistencia> listar(Date desde, Date hasta, int usuarioId) {
        return Jdbc.lista(Asistencia.class, BASE + "WHERE a.fecha BETWEEN ? AND ? AND (?=0 OR a.usuario_id=?) ORDER BY a.fecha DESC,u.nombres",
                desde, hasta, usuarioId, usuarioId);
    }
}
