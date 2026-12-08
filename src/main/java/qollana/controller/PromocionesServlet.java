package qollana.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.PromocionDAO;
import qollana.model.Promocion;
import qollana.util.AppException;

/**
 * CUS-03 Publicidad y promociones: crear promociones y compartirlas en redes sociales.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/promociones")
public class PromocionesServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public PromocionesServlet() {}

    /** Acceso a datos del módulo. */
    private final PromocionDAO dao = new PromocionDAO();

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
        String a = accion(req);
        if (a.equals("nueva") || a.equals("editar")) {
            Promocion p;
            if (a.equals("nueva")) {
                p = new Promocion();
                p.setTitulo(""); p.setDescripcion(""); p.setDescuentoPct(new BigDecimal("10")); p.setActivo(true);
                p.setDesde(Date.valueOf(LocalDate.now())); p.setHasta(Date.valueOf(LocalDate.now().plusDays(7)));
            } else p = dao.porId(i(req, "id"));
            if (p == null) throw new AppException("Esa promoción no existe.");
            req.setAttribute("p", p);
            ver(req, res, "promociones/form");
        } else {
            req.setAttribute("promos", dao.listar());
            ver(req, res, "promociones/lista");
        }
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
        if (accion(req).equals("eliminar")) {
            try { dao.eliminar(i(req, "id")); aviso(req, "ok", "Promoción eliminada."); }
            catch (AppException e) { aviso(req, "error", "Esa promoción ya se aplicó en pedidos. Desactívala en lugar de eliminarla."); }
            ir(req, res, "/promociones");
            return;
        }
        Promocion p = new Promocion();
        p.setId(i(req, "id"));
        p.setTitulo(s(req, "titulo"));
        p.setDescripcion(s(req, "descripcion"));
        p.setDescuentoPct(dec(req, "descuentoPct"));
        p.setDesde(fecha(req, "desde"));
        p.setHasta(fecha(req, "hasta"));
        p.setActivo(marcado(req, "activo"));
        try {
            dao.guardar(p);
            aviso(req, "ok", "Promoción guardada.");
            ir(req, res, "/promociones");
        } catch (AppException e) {
            avisoAhora(req, "error", e.getMessage());
            req.setAttribute("p", p);
            ver(req, res, "promociones/form");
        }
    }
}
