package qollana.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.CompraDAO;
import qollana.dao.InsumoDAO;
import qollana.dao.ProveedorDAO;
import qollana.model.Compra;
import qollana.util.AppException;

/**
 * CUS-17 Registro de compras: al registrar, el stock de cada insumo aumenta.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/compras")
public class ComprasServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public ComprasServlet() {}

    /** Acceso a datos del módulo. */
    private final CompraDAO dao = new CompraDAO();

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
        if (a.equals("nueva")) {
            formulario(req, res, hoy().toString(), 0, "", new ArrayList<>());
        } else if (a.equals("ver")) {
            Compra c = dao.porId(i(req, "id"));
            if (c == null) throw new AppException("Esa compra no existe.");
            req.setAttribute("c", c);
            req.setAttribute("lineas", dao.detalle(c.getId()));
            ver(req, res, "compras/detalle");
        } else {
            req.setAttribute("compras", dao.listar());
            ver(req, res, "compras/lista");
        }
    }

    /**
     * Muestra el formulario de compra con proveedores, insumos y las líneas ya escritas.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @param fecha fecha
     * @param proveedor proveedor
     * @param incidencia incidencia
     * @param lineas líneas de la compra
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    private void formulario(HttpServletRequest req, HttpServletResponse res, String fecha, int proveedor, String incidencia,
                            List<Map<String, String>> lineas) throws ServletException, IOException {
        req.setAttribute("proveedores", new ProveedorDAO().listar("", true));
        req.setAttribute("insumos", new InsumoDAO().listar("", false, ""));
        req.setAttribute("fecha", fecha);
        req.setAttribute("proveedorSel", proveedor);
        req.setAttribute("incidencia", incidencia);
        req.setAttribute("lineas", lineas);
        ver(req, res, "compras/form");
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
        if (accion(req).equals("incidencia")) {
            dao.anotarIncidencia(i(req, "id"), s(req, "texto"));
            aviso(req, "ok", "Incidencia actualizada.");
            ir(req, res, "/compras?accion=ver&id=" + i(req, "id"));
            return;
        }
        String[] ins = req.getParameterValues("insumoId"), can = req.getParameterValues("cantidad"), cos = req.getParameterValues("costo");
        List<Map<String, String>> lineas = new ArrayList<>();
        List<Integer> idsOk = new ArrayList<>();
        List<BigDecimal> cantOk = new ArrayList<>(), costoOk = new ArrayList<>();
        boolean lineaMala = false;
        for (int k = 0; ins != null && k < ins.length; k++) {
            String vi = ins[k].trim(), vc = can[k].trim().replace(',', '.'), vp = cos[k].trim().replace(',', '.');
            if (vi.isEmpty() && vc.isEmpty() && vp.isEmpty()) continue;
            Map<String, String> l = new HashMap<>();
            l.put("insumoId", vi); l.put("cantidad", can[k]); l.put("costo", cos[k]);
            lineas.add(l);
            try {
                idsOk.add(Integer.parseInt(vi));
                cantOk.add(new BigDecimal(vc));
                costoOk.add(new BigDecimal(vp));
            } catch (NumberFormatException e) { lineaMala = true; }
        }
        int prov = i(req, "proveedorId");
        try {
            if (lineaMala) throw new AppException("Revisa las líneas: cada insumo necesita cantidad y costo con números.");
            int id = dao.registrar(prov, usuario(req).getId(), fecha(req, "fecha"),
                    idsOk.stream().mapToInt(Integer::intValue).toArray(), cantOk.toArray(new BigDecimal[0]), costoOk.toArray(new BigDecimal[0]),
                    s(req, "incidencia"));
            aviso(req, "ok", "Compra registrada y stock actualizado.");
            ir(req, res, "/compras?accion=ver&id=" + id);
        } catch (AppException e) {
            avisoAhora(req, "error", e.getMessage());
            formulario(req, res, s(req, "fecha"), prov, s(req, "incidencia"), lineas);
        }
    }
}
