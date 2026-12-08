package qollana.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.InsumoDAO;
import qollana.dao.ReporteDAO;
import qollana.util.Jdbc;

/**
 * Pantalla de inicio: accesos a los módulos habilitados y datos del día.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/inicio")
public class InicioServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public InicioServlet() {}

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
        List<String[]> datos = new ArrayList<>();
        if (tiene(req, "REPORTES")) datos.add(new String[]{"Ventas de hoy", "S/ " + new ReporteDAO().ventasHoy().setScale(2), "/reportes"});
        if (tiene(req, "MAPA") || tiene(req, "VENTA"))
            datos.add(new String[]{"Mesas ocupadas", Jdbc.cuenta("SELECT COUNT(*) FROM mesas WHERE estado='ocupada'") + " de " + Jdbc.cuenta("SELECT COUNT(*) FROM mesas"), "/mesas"});
        if (tiene(req, "COMANDAS"))
            datos.add(new String[]{"Productos por preparar", String.valueOf(Jdbc.cuenta("SELECT COUNT(*) FROM pedido_detalle WHERE enviado_en IS NOT NULL AND estado IN ('nuevo','en_preparacion')")), "/comandas"});
        if (tiene(req, "STOCK")) {
            long bajos = new InsumoDAO().cuentaBajos("Cocina".equals(usuario(req).getRolNombre()) ? "cocina" : "Bar".equals(usuario(req).getRolNombre()) ? "bar" : "");
            datos.add(new String[]{"Insumos bajo el mínimo", String.valueOf(bajos), "/stock?bajos=1"});
        }
        req.setAttribute("datos", datos);
        ver(req, res, "inicio");
    }
}
