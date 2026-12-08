package qollana.controller;

import java.io.IOException;
import java.math.BigDecimal;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import qollana.dao.CatalogoDAO;
import qollana.dao.ProductoDAO;
import qollana.model.Categoria;
import qollana.model.Producto;
import qollana.util.AppException;

/**
 * CUS-14 Registro de productos: carta y categorías.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebServlet("/productos")
public class ProductosServlet extends BaseServlet {
    /** Crea el controlador; lo instancia el servidor Tomcat. */
    public ProductosServlet() {}

    /** Acceso a datos del módulo. */
    private final ProductoDAO dao = new ProductoDAO();
    /** Roles, módulos y categorías. */
    private final CatalogoDAO catalogo = new CatalogoDAO();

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
        if (a.equals("nuevo")) {
            Producto p = new Producto();
            p.setDisponible(true);
            p.setActivo(true);
            p.setCategoriaId(i(req, "categoria"));
            formulario(req, res, p, "");
        } else if (a.equals("editar")) {
            Producto p = dao.porId(i(req, "id"));
            if (p == null) throw new AppException("Ese producto no existe.");
            formulario(req, res, p, p.getPrecio().toPlainString());
        } else if (a.equals("catnueva") || a.equals("cateditar")) {
            Categoria c = a.equals("catnueva") ? new Categoria() : catalogo.categoria(i(req, "id"));
            if (c == null) throw new AppException("Esa categoría no existe.");
            if (c.getDestino() == null) c.setDestino("cocina");
            req.setAttribute("c", c);
            ver(req, res, "productos/categoria");
        } else {
            req.setAttribute("productos", dao.listar(s(req, "q"), i(req, "categoria")));
            req.setAttribute("categorias", catalogo.categorias());
            req.setAttribute("q", s(req, "q"));
            req.setAttribute("categoriaSel", i(req, "categoria"));
            ver(req, res, "productos/lista");
        }
    }

    /**
     * Muestra el formulario de producto con la lista de categorías.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @param p objeto a guardar
     * @param precioTexto precio texto
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    private void formulario(HttpServletRequest req, HttpServletResponse res, Producto p, String precioTexto) throws ServletException, IOException {
        req.setAttribute("p", p);
        req.setAttribute("precioTexto", precioTexto);
        req.setAttribute("categorias", catalogo.categorias());
        ver(req, res, "productos/form");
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
        switch (a) {
            case "alternar":
                dao.alternarDisponible(i(req, "id"));
                aviso(req, "ok", "Disponibilidad actualizada.");
                ir(req, res, "/productos");
                return;
            case "eliminar":
                try { dao.eliminar(i(req, "id")); aviso(req, "ok", "Producto eliminado."); }
                catch (AppException e) { aviso(req, "error", "Ese producto ya se usó en pedidos. Desactívalo en lugar de eliminarlo."); }
                ir(req, res, "/productos");
                return;
            case "cateliminar":
                catalogo.eliminarCategoria(i(req, "id"));
                aviso(req, "ok", "Categoría eliminada.");
                ir(req, res, "/productos");
                return;
            case "catguardar":
                Categoria c = new Categoria();
                c.setId(i(req, "id"));
                c.setNombre(s(req, "nombre"));
                c.setDestino(s(req, "destino"));
                try {
                    catalogo.guardarCategoria(c.getId(), c.getNombre(), c.getDestino());
                    aviso(req, "ok", "Categoría guardada.");
                    ir(req, res, "/productos");
                } catch (AppException e) {
                    avisoAhora(req, "error", e.getMessage());
                    req.setAttribute("c", c);
                    ver(req, res, "productos/categoria");
                }
                return;
            default:
                guardar(req, res);
        }
    }

    /**
     * Lee el formulario de producto, lo valida y lo guarda.
     *
     * @param req solicitud HTTP
     * @param res respuesta HTTP
     * @throws ServletException si falla la vista
     * @throws IOException si falla la lectura o escritura de la respuesta
     */
    private void guardar(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Producto p = new Producto();
        p.setId(i(req, "id"));
        p.setCategoriaId(i(req, "categoriaId"));
        p.setNombre(s(req, "nombre"));
        BigDecimal precio = dec(req, "precio");
        p.setPrecio(precio);
        p.setDisponible(marcado(req, "disponible"));
        p.setActivo(marcado(req, "activo"));
        try {
            if (p.getNombre().length() < 3) throw new AppException("Escribe el nombre del producto (mínimo 3 letras).");
            if (p.getCategoriaId() == 0) throw new AppException("Elige una categoría.");
            if (precio == null || precio.signum() <= 0 || precio.compareTo(new BigDecimal("9999")) > 0) throw new AppException("El precio debe ser mayor que cero (por ejemplo 18.50).");
            p.setPrecio(precio.setScale(2, java.math.RoundingMode.HALF_UP));
            if (dao.nombreRepetido(p.getNombre(), p.getId())) throw new AppException("Ya existe un producto con ese nombre.");
            dao.guardar(p);
            aviso(req, "ok", "Producto guardado.");
            ir(req, res, "/productos");
        } catch (AppException e) {
            avisoAhora(req, "error", e.getMessage());
            formulario(req, res, p, s(req, "precio"));
        }
    }
}
