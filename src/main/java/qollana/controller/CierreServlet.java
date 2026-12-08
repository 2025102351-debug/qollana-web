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

/**
 * CUS-13 Cierre de ventas: solo el cajero cierra su caja; el administrador la ve en vivo y la aprueba u
 * observa.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/cierre")
public class CierreServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public CierreServlet() {}

    /** Acceso a datos del módulo. */
    private final CierreDAO dao = new CierreDAO();

    /**
     * Muestra la pantalla del módulo: la lista, el formulario o el detalle según el parámetro «accion».
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int yo = usuario(req).getId();
        req.setAttribute("resumen", dao.resumenHoy(yo));
        req.setAttribute("totalHoy", dao.totalHoy(yo));
        req.setAttribute("cierreHoy", dao.hoyDe(yo));
        req.setAttribute("abiertos", dao.pedidosAbiertos());
        boolean revisor = tiene(req, "REPORTES");
        req.setAttribute("revisor", revisor);
        req.setAttribute("esCajero", esCajero(req));
        if (revisor) {
            req.setAttribute("enVivo", dao.enVivoHoy());
            req.setAttribute("ultimos", dao.ultimosCobrosHoy());
        }
        req.setAttribute("cierres", dao.listar(Date.valueOf(LocalDate.now().minusDays(revisor ? 30 : 7))));
        ver(req, res, "cierre/caja");
    }

    /**
     * Procesa los formularios del módulo (guardar, cambiar o eliminar según «accion») y redirige con un
     * aviso.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            if (accion(req).equals("revisar")) {
                if (!tiene(req, "REPORTES")) throw new AppException("Solo el administrador revisa los cierres.");
                boolean aprobar = s(req, "decision").equals("aprobar");
                dao.revisar(i(req, "id"), aprobar, usuario(req).getId(), s(req, "observacion"));
                aviso(req, "ok", aprobar ? "Cierre aprobado." : "Cierre observado: el cajero debe volver a cerrar.");
            } else {
                if (!esCajero(req)) throw new AppException("Solo el cajero cierra la caja. El administrador revisa y aprueba los cierres.");
                dao.cerrar(usuario(req).getId(), dec(req, "contado"), s(req, "observacion"));
                aviso(req, "ok", "Caja cerrada. Quedó pendiente de revisión.");
            }
        } catch (AppException e) {
            aviso(req, "error", e.getMessage());
        }
        ir(req, res, "/cierre");
    }

    /**
     * true si el usuario es cajero: es el único que cierra caja.
     *
     * @param req solicitud HTTP
     * @return true si el rol es Cajero
     */
    private boolean esCajero(HttpServletRequest req) { return "Cajero".equals(usuario(req).getRolNombre()); }
}
