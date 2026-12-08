package qollana.controller;

import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ClienteDAO;
import qollana.dao.PagoDAO;
import qollana.dao.PedidoDAO;
import qollana.model.Cliente;
import qollana.model.Comprobante;
import qollana.model.Pedido;
import qollana.util.AppException;

/**
 * CUS-12 Registro de pagos y CUS-11 Generación de comprobantes.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/pagos")
public class PagosServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public PagosServlet() {}

    /** Acceso a datos del módulo. */
    private final PagoDAO dao = new PagoDAO();
    /** Acceso a los pedidos. */
    private final PedidoDAO pedidos = new PedidoDAO();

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
        switch (accion(req)) {
            case "cobrar": {
                if (!esCajero(req)) throw new AppException("Solo el cajero cobra las cuentas. Tú puedes ver las cuentas y los comprobantes.");
                Pedido p = pedidos.porId(i(req, "pedido"));
                if (p == null || !p.getEstado().equals("abierto")) throw new AppException("Ese pedido ya no está abierto.");
                pantallaCobro(req, res, p, "efectivo", "", "boleta", "", "");
                return;
            }
            case "comprobante": {
                Comprobante c = dao.comprobante(i(req, "id"));
                if (c == null) throw new AppException("Ese comprobante no existe.");
                req.setAttribute("c", c);
                req.setAttribute("detalles", pedidos.detalles(c.getPedidoId()));
                ver(req, res, "pagos/comprobante");
                return;
            }
            case "historial":
                req.setAttribute("comprobantes", dao.recientes(s(req, "q")));
                req.setAttribute("q", s(req, "q"));
                ver(req, res, "pagos/historial");
                return;
            default:
                req.setAttribute("esCajero", esCajero(req));
                req.setAttribute("pedidos", pedidos.abiertos());
                ver(req, res, "pagos/pendientes");
        }
    }

    /**
     * Muestra la pantalla de cobro de un pedido con sus productos y los datos ya escritos.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @param p objeto a guardar
     * @param metodo método de pago: efectivo, tarjeta o yape_plin
     * @param recibido monto recibido en efectivo
     * @param tipo tipo
     * @param documento DNI o RUC del cliente
     * @param cliente nombre o razón social del cliente
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    private void pantallaCobro(HttpServletRequest req, HttpServletResponse res, Pedido p, String metodo, String recibido,
                               /** Tipo. */
                               String tipo, String documento, String cliente) throws ServletException, IOException {
        if (documento.isEmpty() && cliente.isEmpty() && p.getClienteId() != null) {
            Cliente c = new ClienteDAO().porId(p.getClienteId());
            if (c != null) { documento = c.getDocumento(); cliente = c.getNombre(); if (documento.length() == 11) tipo = "factura"; }
        }
        req.setAttribute("pedido", p);
        req.setAttribute("detalles", pedidos.detalles(p.getId()));
        req.setAttribute("metodo", metodo);
        req.setAttribute("recibido", recibido);
        req.setAttribute("tipo", tipo);
        req.setAttribute("documento", documento);
        req.setAttribute("clienteTxt", cliente);
        ver(req, res, "pagos/cobrar");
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
        int pedidoId = i(req, "pedido");
        if (!esCajero(req)) { aviso(req, "error", "Solo el cajero cobra las cuentas."); ir(req, res, "/pagos"); return; }
        String metodo = s(req, "metodo"), tipo = s(req, "tipo"), documento = s(req, "documento"), cliente = s(req, "cliente");
        try {
            if (accion(req).equals("rechazar")) {
                dao.registrarRechazo(pedidoId, metodo, usuario(req).getId());
                aviso(req, "error", "Pago rechazado registrado. El pedido sigue abierto: prueba con otro método.");
                ir(req, res, "/pagos?accion=cobrar&pedido=" + pedidoId);
                return;
            }
            if (cliente.isEmpty() && !documento.isEmpty()) {
                Cliente c = new ClienteDAO().porDocumento(documento);
                if (c != null) cliente = c.getNombre();
            }
            BigDecimal recibido = dec(req, "recibido");
            int comp = dao.cobrar(pedidoId, metodo, recibido, tipo, documento, cliente, usuario(req).getId());
            aviso(req, "ok", "Pago registrado y comprobante emitido.");
            ir(req, res, "/pagos?accion=comprobante&id=" + comp);
        } catch (AppException e) {
            avisoAhora(req, "error", e.getMessage());
            Pedido p = pedidos.porId(pedidoId);
            if (p == null || !p.getEstado().equals("abierto")) { aviso(req, "error", e.getMessage()); ir(req, res, "/pagos"); return; }
            pantallaCobro(req, res, p, metodo, s(req, "recibido"), tipo, documento, cliente);
        }
    }

    /**
     * true si el usuario es cajero: es el único que cobra, así todo lo cobrado entra a su cierre de caja.
     *
     * @param req solicitud HTTP
     * @return true si el rol es Cajero
     */
    private boolean esCajero(HttpServletRequest req) { return "Cajero".equals(usuario(req).getRolNombre()); }
}
