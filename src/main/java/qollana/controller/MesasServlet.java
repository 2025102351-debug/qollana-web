package qollana.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.MesaDAO;
import qollana.model.Mesa;
import qollana.util.AppException;

/** Mapa de salón: ver mesas por zona, cambiar estado y (administrador) crear, editar o eliminar mesas. */
@WebServlet("/mesas")
public class MesasServlet extends BaseServlet {
    private final MesaDAO dao = new MesaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("ver")) {
            Mesa m = dao.porId(i(req, "id"));
            if (m == null) throw new AppException("Esa mesa no existe.");
            req.setAttribute("m", m);
            ver(req, res, "mesas/detalle");
        } else if (a.equals("nueva") || a.equals("editar")) {
            soloAdmin(req);
            Mesa m = a.equals("nueva") ? new Mesa() : dao.porId(i(req, "id"));
            if (m == null) throw new AppException("Esa mesa no existe.");
            if (m.getZona() == null) { m.setZona("Salón principal"); m.setCapacidad(4); }
            req.setAttribute("m", m);
            ver(req, res, "mesas/form");
        } else {
            java.util.List<Mesa> mesas = dao.listar();
            req.setAttribute("mesas", mesas);
            req.setAttribute("zonaSel", s(req, "zona"));
            req.setAttribute("plano", qollana.util.Plano.svg(mesas, false, req.getContextPath() + "/mesas?accion=ver&id="));
            req.setAttribute("sinUbicar", mesas.stream().filter(x -> !x.isUbicada()).count());
            String link = qollana.util.Red.linkReservas(req);
            req.setAttribute("linkReservas", link);
            req.setAttribute("linkSoloPc", qollana.util.Red.soloEstaPc(link));
            ver(req, res, "mesas/mapa");
        }
    }

    /** Número opcional: vacío = null. */
    private Integer entero(HttpServletRequest req, String n) {
        String v = s(req, n);
        if (v.isEmpty()) return null;
        try { return Integer.valueOf(v); } catch (NumberFormatException e) { throw new AppException("Escribe solo números en la posición y el tamaño de la mesa."); }
    }

    private void soloAdmin(HttpServletRequest req) {
        if (!tiene(req, "PERFILES")) throw new AppException("Solo el administrador puede crear, editar o eliminar mesas.");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("estado")) {
            dao.cambiarEstado(i(req, "id"), s(req, "estado"));
            aviso(req, "ok", "Estado de la mesa actualizado.");
            ir(req, res, "/mesas");
        } else if (a.equals("eliminar")) {
            soloAdmin(req);
            dao.eliminar(i(req, "id"));
            aviso(req, "ok", "Mesa eliminada.");
            ir(req, res, "/mesas");
        } else {
            soloAdmin(req);
            Mesa m = new Mesa();
            m.setId(i(req, "id"));
            m.setNumero(i(req, "numero"));
            m.setZona(s(req, "zona"));
            m.setCapacidad(i(req, "capacidad"));
            m.setEtiqueta(s(req, "etiqueta"));
            m.setPosX(entero(req, "posX"));
            m.setPosY(entero(req, "posY"));
            m.setAncho(entero(req, "ancho"));
            m.setAlto(entero(req, "alto"));
            try {
                dao.guardar(m);
                aviso(req, "ok", "Mesa guardada.");
                ir(req, res, "/mesas");
            } catch (AppException e) {
                avisoAhora(req, "error", e.getMessage());
                req.setAttribute("m", m);
                ver(req, res, "mesas/form");
            }
        }
    }
}
