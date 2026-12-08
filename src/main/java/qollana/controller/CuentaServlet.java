package qollana.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.UsuarioDAO;
import qollana.util.AppException;
import qollana.util.Seguridad;

/** Cada usuario puede cambiar su propia contraseña. */
@WebServlet("/cuenta")
public class CuentaServlet extends BaseServlet {
    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { ver(req, res, "cuenta"); }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String actual = req.getParameter("actual") == null ? "" : req.getParameter("actual");
        String nueva = req.getParameter("nueva") == null ? "" : req.getParameter("nueva");
        String repite = req.getParameter("repite") == null ? "" : req.getParameter("repite");
        try {
            if (!Seguridad.verificar(actual, usuario(req).getClave())) throw new AppException("La contraseña actual no es correcta.");
            if (nueva.length() < 6) throw new AppException("La nueva contraseña debe tener al menos 6 caracteres.");
            if (!nueva.equals(repite)) throw new AppException("Las contraseñas nuevas no coinciden.");
            dao.cambiarClave(usuario(req).getId(), nueva);
            aviso(req, "ok", "Contraseña actualizada.");
            ir(req, res, "/inicio");
        } catch (AppException e) {
            avisoAhora(req, "error", e.getMessage());
            ver(req, res, "cuenta");
        }
    }
}
