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

/** CUS-15 Control de stock: insumos, alertas de stock mínimo y movimientos. */
@WebServlet("/stock")
public class StockServlet extends BaseServlet {
    private final InsumoDAO dao = new InsumoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("nuevo") || a.equals("editar")) {
            Insumo x = a.equals("nuevo") ? vacio() : dao.porId(i(req, "id"));
            if (x == null) throw new AppException("Ese insumo no existe.");
            req.setAttribute("x", x);
            ver(req, res, "stock/form");
        } else if (a.equals("mover")) {
            Insumo x = dao.porId(i(req, "id"));
            if (x == null) throw new AppException("Ese insumo no existe.");
            req.setAttribute("x", x);
            req.setAttribute("tipo", s(req, "tipo").equals("salida") ? "salida" : "ingreso");
            ver(req, res, "stock/mover");
        } else if (a.equals("historial")) {
            int id = i(req, "id");
            req.setAttribute("x", id == 0 ? null : dao.porId(id));
            req.setAttribute("movimientos", dao.movimientos(id));
            ver(req, res, "stock/historial");
        } else {
            boolean bajos = s(req, "bajos").equals("1");
            req.setAttribute("insumos", dao.listar(s(req, "q"), bajos));
            req.setAttribute("q", s(req, "q"));
            req.setAttribute("soloBajos", bajos);
            req.setAttribute("cuentaBajos", dao.cuentaBajos());
            ver(req, res, "stock/lista");
        }
    }

    private Insumo vacio() {
        Insumo x = new Insumo();
        x.setNombre(""); x.setCategoria(""); x.setUnidad("");
        x.setStockActual(BigDecimal.ZERO); x.setStockMinimo(BigDecimal.ZERO);
        return x;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("eliminar")) {
            dao.eliminar(i(req, "id"));
            aviso(req, "ok", "Insumo eliminado.");
            ir(req, res, "/stock");
        } else if (a.equals("mover")) {
            int id = i(req, "id");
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
