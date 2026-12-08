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

/**
 * Comandas: CUS-07 Entrega de pedidos, CUS-09 Preparación de alimentos, CUS-10 Preparación de bebidas.
 * Cocina y bar solo empiezan a preparar y marcan listo; el mozo entrega o devuelve; el resto solo mira.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/comandas")
public class ComandasServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public ComandasServlet() {}

    /** Acceso a datos del módulo. */
    private final ComandaDAO dao = new ComandaDAO();

    /**
     * Cocina solo ve cocina; Bar solo ve bar; el resto elige.
     *
     * @param req solicitud HTTP
     * @return "cocina", "bar" o null si el rol no tiene área fija
     */
    private String destinoFijo(HttpServletRequest req) {
        String rol = usuario(req).getRolNombre();
        return rol.equals("Cocina") ? "cocina" : rol.equals("Bar") ? "bar" : null;
    }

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
        req.setAttribute("esMozo", esMozo(req));
        ver(req, res, "comandas/tablero");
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
        String fijo = destinoFijo(req);
        boolean mozo = esMozo(req);
        int id = i(req, "id");
        try {
            Detalle d = dao.porId(id);
            if (d == null) throw new AppException("Ese producto ya no existe.");
            if (fijo != null && !fijo.equals(d.getDestino()))
                throw new AppException("Ese producto no es de tu área.");
            switch (accion(req)) {
                case "preparar":       // CUS-09/10: cocina o bar empieza a preparar
                    if (fijo == null) throw new AppException("Solo cocina o bar preparan los pedidos.");
                    dao.cambiar(id, "nuevo", "en_preparacion");
                    break;
                case "listo":          // CUS-09/10: cocina o bar termina; el mozo recibe el aviso
                    if (fijo == null) throw new AppException("Solo cocina o bar marcan un pedido como listo.");
                    dao.cambiar(id, "en_preparacion", "listo");
                    aviso(req, "ok", "Pedido listo: se avisó al mozo.");
                    break;
                case "entregar":       // CUS-07: solo el mozo confirma que lo llevó a la mesa
                    if (!mozo) throw new AppException("Solo el mozo marca un pedido como entregado.");
                    dao.cambiar(id, "listo", "entregado");
                    break;
                case "devolver":       // CUS-07: llegó mal a la mesa, vuelve a la cola
                    if (!mozo) throw new AppException("Solo el mozo puede devolver un pedido.");
                    dao.devolver(id, s(req, "motivo"));
                    aviso(req, "ok", "Producto devuelto a la cola con el motivo anotado.");
                    break;
                default: throw new AppException("Acción no reconocida.");
            }
        } catch (AppException e) {
            aviso(req, "error", e.getMessage());
        }
        String destino = s(req, "destino");
        ir(req, res, "/comandas" + (destino.matches("cocina|bar") ? "?destino=" + destino : ""));
    }

    /**
     * true si el usuario es mozo: es el único que entrega y devuelve pedidos.
     *
     * @param req solicitud HTTP
     * @return true si el rol es Mozo
     */
    private boolean esMozo(HttpServletRequest req) { return "Mozo".equals(usuario(req).getRolNombre()); }
}
