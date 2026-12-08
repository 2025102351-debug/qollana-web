package qollana.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.CatalogoDAO;
import qollana.dao.ClienteDAO;
import qollana.dao.MesaDAO;
import qollana.dao.PedidoDAO;
import qollana.dao.ReservaDAO;
import qollana.dao.ProductoDAO;
import qollana.dao.PromocionDAO;
import qollana.model.Mesa;
import qollana.model.Pedido;
import qollana.model.Reserva;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-06 Registro de pedidos y CUS-08 Envío de pedidos.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/venta")
public class VentaServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public VentaServlet() {}

    /** Acceso a los pedidos. */
    private final PedidoDAO pedidos = new PedidoDAO();
    /** Acceso a las mesas. */
    private final MesaDAO mesas = new MesaDAO();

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
        int mesaId = i(req, "mesa");
        if (mesaId == 0) {
            java.util.List<qollana.model.Mesa> lista = mesas.listar();
            req.setAttribute("mesas", lista);
            req.setAttribute("plano", qollana.util.Plano.svg(lista, false, req.getContextPath() + "/venta?mesa="));
            ver(req, res, "venta/elegir");
            return;
        }
        Mesa m = mesas.porId(mesaId);
        if (m == null) throw new AppException("Esa mesa no existe.");
        Pedido p = pedidos.abiertoDeMesa(mesaId);
        req.setAttribute("m", m);
        req.setAttribute("pedido", p);
        if (p == null && m.getEstado().equals("reservada")) req.setAttribute("reservaHoy", new ReservaDAO().deHoyDeMesa(mesaId));
        if (p != null) req.setAttribute("detalles", pedidos.detalles(p.getId()));
        req.setAttribute("categorias", new CatalogoDAO().categorias());
        req.setAttribute("productos", new ProductoDAO().carta());
        req.setAttribute("promos", new PromocionDAO().vigentes());
        req.setAttribute("clientes", new ClienteDAO().listar(""));
        int cli = i(req, "cliente");
        req.setAttribute("clienteSel", cli != 0 ? cli : (p != null && p.getClienteId() != null ? p.getClienteId() : 0));
        ver(req, res, "venta/pedido");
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
        int mesaId = i(req, "mesa");
        String destino = "/venta?mesa=" + mesaId;
        try {
            switch (accion(req)) {
                case "agregar": {
                    int cantidad = i(req, "cantidad") == 0 ? 1 : i(req, "cantidad");
                    Jdbc.transaccion(() -> {
                        Pedido p = pedidos.abiertoDeMesa(mesaId);
                        int pedidoId;
                        if (p == null) {
                            Mesa m = mesas.porId(mesaId);
                            if (m == null) throw new AppException("Esa mesa no existe.");
                            if (m.getEstado().equals("reservada"))
                                throw new AppException("La mesa está reservada. Si el cliente de la reserva llegó (antes o después de su hora), pulsa «El cliente llegó»; si es otra persona, libera la mesa en el Mapa de salón.");
                            int cli = i(req, "cliente");
                            pedidoId = pedidos.abrir(mesaId, usuario(req).getId(), cli == 0 ? null : cli);
                        } else pedidoId = p.getId();
                        pedidos.agregar(pedidoId, i(req, "productoId"), cantidad, s(req, "nota"));
                        return null;
                    });
                    break;
                }
                case "llego": {     // CUS-04: el cliente de la reserva llegó, a cualquier hora del día
                    ReservaDAO reservas = new ReservaDAO();
                    Reserva r = reservas.deHoyDeMesa(mesaId);
                    if (r == null) throw new AppException("Esta mesa no tiene una reserva vigente para hoy.");
                    reservas.cambiarEstado(r.getId(), "atendida");
                    aviso(req, "ok", "Reserva de " + r.getClienteNombre() + " atendida. Ya puedes tomar su pedido.");
                    destino += "&cliente=" + r.getClienteId();
                    break;
                }
                case "delta": pedidos.cambiarCantidad(i(req, "detalle"), i(req, "delta")); break;
                case "quitar": pedidos.quitar(i(req, "detalle")); break;
                case "enviar": {
                    int n = pedidos.enviar(i(req, "pedido"));
                    aviso(req, "ok", n + (n == 1 ? " producto enviado" : " productos enviados") + " a cocina/barra.");
                    break;
                }
                case "cliente": {
                    int cli = i(req, "clienteId");
                    pedidos.asignarCliente(i(req, "pedido"), cli == 0 ? null : cli);
                    break;
                }
                case "promo": pedidos.aplicarPromocion(i(req, "pedido"), i(req, "promocionId")); break;
                case "anular":
                    pedidos.anular(i(req, "pedido"));
                    aviso(req, "ok", "Pedido anulado. La mesa quedó libre.");
                    destino = "/venta";
                    break;
                default: throw new AppException("Acción no reconocida.");
            }
        } catch (AppException e) {
            aviso(req, "error", e.getMessage());
        }
        ir(req, res, destino);
    }
}
