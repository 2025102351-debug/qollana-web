package qollana.controller;

import java.io.IOException;
import java.sql.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ClienteDAO;
import qollana.dao.MesaDAO;
import qollana.dao.ReservaDAO;
import qollana.model.Reserva;
import qollana.util.AppException;

/** CUS-04 Registro de reservas. */
@WebServlet("/reservas")
public class ReservasServlet extends BaseServlet {
    private final ReservaDAO dao = new ReservaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("nueva")) {
            Reserva r = new Reserva();
            r.setFecha(hoy());
            r.setPersonas(2);
            r.setClienteId(i(req, "cliente"));
            r.setMesaId(i(req, "mesa"));
            formulario(req, res, r);
        } else if (a.equals("editar")) {
            Reserva r = dao.porId(i(req, "id"));
            if (r == null) throw new AppException("Esa reserva no existe.");
            formulario(req, res, r);
        } else {
            Date desde = fecha(req, "desde") == null ? hoy() : fecha(req, "desde");
            req.setAttribute("reservas", dao.listar(desde, s(req, "estado")));
            req.setAttribute("desde", desde);
            req.setAttribute("estadoSel", s(req, "estado"));
            ver(req, res, "reservas/lista");
        }
    }

    private void formulario(HttpServletRequest req, HttpServletResponse res, Reserva r) throws ServletException, IOException {
        req.setAttribute("r", r);
        req.setAttribute("clientes", new ClienteDAO().listar(""));
        req.setAttribute("mesas", new MesaDAO().listar());
        ver(req, res, "reservas/form");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String a = accion(req);
        if (a.equals("estado")) {
            int id = i(req, "id");
            String estado = s(req, "estado");
            if (!estado.matches("confirmada|cancelada|atendida")) throw new AppException("Estado no válido.");
            Reserva r = dao.porId(id);
            dao.cambiarEstado(id, estado);
            if (estado.equals("atendida") && r != null) {
                aviso(req, "ok", "El cliente llegó. Ya puedes tomar su pedido.");
                ir(req, res, "/venta?mesa=" + r.getMesaId() + "&cliente=" + r.getClienteId());
                return;
            }
            aviso(req, "ok", estado.equals("cancelada") ? "Reserva cancelada." : "Reserva confirmada.");
            ir(req, res, "/reservas");
        } else if (a.equals("eliminar")) {
            dao.eliminar(i(req, "id"));
            aviso(req, "ok", "Reserva eliminada.");
            ir(req, res, "/reservas");
        } else {
            Reserva r = new Reserva();
            r.setId(i(req, "id"));
            r.setClienteId(i(req, "clienteId"));
            r.setMesaId(i(req, "mesaId"));
            r.setFecha(fecha(req, "fecha"));
            r.setHora(hora(req, "hora"));
            r.setPersonas(i(req, "personas"));
            r.setUsuarioId(usuario(req).getId());
            try {
                dao.guardar(r);
                aviso(req, "ok", r.getId() == 0 ? "Reserva registrada." : "Reserva actualizada.");
                ir(req, res, "/reservas");
            } catch (AppException e) {
                avisoAhora(req, "error", e.getMessage());
                formulario(req, res, r);
            }
        }
    }
}
