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

/**
 * Base de todos los controladores: lectura de parámetros, avisos, redirecciones y vistas.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public abstract class BaseServlet extends HttpServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    protected BaseServlet() {}


    /**
     * Atiende cualquier solicitud; si una regla del negocio falla (AppException), muestra el aviso y vuelve a
     * la pantalla.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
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
    /**
     * Lee un parámetro de texto del formulario, sin espacios al inicio ni al final.
     *
     * @param r solicitud HTTP
     * @param n nombre del parámetro
     * @return el texto, o cadena vacía si no llegó
     */
    protected String s(HttpServletRequest r, String n) {
        String v = r.getParameter(n);
        return v == null ? "" : v.trim();
    }

    /**
     * Lee un parámetro entero del formulario.
     *
     * @param r solicitud HTTP
     * @param n nombre del parámetro
     * @return el número, o 0 si no llegó o no es válido
     */
    protected int i(HttpServletRequest r, String n) {
        try { return Integer.parseInt(s(r, n)); } catch (NumberFormatException e) { return 0; }
    }

    /**
     * Lee un monto decimal del formulario; acepta coma o punto.
     *
     * @param r solicitud HTTP
     * @param n nombre del parámetro
     * @return el monto, o null si no es válido
     */
    protected BigDecimal dec(HttpServletRequest r, String n) {
        try { return new BigDecimal(s(r, n).replace(',', '.')); } catch (NumberFormatException e) { return null; }
    }

    /**
     * Lee una fecha del formulario (formato AAAA-MM-DD).
     *
     * @param r solicitud HTTP
     * @param n nombre del parámetro
     * @return la fecha, o null si no es válida
     */
    protected Date fecha(HttpServletRequest r, String n) {
        try { return Date.valueOf(s(r, n)); } catch (IllegalArgumentException e) { return null; }
    }

    /**
     * Lee una hora del formulario (HH:mm o HH:mm:ss).
     *
     * @param r solicitud HTTP
     * @param n nombre del parámetro
     * @return la hora, o null si no es válida
     */
    protected Time hora(HttpServletRequest r, String n) {
        String v = s(r, n);
        try { return Time.valueOf(v.length() == 5 ? v + ":00" : v); } catch (IllegalArgumentException e) { return null; }
    }

    /**
     * Indica si una casilla del formulario vino marcada.
     *
     * @param r solicitud HTTP
     * @param n nombre del parámetro
     * @return true si la casilla está marcada
     */
    protected boolean marcado(HttpServletRequest r, String n) {
        String v = r.getParameter(n);
        return "1".equals(v) || "on".equals(v) || "true".equals(v);
    }

    /**
     * Fecha de hoy según el reloj del servidor.
     *
     * @return la fecha de hoy
     */
    protected static Date hoy() { return Date.valueOf(LocalDate.now()); }

    /**
     * Lee el parámetro «accion», que indica qué operación pidió el formulario.
     *
     * @param r solicitud HTTP
     * @return el nombre de la acción, o cadena vacía
     */
    protected String accion(HttpServletRequest r) { return s(r, "accion"); }

    // ------------------------------------------------------------- sesión
    /**
     * Usuario que inició sesión (lo deja SesionFilter en la solicitud).
     *
     * @param r solicitud HTTP
     * @return el usuario conectado
     */
    protected Usuario usuario(HttpServletRequest r) { return (Usuario) r.getAttribute("usuario"); }

    /**
     * Indica si el usuario conectado tiene habilitado un módulo.
     *
     * @param r solicitud HTTP
     * @param clave clave
     * @return true si tiene el módulo
     */
    @SuppressWarnings("unchecked")
    protected boolean tiene(HttpServletRequest r, String clave) { return ((Set<String>) r.getAttribute("permisos")).contains(clave); }

    // ------------------------------------------------------------- avisos
    /**
     * Aviso que se muestra en la PRÓXIMA página (después de redirigir).
     *
     * @param r solicitud HTTP
     * @param tipo tipo
     * @param mensaje texto del aviso
     */
    @SuppressWarnings("unchecked")
    protected void aviso(HttpServletRequest r, String tipo, String mensaje) {
        List<String[]> l = (List<String[]>) r.getSession().getAttribute("flash");
        if (l == null) l = new ArrayList<>();
        l.add(new String[]{tipo, mensaje});
        r.getSession().setAttribute("flash", l);
    }

    /**
     * Aviso que se muestra en ESTA página (cuando se vuelve a mostrar un formulario con errores).
     *
     * @param r solicitud HTTP
     * @param tipo tipo
     * @param mensaje texto del aviso
     */
    @SuppressWarnings("unchecked")
    protected void avisoAhora(HttpServletRequest r, String tipo, String mensaje) {
        List<String[]> l = (List<String[]>) r.getAttribute("avisos");
        if (l == null) l = new ArrayList<>();
        l.add(new String[]{tipo, mensaje});
        r.setAttribute("avisos", l);
    }

    // ------------------------------------------------------------ navegación
    /**
     * Muestra una vista JSP de la carpeta WEB-INF/vistas.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @param vista ruta de la vista dentro de WEB-INF/vistas, sin .jsp
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    protected void ver(HttpServletRequest req, HttpServletResponse res, String vista) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/vistas/" + vista + ".jsp").forward(req, res);
    }

    /**
     * Redirige el navegador a otra dirección de la aplicación.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @param ruta dirección dentro de la aplicación (por ejemplo /pagos)
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    protected void ir(HttpServletRequest req, HttpServletResponse res, String ruta) throws IOException {
        res.sendRedirect(req.getContextPath() + ruta);
    }
}
