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
import qollana.dao.ProductoDAO;
import qollana.dao.PromocionDAO;
import qollana.model.Mesa;
import qollana.model.Pedido;
import qollana.util.AppException;
import qollana.util.Jdbc;

/** CUS-06 Registro de pedidos y CUS-08 Envío de pedidos. */
@WebServlet("/venta")
public class VentaServlet extends BaseServlet {
    private final PedidoDAO pedidos = new PedidoDAO();
    private final MesaDAO mesas = new MesaDAO();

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
        if (p != null) req.setAttribute("detalles", pedidos.detalles(p.getId()));
        req.setAttribute("categorias", new CatalogoDAO().categorias());
        req.setAttribute("productos", new ProductoDAO().carta());
        req.setAttribute("promos", new PromocionDAO().vigentes());
        req.setAttribute("clientes", new ClienteDAO().listar(""));
        int cli = i(req, "cliente");
        req.setAttribute("clienteSel", cli != 0 ? cli : (p != null && p.getClienteId() != null ? p.getClienteId() : 0));
        ver(req, res, "venta/pedido");
    }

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
                                throw new AppException("La mesa está reservada. Si el cliente llegó, usa «Atender» en Reservas; si no, libérala desde el Mapa de salón.");
                            int cli = i(req, "cliente");
                            pedidoId = pedidos.abrir(mesaId, usuario(req).getId(), cli == 0 ? null : cli);
                        } else pedidoId = p.getId();
                        pedidos.agregar(pedidoId, i(req, "productoId"), cantidad, s(req, "nota"));
                        return null;
                    });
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
