package qollana.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ProveedorDAO;
import qollana.model.Proveedor;
import qollana.util.AppException;

/** CUS-16 Registro de proveedores. */
@WebServlet("/proveedores")
public class ProveedoresServlet extends BaseServlet {
    private final ProveedorDAO dao = new ProveedorDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("nuevo") || a.equals("editar")) {
            Proveedor p = a.equals("nuevo") ? vacio() : dao.porId(i(req, "id"));
            if (p == null) throw new AppException("Ese proveedor no existe.");
            req.setAttribute("p", p);
            ver(req, res, "proveedores/form");
        } else {
            req.setAttribute("proveedores", dao.listar(s(req, "q"), s(req, "activos").equals("1")));
            req.setAttribute("q", s(req, "q"));
            req.setAttribute("soloActivos", s(req, "activos").equals("1"));
            ver(req, res, "proveedores/lista");
        }
    }

    private Proveedor vacio() {
        Proveedor p = new Proveedor();
        p.setRuc(""); p.setRazonSocial(""); p.setTelefono(""); p.setDireccion(""); p.setActivo(true);
        return p;
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (accion(req).equals("eliminar")) {
            try { dao.eliminar(i(req, "id")); aviso(req, "ok", "Proveedor eliminado."); }
            catch (AppException e) { aviso(req, "error", "Ese proveedor tiene compras registradas. Desactívalo en lugar de eliminarlo."); }
            ir(req, res, "/proveedores");
            return;
        }
        Proveedor p = new Proveedor();
        p.setId(i(req, "id"));
        p.setRuc(s(req, "ruc"));
        p.setRazonSocial(s(req, "razonSocial"));
        p.setTelefono(s(req, "telefono"));
        p.setDireccion(s(req, "direccion"));
        p.setActivo(marcado(req, "activo"));
        try {
            dao.guardar(p);
            aviso(req, "ok", "Proveedor guardado.");
            ir(req, res, "/proveedores");
        } catch (AppException e) {
            avisoAhora(req, "error", e.getMessage());
            req.setAttribute("p", p);
            ver(req, res, "proveedores/form");
        }
    }
}
