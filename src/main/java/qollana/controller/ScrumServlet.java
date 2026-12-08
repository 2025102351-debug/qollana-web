package qollana.controller;

import java.io.IOException;
import java.sql.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ScrumDAO;

/**
 * CUS-01 Daily Scrum: cada integrante registra ayer, hoy e impedimentos; todos ven el resumen del día.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/scrum")
public class ScrumServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public ScrumServlet() {}

    /** Acceso a datos del módulo. */
    private final ScrumDAO dao = new ScrumDAO();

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
        Date dia = fecha(req, "fecha") == null ? hoy() : fecha(req, "fecha");
        req.setAttribute("dia", dia);
        req.setAttribute("esHoy", dia.toString().equals(hoy().toString()));
        req.setAttribute("mio", dao.deUsuario(usuario(req).getId(), hoy()));
        req.setAttribute("registros", dao.delDia(dia));
        ver(req, res, "scrum/panel");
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
        dao.guardar(usuario(req).getId(), s(req, "ayer"), s(req, "hoy"), s(req, "impedimentos"));
        aviso(req, "ok", "Tu Daily Scrum de hoy quedó guardado.");
        ir(req, res, "/scrum");
    }
}
