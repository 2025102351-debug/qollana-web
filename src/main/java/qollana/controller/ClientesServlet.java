package qollana.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.ClienteDAO;
import qollana.model.Cliente;
import qollana.util.AppException;

/**
 * CUS-05 Registro de clientes. Puede volver a Venta o Reservas después de guardar (parámetro "volver").
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/clientes")
public class ClientesServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public ClientesServlet() {}

    /** Acceso a datos del módulo. */
    private final ClienteDAO dao = new ClienteDAO();

    /**
     * Solo se aceptan retornos a Venta o Reservas (evita redirecciones a otros sitios).
     *
     * @param req solicitud HTTP
     * @return la dirección de regreso, o cadena vacía
     */
    private String volver(HttpServletRequest req) {
        String v = s(req, "volver");
        return v.matches("/(venta|reservas)(\\?[A-Za-z0-9=&_]*)?") ? v : "";
    }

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
        if (a.equals("nuevo") || a.equals("editar")) {
            Cliente c = a.equals("nuevo") ? new Cliente() : dao.porId(i(req, "id"));
            if (c == null) throw new AppException("Ese cliente no existe.");
            req.setAttribute("c", c);
            req.setAttribute("volver", volver(req));
            ver(req, res, "clientes/form");
        } else {
            req.setAttribute("clientes", dao.listar(s(req, "q")));
            req.setAttribute("q", s(req, "q"));
            ver(req, res, "clientes/lista");
        }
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
        if (accion(req).equals("eliminar")) {
            dao.eliminar(i(req, "id"));
            aviso(req, "ok", "Cliente eliminado.");
            ir(req, res, "/clientes");
            return;
        }
        Cliente c = new Cliente();
        c.setId(i(req, "id"));
        c.setDocumento(s(req, "documento"));
        c.setNombre(s(req, "nombre"));
        c.setTelefono(s(req, "telefono"));
        c.setEmail(s(req, "email"));
        try {
            if (!c.getDocumento().matches("\\d{8}|\\d{11}")) throw new AppException("El documento debe ser un DNI de 8 dígitos o un RUC de 11 dígitos.");
            if (c.getNombre().length() < 3) throw new AppException("Escribe el nombre o razón social (mínimo 3 letras).");
            if (!c.getTelefono().isEmpty() && !c.getTelefono().matches("\\d{6,15}")) throw new AppException("El teléfono debe tener solo números (6 a 15).");
            if (!c.getEmail().isEmpty() && !c.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new AppException("El correo no parece válido.");
            if (dao.esDeProveedor(c.getDocumento()))
                throw new AppException("Ese RUC es de un proveedor (quien nos vende insumos). Los proveedores se registran en el módulo Proveedores, no en Clientes.");
            if (dao.documentoRepetido(c.getDocumento(), c.getId())) throw new AppException("Ya hay un cliente registrado con ese documento.");
            int id = dao.guardar(c);
            aviso(req, "ok", "Cliente guardado.");
            String v = volver(req);
            ir(req, res, v.isEmpty() ? "/clientes" : v + (v.contains("?") ? "&" : "?") + "cliente=" + id);
        } catch (AppException e) {
            avisoAhora(req, "error", e.getMessage());
            req.setAttribute("c", c);
            req.setAttribute("volver", volver(req));
            ver(req, res, "clientes/form");
        }
    }
}
