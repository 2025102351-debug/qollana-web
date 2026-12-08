package qollana.dao;

import java.sql.Date;
import java.sql.Time;
import java.util.List;
import qollana.model.Reserva;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-04 Registro de reservas.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class ReservaDAO {
    /** Crea el acceso a datos. */
    public ReservaDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT r.id,r.cliente_id,r.mesa_id,r.fecha,r.hora,r.personas,r.estado,r.usuario_id,"
        + "c.nombre AS cliente_nombre,c.telefono AS cliente_telefono,COALESCE(m.etiqueta,m.numero) AS mesa_numero,m.zona "
        + "FROM reservas r JOIN clientes c ON c.id=r.cliente_id JOIN mesas m ON m.id=r.mesa_id";

    /**
     * Reservas desde una fecha, opcionalmente de un estado.
     *
     * @param desde fecha inicial
     * @param estado estado
     * @return la lista de reservas
     */
    public List<Reserva> listar(Date desde, String estado) {
        return Jdbc.lista(Reserva.class, BASE + " WHERE r.fecha>=? AND (?='' OR r.estado=?) ORDER BY r.fecha,r.hora", desde, estado, estado);
    }

    /**
     * Busca una reserva por su id.
     *
     * @param id id del registro
     * @return la reserva, o null si no existe
     */
    public Reserva porId(int id) { return Jdbc.uno(Reserva.class, BASE + " WHERE r.id=?", id); }

    /**
     * Valida y guarda una reserva: fecha no pasada, capacidad de la mesa y sin choque de horario (2 horas).
     *
     * @param r solicitud HTTP
     */
    public void guardar(Reserva r) {
        if (r.getClienteId() == 0) throw new AppException("Elige el cliente. Si es nuevo, regístralo primero en Clientes.");
        if (r.getMesaId() == 0) throw new AppException("Elige la mesa.");
        if (r.getFecha() == null) throw new AppException("Escribe una fecha válida.");
        if (r.getHora() == null) throw new AppException("Escribe una hora válida.");
        if (r.getPersonas() <= 0) throw new AppException("Indica cuántas personas vendrán.");
        if (r.getId() == 0 && r.getFecha().toLocalDate().isBefore(java.time.LocalDate.now()))
            throw new AppException("La fecha de la reserva no puede ser anterior a hoy.");
        Integer cap = (Integer) Jdbc.escalar("SELECT capacidad FROM mesas WHERE id=?", r.getMesaId());
        if (cap == null) throw new AppException("La mesa no existe.");
        if (r.getPersonas() > cap) throw new AppException("La mesa elegida es para " + cap + " personas como máximo.");
        long choque = Jdbc.cuenta("SELECT COUNT(*) FROM reservas WHERE mesa_id=? AND fecha=? AND estado IN ('pendiente','confirmada') "
                + "AND id<>? AND ABS(TIME_TO_SEC(TIMEDIFF(hora,?)))<7200", r.getMesaId(), r.getFecha(), r.getId(), r.getHora());
        if (choque > 0) throw new AppException("Esa mesa ya tiene una reserva en ese horario (con menos de 2 horas de diferencia).");
        Jdbc.transaccion(() -> {
            if (r.getId() == 0)
                Jdbc.inserta("INSERT INTO reservas (cliente_id,mesa_id,fecha,hora,personas,estado,usuario_id) VALUES (?,?,?,?,?,'confirmada',?)",
                        r.getClienteId(), r.getMesaId(), r.getFecha(), r.getHora(), r.getPersonas(), r.getUsuarioId());
            else
                Jdbc.actualiza("UPDATE reservas SET cliente_id=?,mesa_id=?,fecha=?,hora=?,personas=? WHERE id=?",
                        r.getClienteId(), r.getMesaId(), r.getFecha(), r.getHora(), r.getPersonas(), r.getId());
            new MesaDAO().recalcular(r.getMesaId());
            return null;
        });
    }

    /**
     * Primera reserva vigente de hoy para una mesa (o null). Sirve para atender al cliente aunque llegue
     * antes o después.
     *
     * @param mesaId id de la mesa
     * @return la reserva, o null si la mesa no tiene reserva hoy
     */
    public Reserva deHoyDeMesa(int mesaId) {
        return Jdbc.uno(Reserva.class, BASE + " WHERE r.mesa_id=? AND r.fecha=CURDATE() AND r.estado IN ('pendiente','confirmada') ORDER BY r.hora LIMIT 1", mesaId);
    }

    /**
     * Mueve la hora de una reserva vigente (el cliente avisó que llega antes o más tarde).
     *
     * @param id id del registro
     * @param hora hora
     */
    public void cambiarHora(int id, java.sql.Time hora) {
        Reserva r = porId(id);
        if (r == null) throw new AppException("La reserva no existe.");
        if (!r.getEstado().equals("confirmada") && !r.getEstado().equals("pendiente")) throw new AppException("Solo se puede mover una reserva vigente.");
        if (hora == null) throw new AppException("Escribe una hora válida.");
        r.setHora(hora);
        guardar(r);
    }

    /**
     * Cambia el estado de una reserva (confirmada, atendida o cancelada) y recalcula el estado de la mesa.
     *
     * @param id id del registro
     * @param estado estado
     */
    public void cambiarEstado(int id, String estado) {
        Reserva r = porId(id);
        if (r == null) throw new AppException("La reserva no existe.");
        Jdbc.transaccion(() -> {
            Jdbc.actualiza("UPDATE reservas SET estado=? WHERE id=?", estado, id);
            new MesaDAO().recalcular(r.getMesaId());
            return null;
        });
    }

    /**
     * Elimina una reserva y recalcula el estado de la mesa.
     *
     * @param id id del registro
     */
    public void eliminar(int id) {
        Reserva r = porId(id);
        if (r == null) return;
        Jdbc.transaccion(() -> {
            Jdbc.actualiza("DELETE FROM reservas WHERE id=?", id);
            new MesaDAO().recalcular(r.getMesaId());
            return null;
        });
    }
}
