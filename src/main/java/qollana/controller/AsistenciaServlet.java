package qollana.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.AsistenciaDAO;
import qollana.dao.UsuarioDAO;
import qollana.util.AppException;

/** CUS-19 Control de asistencia: cada trabajador marca ingreso y salida; el administrador ve todo. */
@WebServlet("/asistencia")
public class AsistenciaServlet extends BaseServlet {
    private final AsistenciaDAO dao = new AsistenciaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int yo = usuario(req).getId();
        boolean admin = tiene(req, "PERFILES");
        Date hasta = fecha(req, "hasta") == null ? hoy() : fecha(req, "hasta");
        Date desde = fecha(req, "desde") == null ? Date.valueOf(LocalDate.now().minusDays(6)) : fecha(req, "desde");
        int quien = admin ? i(req, "usuarioId") : yo;
        req.setAttribute("hoy", dao.hoyDe(yo));
        req.setAttribute("admin", admin);
        req.setAttribute("registros", dao.listar(desde, hasta, quien));
        req.setAttribute("desde", desde);
        req.setAttribute("hasta", hasta);
        req.setAttribute("quien", quien);
        req.setAttribute("trabajadores", admin ? new UsuarioDAO().listar("") : null);
        req.setAttribute("horaDesde", AsistenciaDAO.HORA_DESDE);
        req.setAttribute("horaHasta", AsistenciaDAO.HORA_HASTA);
        ver(req, res, "asistencia/panel");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if (accion(req).equals("ingreso")) { dao.marcarIngreso(usuario(req).getId()); aviso(req, "ok", "Ingreso registrado. ¡Buen turno!"); }
            else if (accion(req).equals("salida")) { dao.marcarSalida(usuario(req).getId()); aviso(req, "ok", "Salida registrada. ¡Hasta mañana!"); }
            else throw new AppException("Acción no reconocida.");
        } catch (AppException e) {
            aviso(req, "error", e.getMessage());
        }
        ir(req, res, "/asistencia");
    }
}
