package qollana.controller;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.RespaldoDAO;

/**
 * CUS-20 Almacenamiento de información: descarga de un respaldo completo (.sql).
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/respaldo")
public class RespaldoServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public RespaldoServlet() {}

    /** Acceso a datos del módulo. */
    private final RespaldoDAO dao = new RespaldoDAO();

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
        if (accion(req).equals("descargar")) {
            String nombre = "qollana_respaldo_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".sql";
            res.setContentType("application/sql; charset=UTF-8");
            res.setHeader("Content-Disposition", "attachment; filename=\"" + nombre + "\"");
            try (Writer w = new OutputStreamWriter(res.getOutputStream(), StandardCharsets.UTF_8)) {
                dao.volcar(w);
            } catch (SQLException e) {
                throw new ServletException(e);
            }
            return;
        }
        req.setAttribute("tablas", dao.tablas());
        req.setAttribute("registros", dao.totalRegistros());
        ver(req, res, "respaldo/panel");
    }
}
