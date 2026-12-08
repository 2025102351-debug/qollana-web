package qollana.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.model.Usuario;
import qollana.util.AppException;

/** Base de todos los controladores: lectura de parámetros, avisos, redirecciones y vistas. */
public abstract class BaseServlet extends HttpServlet {

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            super.service(req, res);
        } catch (AppException e) {          // regla de negocio incumplida: se avisa y se vuelve a la lista
            aviso(req, "error", e.getMessage());
            ir(req, res, req.getServletPath());
        }
    }

    // ------------------------------------------------------------ parámetros
    protected String s(HttpServletRequest r, String n) {
        String v = r.getParameter(n);
        return v == null ? "" : v.trim();
    }

    protected int i(HttpServletRequest r, String n) {
        try { return Integer.parseInt(s(r, n)); } catch (NumberFormatException e) { return 0; }
    }

    protected BigDecimal dec(HttpServletRequest r, String n) {
        try { return new BigDecimal(s(r, n).replace(',', '.')); } catch (NumberFormatException e) { return null; }
    }

    protected Date fecha(HttpServletRequest r, String n) {
        try { return Date.valueOf(s(r, n)); } catch (IllegalArgumentException e) { return null; }
    }

    protected Time hora(HttpServletRequest r, String n) {
        String v = s(r, n);
        try { return Time.valueOf(v.length() == 5 ? v + ":00" : v); } catch (IllegalArgumentException e) { return null; }
    }

    protected boolean marcado(HttpServletRequest r, String n) {
        String v = r.getParameter(n);
        return "1".equals(v) || "on".equals(v) || "true".equals(v);
    }

    protected static Date hoy() { return Date.valueOf(LocalDate.now()); }

    protected String accion(HttpServletRequest r) { return s(r, "accion"); }

    // ------------------------------------------------------------- sesión
    protected Usuario usuario(HttpServletRequest r) { return (Usuario) r.getAttribute("usuario"); }

    @SuppressWarnings("unchecked")
    protected boolean tiene(HttpServletRequest r, String clave) { return ((Set<String>) r.getAttribute("permisos")).contains(clave); }

    // ------------------------------------------------------------- avisos
    /** Aviso que se muestra en la PRÓXIMA página (después de redirigir). */
    @SuppressWarnings("unchecked")
    protected void aviso(HttpServletRequest r, String tipo, String mensaje) {
        List<String[]> l = (List<String[]>) r.getSession().getAttribute("flash");
        if (l == null) l = new ArrayList<>();
        l.add(new String[]{tipo, mensaje});
        r.getSession().setAttribute("flash", l);
    }

    /** Aviso que se muestra en ESTA página (cuando se vuelve a mostrar un formulario con errores). */
    @SuppressWarnings("unchecked")
    protected void avisoAhora(HttpServletRequest r, String tipo, String mensaje) {
        List<String[]> l = (List<String[]>) r.getAttribute("avisos");
        if (l == null) l = new ArrayList<>();
        l.add(new String[]{tipo, mensaje});
        r.setAttribute("avisos", l);
    }

    // ------------------------------------------------------------ navegación
    protected void ver(HttpServletRequest req, HttpServletResponse res, String vista) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/vistas/" + vista + ".jsp").forward(req, res);
    }

    protected void ir(HttpServletRequest req, HttpServletResponse res, String ruta) throws IOException {
        res.sendRedirect(req.getContextPath() + ruta);
    }
}
