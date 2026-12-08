package qollana.dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import qollana.model.Comprobante;
import qollana.model.Pedido;
import qollana.util.AppException;
import qollana.util.Jdbc;

/**
 * CUS-12 Registro de pagos y CUS-11 Generación de comprobantes.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class PagoDAO {
    /** Crea el acceso a datos. */
    public PagoDAO() {}

    /** Tasa del IGV (18 %). */
    private static final BigDecimal IGV = new BigDecimal("1.18");
    /** Monto desde el cual la boleta exige DNI (S/ 700). */
    private static final BigDecimal TOPE_BOLETA_SIN_DNI = new BigDecimal("700");

    /**
     * Cobra el pedido y emite el comprobante (todo o nada). Devuelve el id del comprobante.
     * Los precios de la carta ya incluyen IGV: subtotal = total / 1.18.
     *
     * @param pedidoId id del pedido
     * @param metodo método de pago: efectivo, tarjeta o yape_plin
     * @param recibido monto recibido en efectivo
     * @param tipo tipo
     * @param documento DNI o RUC del cliente
     * @param cliente nombre o razón social del cliente
     * @param cajeroId id del cajero
     * @return el id del comprobante emitido
     */
    public int cobrar(int pedidoId, String metodo, BigDecimal recibido, String tipo, String documento, String cliente, int cajeroId) {
        if (!List.of("efectivo", "tarjeta", "yape_plin").contains(metodo)) throw new AppException("Elige el método de pago.");
        if (!List.of("boleta", "factura", "nota_venta").contains(tipo)) throw new AppException("Elige el tipo de comprobante.");
        documento = documento == null ? "" : documento.trim();
        cliente = cliente == null ? "" : cliente.trim();
        if (tipo.equals("factura") && !documento.matches("(10|20)\\d{9}")) throw new AppException("Para factura escribe un RUC válido de 11 dígitos (empieza con 10 o 20).");
        if (tipo.equals("factura") && cliente.length() < 3) throw new AppException("Para factura escribe la razón social.");
        if (!documento.isEmpty() && !tipo.equals("factura") && !documento.matches("\\d{8}")) throw new AppException("El DNI debe tener 8 dígitos.");
        final String doc = documento, nom = cliente;
        return Jdbc.transaccion(() -> {
            Jdbc.escalar("SELECT id FROM pedidos WHERE id=? FOR UPDATE", pedidoId);
            Pedido p = new PedidoDAO().porId(pedidoId);
            if (p == null || !p.getEstado().equals("abierto")) throw new AppException("Ese pedido ya no está abierto (¿otro cajero lo cobró?).");
            if (p.getItems() == 0) throw new AppException("El pedido no tiene productos.");
            BigDecimal total = p.getTotal();
            if (tipo.equals("boleta") && doc.isEmpty() && total.compareTo(TOPE_BOLETA_SIN_DNI) >= 0)
                throw new AppException("Para boletas desde S/ 700 el DNI del cliente es obligatorio.");
            BigDecimal rec = metodo.equals("efectivo") ? recibido : total;
            if (rec == null || rec.compareTo(total) < 0) throw new AppException("El monto recibido es menor al total (S/ " + total + ").");
            BigDecimal vuelto = rec.subtract(total);
            Jdbc.inserta("INSERT INTO pagos (pedido_id,metodo,monto,recibido,vuelto,estado,cajero_id) VALUES (?,?,?,?,?,'aprobado',?)",
                    pedidoId, metodo, total, rec, vuelto, cajeroId);
            Jdbc.actualiza("UPDATE pedidos SET estado='pagado' WHERE id=?", pedidoId);
            new MesaDAO().recalcular(p.getMesaId());
            String serie = tipo.equals("boleta") ? "B001" : tipo.equals("factura") ? "F001" : "N001";
            Object max = Jdbc.escalar("SELECT COALESCE(MAX(numero),0) FROM comprobantes WHERE tipo=? AND serie=? FOR UPDATE", tipo, serie);
            int numero = ((Number) max).intValue() + 1;
            BigDecimal subtotal = total.divide(IGV, 2, RoundingMode.HALF_UP);
            BigDecimal igv = total.subtract(subtotal);
            String nombreFinal = nom.isEmpty() ? (p.getClienteNombre() == null ? "Clientes varios" : p.getClienteNombre()) : nom;
            return Jdbc.inserta("INSERT INTO comprobantes (pedido_id,tipo,serie,numero,documento,cliente,subtotal,igv,total) VALUES (?,?,?,?,?,?,?,?,?)",
                    pedidoId, tipo, serie, numero, doc.isEmpty() ? null : doc, nombreFinal, subtotal, igv, total);
        });
    }

    /**
     * Pago rechazado (por ejemplo la tarjeta): queda registrado y el pedido sigue abierto.
     *
     * @param pedidoId id del pedido
     * @param metodo método de pago: efectivo, tarjeta o yape_plin
     * @param cajeroId id del cajero
     */
    public void registrarRechazo(int pedidoId, String metodo, int cajeroId) {
        Pedido p = new PedidoDAO().porId(pedidoId);
        if (p == null || !p.getEstado().equals("abierto")) throw new AppException("Ese pedido ya no está abierto.");
        Jdbc.inserta("INSERT INTO pagos (pedido_id,metodo,monto,recibido,vuelto,estado,cajero_id) VALUES (?,?,?,0,0,'rechazado',?)",
                pedidoId, metodo, p.getTotal(), cajeroId);
    }

    /**
     * Busca un comprobante por su id.
     *
     * @param id id del registro
     * @return el comprobante, o null si no existe
     */
    public Comprobante comprobante(int id) {
        return Jdbc.uno(Comprobante.class, COMP + "WHERE c.id=?", id);
    }

    /** Consulta base de comprobantes. */
    private static final String COMP =
        "SELECT c.id,c.pedido_id,c.tipo,c.serie,c.numero,c.documento,c.cliente,c.subtotal,c.igv,c.total,c.emitido_en,COALESCE(m.etiqueta,m.numero) AS mesa_numero "
        + "FROM comprobantes c JOIN pedidos p ON p.id=c.pedido_id JOIN mesas m ON m.id=p.mesa_id ";

    /**
     * Comprobantes emitidos que coinciden con la búsqueda, del más reciente al más antiguo.
     *
     * @param buscar texto a buscar (nombre, documento o número)
     * @return la lista de comprobantes
     */
    public List<Comprobante> recientes(String buscar) {
        String like = "%" + buscar + "%";
        return Jdbc.lista(Comprobante.class, COMP + "WHERE c.cliente LIKE ? OR c.documento LIKE ? OR CONCAT(c.serie,'-',LPAD(c.numero,8,'0')) LIKE ? "
                + "ORDER BY c.id DESC LIMIT 60", like, like, like);
    }
}
