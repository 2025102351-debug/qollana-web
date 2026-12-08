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

/**
 * CUS-04 Registro de reservas.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/reservas")
public class ReservasServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public ReservasServlet() {}

    /** Acceso a datos del módulo. */
    private final ReservaDAO dao = new ReservaDAO();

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
            req.setAttribute("linkReservas", qollana.util.Red.linkReservas(req));
            req.setAttribute("linkSoloPc", qollana.util.Red.soloEstaPc(qollana.util.Red.linkReservas(req)));
            req.setAttribute("hoy", hoy());
            ver(req, res, "reservas/lista");
        }
    }

    /**
     * Muestra el formulario de reserva con la lista de clientes y mesas.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @param r solicitud HTTP
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    private void formulario(HttpServletRequest req, HttpServletResponse res, Reserva r) throws ServletException, IOException {
        req.setAttribute("r", r);
        req.setAttribute("clientes", new ClienteDAO().listar(""));
        req.setAttribute("mesas", new MesaDAO().listar());
        ver(req, res, "reservas/form");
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
        if (a.equals("estado")) {
            int id = i(req, "id");
            String estado = s(req, "estado");
            if (!estado.matches("confirmada|cancelada|atendida")) throw new AppException("Estado no válido.");
            Reserva r = dao.porId(id);
            dao.cambiarEstado(id, estado);
            if (estado.equals("atendida") && r != null && !tiene(req, "VENTA")) {   // admin o cajera: el pedido lo toma el mozo
                aviso(req, "ok", "Llegó " + r.getClienteNombre() + ". El mozo ya puede tomar su pedido en la mesa.");
                ir(req, res, "/reservas");
                return;
            }
            if (estado.equals("atendida") && r != null) {
                aviso(req, "ok", "El cliente llegó. Ya puedes tomar su pedido.");
                ir(req, res, "/venta?mesa=" + r.getMesaId() + "&cliente=" + r.getClienteId());
                return;
            }
            aviso(req, "ok", estado.equals("cancelada") ? "Reserva cancelada." : "Reserva confirmada.");
            ir(req, res, "/reservas");
        } else if (a.equals("hora")) {
            dao.cambiarHora(i(req, "id"), hora(req, "hora"));
            aviso(req, "ok", "Hora de la reserva actualizada.");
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
