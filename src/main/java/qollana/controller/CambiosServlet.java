package qollana.controller;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ComandaDAO;
import qollana.model.Detalle;
import qollana.model.Usuario;
import qollana.util.Cambios;

/**
 * Actualización en tiempo real. Las pantallas abiertas consultan esta dirección cada pocos segundos (app.js).
 * Devuelve el número de cambios; si es distinto al anterior, la pantalla se recarga sola.
 * Al mozo le devuelve además sus productos listos para servir (aviso con sonido)
 * y a cocina o bar la cantidad de productos nuevos de su área.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/cambios")
public class CambiosServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public CambiosServlet() {}

    /** Acceso a las comandas. */
    private final ComandaDAO comandas = new ComandaDAO();

    /**
     * Muestra la pantalla del módulo: la lista, el formulario o el detalle según el parámetro «accion».
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Usuario u = usuario(req);
        StringBuilder j = new StringBuilder("{\"v\":").append(Cambios.actual());
        String rol = u.getRolNombre();
        if ("Mozo".equals(rol)) {
            j.append(",\"listos\":[");
            boolean primero = true;
            for (Detalle d : comandas.listosDeMozo(u.getId())) {
                if (!primero) j.append(',');
                primero = false;
                j.append("{\"id\":").append(d.getId()).append(",\"t\":\"")
                 .append(json(d.getCantidad() + " × " + d.getProductoNombre() + " · Mesa " + d.getMesaNumero())).append("\"}");
            }
            j.append(']');
        } else if ("Cocina".equals(rol) || "Bar".equals(rol)) {
            j.append(",\"nuevos\":").append(comandas.nuevos("Cocina".equals(rol) ? "cocina" : "bar"));
        }
        j.append('}');
        res.setContentType("application/json;charset=UTF-8");
        res.setHeader("Cache-Control", "no-store");
        res.getWriter().write(j.toString());
    }

    /**
     * Escapa un texto para ponerlo dentro de comillas en JSON.
     *
     * @param v texto
     * @return el texto escapado
     */
    private static String json(String v) {
        StringBuilder s = new StringBuilder();
        for (char c : v.toCharArray()) {
            if (c == '"' || c == '\\') s.append('\\').append(c);
            else if (c < 32) s.append(' ');
            else s.append(c);
        }
        return s.toString();
    }
}
