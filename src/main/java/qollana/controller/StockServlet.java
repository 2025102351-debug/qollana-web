package qollana.controller;

import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.InsumoDAO;
import qollana.model.Insumo;
import qollana.util.AppException;

/**
 * CUS-15 Control de stock: insumos, alertas de stock mínimo y movimientos.
 * Cada área (cocina, bar y general) tiene su propio stock: cocina y bar solo ven el suyo; administrador y almacén ven todo.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/stock")
public class StockServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public StockServlet() {}

    /** Acceso a datos del módulo. */
    private final InsumoDAO dao = new InsumoDAO();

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
        String fija = areaFija(req);
        req.setAttribute("areaFija", fija);
        req.setAttribute("areas", InsumoDAO.AREAS);
        if (a.equals("nuevo") || a.equals("editar")) {
            Insumo x = a.equals("nuevo") ? vacio(fija) : propio(req, i(req, "id"));
            req.setAttribute("x", x);
            ver(req, res, "stock/form");
        } else if (a.equals("mover")) {
            Insumo x = propio(req, i(req, "id"));
            req.setAttribute("x", x);
            req.setAttribute("tipo", s(req, "tipo").equals("salida") ? "salida" : "ingreso");
            ver(req, res, "stock/mover");
        } else if (a.equals("historial")) {
            int id = i(req, "id");
            req.setAttribute("x", id == 0 ? null : propio(req, id));
            req.setAttribute("movimientos", dao.movimientos(id, fija));
            ver(req, res, "stock/historial");
        } else {
            boolean bajos = s(req, "bajos").equals("1");
            String area = fija != null ? fija : (InsumoDAO.AREAS.contains(s(req, "area")) ? s(req, "area") : "");
            req.setAttribute("insumos", dao.listar(s(req, "q"), bajos, area));
            req.setAttribute("q", s(req, "q"));
            req.setAttribute("area", area);
            req.setAttribute("soloBajos", bajos);
            req.setAttribute("cuentaBajos", dao.cuentaBajos(area));
            ver(req, res, "stock/lista");
        }
    }

    /**
     * Área fija del usuario: cocina y bar solo ven y mueven su propio stock; administrador y almacén ven todas.
     *
     * @param req solicitud HTTP
     * @return "cocina", "bar" o null si el rol puede ver todas las áreas
     */
    private String areaFija(HttpServletRequest req) {
        String rol = usuario(req).getRolNombre();
        return "Cocina".equals(rol) ? "cocina" : "Bar".equals(rol) ? "bar" : null;
    }

    /**
     * Busca un insumo y verifica que sea del área del usuario.
     *
     * @param req solicitud HTTP
     * @param id id del insumo
     * @return el insumo
     */
    private Insumo propio(HttpServletRequest req, int id) {
        Insumo x = dao.porId(id);
        if (x == null) throw new AppException("Ese insumo no existe.");
        String fija = areaFija(req);
        if (fija != null && !fija.equals(x.getArea())) throw new AppException("Ese insumo es de otra área. Solo puedes ver y mover el stock de " + fija + ".");
        return x;
    }

    /**
     * Crea un insumo vacío para el formulario de nuevo insumo.
     *
     * @param area área del usuario (o null para elegirla en el formulario)
     * @return el insumo vacío
     */
    private Insumo vacio(String area) {
        Insumo x = new Insumo();
        x.setNombre(""); x.setCategoria(""); x.setUnidad(""); x.setArea(area == null ? "cocina" : area);
        x.setStockActual(BigDecimal.ZERO); x.setStockMinimo(BigDecimal.ZERO);
        return x;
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
        String a = accion(req);
        String fija = areaFija(req);
        req.setAttribute("areaFija", fija);
        req.setAttribute("areas", InsumoDAO.AREAS);
        if (a.equals("eliminar")) {
            propio(req, i(req, "id"));
            dao.eliminar(i(req, "id"));
            aviso(req, "ok", "Insumo eliminado.");
            ir(req, res, "/stock");
        } else if (a.equals("mover")) {
            int id = i(req, "id");
            propio(req, id);
            try {
                dao.mover(id, s(req, "tipo"), dec(req, "cantidad"), s(req, "motivo"), usuario(req).getId());
                aviso(req, "ok", "Movimiento registrado.");
                ir(req, res, "/stock");
            } catch (AppException e) {
                avisoAhora(req, "error", e.getMessage());
                req.setAttribute("x", dao.porId(id));
                req.setAttribute("tipo", s(req, "tipo"));
                ver(req, res, "stock/mover");
            }
        } else {
            Insumo x = new Insumo();
            x.setId(i(req, "id"));
            x.setNombre(s(req, "nombre"));
            x.setCategoria(s(req, "categoria"));
            if (x.getId() != 0) propio(req, x.getId());
            x.setArea(fija != null ? fija : s(req, "area"));   // cocina y bar solo crean insumos de su área
            x.setUnidad(s(req, "unidad"));
            x.setStockActual(x.getId() == 0 ? dec(req, "stockActual") : null);
            x.setStockMinimo(dec(req, "stockMinimo"));
            try {
                if (x.getId() != 0) x.setStockActual(BigDecimal.ZERO);   // al editar no se cambia el stock (se usa Ingreso/Salida)
                dao.guardar(x);
                aviso(req, "ok", "Insumo guardado.");
                ir(req, res, "/stock");
            } catch (AppException e) {
                avisoAhora(req, "error", e.getMessage());
                if (x.getStockActual() == null) x.setStockActual(BigDecimal.ZERO);
                if (x.getStockMinimo() == null) x.setStockMinimo(BigDecimal.ZERO);
                req.setAttribute("x", x);
                ver(req, res, "stock/form");
            }
        }
    }
}
