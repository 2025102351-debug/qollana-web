package qollana.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.CierreDAO;
import qollana.util.AppException;

/** CUS-13 Cierre de ventas: el cajero cierra su caja y el administrador la revisa. */
@WebServlet("/cierre")
public class CierreServlet extends BaseServlet {
    private final CierreDAO dao = new CierreDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int yo = usuario(req).getId();
        req.setAttribute("resumen", dao.resumenHoy(yo));
        req.setAttribute("totalHoy", dao.totalHoy(yo));
        req.setAttribute("cierreHoy", dao.hoyDe(yo));
        req.setAttribute("abiertos", dao.pedidosAbiertos());
        boolean revisor = tiene(req, "REPORTES");
        req.setAttribute("revisor", revisor);
        req.setAttribute("cierres", dao.listar(Date.valueOf(LocalDate.now().minusDays(revisor ? 30 : 7))));
        ver(req, res, "cierre/caja");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if (accion(req).equals("revisar")) {
                if (!tiene(req, "REPORTES")) throw new AppException("Solo el administrador revisa los cierres.");
                boolean aprobar = s(req, "decision").equals("aprobar");
                dao.revisar(i(req, "id"), aprobar, usuario(req).getId(), s(req, "observacion"));
                aviso(req, "ok", aprobar ? "Cierre aprobado." : "Cierre observado: el cajero debe volver a cerrar.");
            } else {
                dao.cerrar(usuario(req).getId(), dec(req, "contado"), s(req, "observacion"));
                aviso(req, "ok", "Caja cerrada. Quedó pendiente de revisión.");
            }
        } catch (AppException e) {
            aviso(req, "error", e.getMessage());
        }
        ir(req, res, "/cierre");
    }
}
