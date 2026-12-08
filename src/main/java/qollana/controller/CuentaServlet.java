package qollana.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.UsuarioDAO;
import qollana.util.AppException;
import qollana.util.Seguridad;

/**
 * Cada usuario puede cambiar su propia contraseña.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/cuenta")
public class CuentaServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public CuentaServlet() {}

    /** Acceso a datos del módulo. */
    private final UsuarioDAO dao = new UsuarioDAO();

    /**
     * Muestra la pantalla del módulo: la lista, el formulario o el detalle según el parámetro «accion».
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException { ver(req, res, "cuenta"); }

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
