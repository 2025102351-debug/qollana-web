package qollana.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ComandaDAO;
import qollana.model.Detalle;
import qollana.util.AppException;

/** Comandas: CUS-07 Entrega de pedidos, CUS-09 Preparación de alimentos, CUS-10 Preparación de bebidas. */
@WebServlet("/comandas")
public class ComandasServlet extends BaseServlet {
    private final ComandaDAO dao = new ComandaDAO();

    /** Cocina solo ve cocina; Bar solo ve bar; el resto elige. */
    private String destinoFijo(HttpServletRequest req) {
        String rol = usuario(req).getRolNombre();
        return rol.equals("Cocina") ? "cocina" : rol.equals("Bar") ? "bar" : null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String fijo = destinoFijo(req);
        String destino = fijo != null ? fijo : s(req, "destino");
        if (!destino.matches("|cocina|bar")) destino = "";
        List<Detalle> nuevos = new ArrayList<>(), preparando = new ArrayList<>(), listos = new ArrayList<>(), entregados = new ArrayList<>();
        for (Detalle d : dao.tablero(destino)) {
            switch (d.getEstado()) {
                case "nuevo": nuevos.add(d); break;
                case "en_preparacion": preparando.add(d); break;
                case "listo": listos.add(d); break;
                default: entregados.add(d);
            }
        }
        req.setAttribute("nuevos", nuevos);
        req.setAttribute("preparando", preparando);
        req.setAttribute("listos", listos);
        req.setAttribute("entregados", entregados);
        req.setAttribute("destino", destino);
        req.setAttribute("destinoFijo", fijo != null);
        ver(req, res, "comandas/tablero");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String fijo = destinoFijo(req);
        int id = i(req, "id");
        try {
            Detalle d = dao.porId(id);
            if (d == null) throw new AppException("Ese producto ya no existe.");
            if (fijo != null && !fijo.equals(d.getDestino()))
                throw new AppException("Ese producto no es de tu área.");
            switch (accion(req)) {
                case "avanzar": dao.avanzar(id); break;
                case "devolver": dao.devolver(id, s(req, "motivo")); aviso(req, "ok", "Producto devuelto a la cola con la incidencia anotada."); break;
                case "incidencia":
                    dao.incidencia(id, s(req, "texto"), marcado(req, "agotar"));
                    aviso(req, "ok", marcado(req, "agotar") ? "Incidencia anotada y producto marcado como agotado." : "Incidencia anotada.");
                    break;
                default: throw new AppException("Acción no reconocida.");
            }
        } catch (AppException e) {
            aviso(req, "error", e.getMessage());
        }
        String destino = s(req, "destino");
        ir(req, res, "/comandas" + (destino.matches("cocina|bar") ? "?destino=" + destino : ""));
    }
}
