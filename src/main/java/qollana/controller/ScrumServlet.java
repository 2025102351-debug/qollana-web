package qollana.controller;

import java.io.IOException;
import java.sql.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ScrumDAO;

/** CUS-01 Daily Scrum: cada integrante registra ayer, hoy e impedimentos; todos ven el resumen del día. */
@WebServlet("/scrum")
public class ScrumServlet extends BaseServlet {
    private final ScrumDAO dao = new ScrumDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Date dia = fecha(req, "fecha") == null ? hoy() : fecha(req, "fecha");
        req.setAttribute("dia", dia);
        req.setAttribute("esHoy", dia.toString().equals(hoy().toString()));
        req.setAttribute("mio", dao.deUsuario(usuario(req).getId(), hoy()));
        req.setAttribute("registros", dao.delDia(dia));
        ver(req, res, "scrum/panel");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        dao.guardar(usuario(req).getId(), s(req, "ayer"), s(req, "hoy"), s(req, "impedimentos"));
        aviso(req, "ok", "Tu Daily Scrum de hoy quedó guardado.");
        ir(req, res, "/scrum");
    }
}
