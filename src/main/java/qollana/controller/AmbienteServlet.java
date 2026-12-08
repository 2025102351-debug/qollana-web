package qollana.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.MesaDAO;
import qollana.model.Mesa;
import qollana.util.Config;
import qollana.util.Plano;

/**
 * Página pública (sin iniciar sesión) para clientes: muestra el croquis del local,
 * las mesas disponibles en la fecha elegida y un botón para reservar por WhatsApp.
 * Es el enlace que el personal envía a quien quiere reservar (apoya al CUS-04).
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/ambiente")
public class AmbienteServlet extends HttpServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public AmbienteServlet() {}

    /** Acceso a datos del módulo. */
    private final MesaDAO dao = new MesaDAO();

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
        LocalDate hoy = LocalDate.now();
        LocalDate fecha = hoy;
        try {
            String f = req.getParameter("fecha");
            if (f != null && !f.isBlank()) fecha = LocalDate.parse(f.trim());
        } catch (Exception e) { fecha = hoy; }
        if (fecha.isBefore(hoy)) fecha = hoy;
        if (fecha.isAfter(hoy.plusDays(60))) fecha = hoy.plusDays(60);

        List<Mesa> mesas = dao.disponibilidad(Date.valueOf(fecha), fecha.equals(hoy));
        req.setAttribute("plano", Plano.svg(mesas, true, null));
        req.setAttribute("fecha", fecha.toString());
        req.setAttribute("hoy", hoy.toString());
        req.setAttribute("max", hoy.plusDays(60).toString());
        req.setAttribute("esHoy", fecha.equals(hoy));
        req.setAttribute("disponibles", mesas.stream().filter(Mesa::isLibre).count());
        req.setAttribute("nSalon", mesas.stream().filter(m -> "Salón principal".equals(m.getZona())).count());
        req.setAttribute("nBarra", mesas.stream().filter(m -> "Barra".equals(m.getZona())).count());
        req.setAttribute("nBalcon", mesas.stream().filter(m -> "Balcón".equals(m.getZona())).count());
        req.setAttribute("whatsapp", Config.get("local.whatsapp", "").replaceAll("[^0-9]", ""));
        req.setAttribute("direccion", Config.get("local.direccion", "Tarma, Junín"));
        req.setAttribute("horario", Config.get("local.horario", ""));
        req.setAttribute("ctx", req.getContextPath());
        req.setAttribute("linkReservas", qollana.util.Red.linkReservas(req));
        res.setHeader("Cache-Control", "no-store");
        req.getRequestDispatcher("/WEB-INF/vistas/ambiente.jsp").forward(req, res);
    }
}
