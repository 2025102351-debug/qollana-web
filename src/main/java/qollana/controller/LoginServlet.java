package qollana.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.UsuarioDAO;
import qollana.model.Usuario;
import qollana.util.AppException;

/** CUS-01 Iniciar sesión (y cerrar sesión). */
@WebServlet({"/login", "/logout"})
public class LoginServlet extends BaseServlet {
    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (req.getServletPath().equals("/logout")) { ir(req, res, "/login"); return; }
        req.setAttribute("errorBD", getServletContext().getAttribute("errorBD"));
        ver(req, res, "login");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (req.getServletPath().equals("/logout")) {
            req.getSession().invalidate();
            req.getSession(true).setAttribute("flash", new java.util.ArrayList<>(java.util.List.<String[]>of(new String[]{"ok", "Cerraste sesión."})));
            ir(req, res, "/login");
            return;
        }
        String usuario = s(req, "usuario");
        try {
            Usuario u = dao.autenticar(usuario, req.getParameter("clave") == null ? "" : req.getParameter("clave"));
            req.changeSessionId();
            req.getSession().setAttribute("uid", u.getId());
            ir(req, res, "/inicio");
        } catch (AppException e) {
            res.setStatus(401);
            avisoAhora(req, "error", e.getMessage());
            req.setAttribute("usuarioEscrito", usuario);
            req.setAttribute("errorBD", getServletContext().getAttribute("errorBD"));
            ver(req, res, "login");
        }
    }
}
