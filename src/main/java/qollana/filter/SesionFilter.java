package qollana.filter;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import qollana.dao.UsuarioDAO;
import qollana.model.Usuario;
import qollana.util.Cambios;
import qollana.util.Modulos;
import qollana.util.Seguridad;

/**
 * Se ejecuta antes de cada página: exige iniciar sesión, revisa que el usuario tenga el módulo
 * habilitado, protege los formularios (CSRF) y prepara los datos del menú.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebFilter("/*")
public class SesionFilter implements Filter {
    /** Crea el componente; lo instancia el servidor Tomcat. */
    public SesionFilter() {}

    /**
     * Revisa cada solicitud: deja pasar archivos y la página pública, exige sesión, valida el token CSRF,
     * verifica el permiso del módulo según el usuario y su rol, prepara el menú y, después de cada
     * formulario, registra el cambio para el tiempo real.
     *
     * @param rq solicitud
     * @param rs resultado de la consulta
     * @param chain cadena de filtros
     * @throws IOException si falla la lectura o escritura de la respuesta
     * @throws ServletException si falla la vista
     */
    @Override
    @SuppressWarnings("unchecked")
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse res = (HttpServletResponse) rs;
        req.setCharacterEncoding("UTF-8");
        String ctx = req.getContextPath();
        String ruta = req.getRequestURI().substring(ctx.length());

        if (ruta.startsWith("/css/") || ruta.startsWith("/js/") || ruta.startsWith("/img/")) { chain.doFilter(rq, rs); return; }
        if (ruta.equals("/ambiente")) { chain.doFilter(rq, rs); return; }   // página pública para clientes (solo lectura)
        if (ruta.isEmpty() || ruta.equals("/")) { res.sendRedirect(ctx + "/inicio"); return; }

        HttpSession ses = req.getSession(true);
        if (ses.getAttribute("csrf") == null) ses.setAttribute("csrf", Seguridad.tokenNuevo());
        String csrf = (String) ses.getAttribute("csrf");
        req.setAttribute("csrf", csrf);
        req.setAttribute("ctx", ctx);

        // avisos pendientes (los que dejó la página anterior antes de redirigir)
        Object flash = ses.getAttribute("flash");
        if (flash != null) { req.setAttribute("avisos", flash); ses.removeAttribute("flash"); }

        if (req.getMethod().equals("POST")) {
            String enviado = req.getParameter("csrf");
            if (enviado == null || !java.security.MessageDigest.isEqual(enviado.getBytes(), csrf.getBytes())) {
                res.sendError(400, "El formulario venció. Vuelve atrás, recarga la página e inténtalo otra vez.");
                return;
            }
        }

        boolean publica = ruta.equals("/login");
        Integer uid = (Integer) ses.getAttribute("uid");
        Usuario u = uid == null ? null : new UsuarioDAO().porId(uid);
        if (u != null && !u.isActivo()) { ses.invalidate(); u = null; }

        if (u == null) {
            if (publica) { chain.doFilter(rq, rs); return; }
            if (ruta.equals("/logout")) { res.sendRedirect(ctx + "/login"); return; }
            res.sendRedirect(ctx + "/login");
            return;
        }

        final String rol = u.getRolNombre();
        List<String> claves = u.getListaModulos().stream().filter(k -> Modulos.permitidoParaRol(k, rol)).collect(Collectors.toList());
        req.setAttribute("usuario", u);
        req.setAttribute("permisos", new HashSet<>(claves));
        List<Modulos.Info> menu = Modulos.de(claves);
        req.setAttribute("menu", menu);
        req.setAttribute("menuPrincipal", menu.stream().filter(Modulos.Info::isPrincipal).collect(Collectors.toList()));
        req.setAttribute("menuMas", menu);

        if (publica) { res.sendRedirect(ctx + "/inicio"); return; }

        String modulo = Modulos.claveDeRuta(ruta);
        if (modulo != null && (!claves.contains(modulo) || !Modulos.permitidoParaRol(modulo, u.getRolNombre()))) {
            List<String[]> avisos = (List<String[]>) ses.getAttribute("flash");
            if (avisos == null) avisos = new java.util.ArrayList<>();
            avisos.add(new String[]{"error", "No tienes permiso para entrar a ese módulo."});
            ses.setAttribute("flash", avisos);
            res.sendRedirect(ctx + "/inicio");
            return;
        }
        res.setHeader("Cache-Control", "no-store");
        req.setAttribute("versionCambios", Cambios.actual());
        chain.doFilter(rq, rs);
        if (req.getMethod().equals("POST")) Cambios.marcar();   // avisa a las pantallas abiertas que hubo un cambio
    }
}
