package qollana.dao;

import java.util.List;
import qollana.model.Cliente;
import qollana.util.Jdbc;

/**
 * CUS-05 Registro de clientes.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class ClienteDAO {
    /** Crea el acceso a datos. */
    public ClienteDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE = "SELECT id,documento,nombre,telefono,email,creado_en FROM clientes";

    /**
     * Clientes cuyo nombre o documento contiene el texto buscado.
     *
     * @param buscar texto a buscar (nombre, documento o número)
     * @return la lista de clientes
     */
    public List<Cliente> listar(String buscar) {
        String like = "%" + buscar + "%";
        return Jdbc.lista(Cliente.class, BASE + " WHERE nombre LIKE ? OR documento LIKE ? OR telefono LIKE ? ORDER BY nombre", like, like, like);
    }

    /**
     * Busca un cliente por su id.
     *
     * @param id id del registro
     * @return el cliente, o null si no existe
     */
    public Cliente porId(int id) { return Jdbc.uno(Cliente.class, BASE + " WHERE id=?", id); }

    /**
     * Busca un cliente por su DNI o RUC.
     *
     * @param doc DNI o RUC
     * @return el cliente, o null si no existe
     */
    public Cliente porDocumento(String doc) { return Jdbc.uno(Cliente.class, BASE + " WHERE documento=?", doc); }

    /**
     * Indica si otro cliente ya usa ese documento.
     *
     * @param doc DNI o RUC
     * @param exceptoId excepto id
     * @return true si el documento ya está registrado
     */
    public boolean documentoRepetido(String doc, int exceptoId) {
        return Jdbc.cuenta("SELECT COUNT(*) FROM clientes WHERE documento=? AND id<>?", doc, exceptoId) > 0;
    }

    /**
     * Indica si ese documento ya está registrado como proveedor (los proveedores van en su propio módulo).
     *
     * @param doc DNI o RUC
     * @return true si es el RUC de un proveedor
     */
    public boolean esDeProveedor(String doc) {
        return Jdbc.cuenta("SELECT COUNT(*) FROM proveedores WHERE ruc=?", doc) > 0;
    }

    /**
     * Valida y guarda un cliente (DNI de 8 dígitos o RUC de 11).
     *
     * @param c cliente a guardar
     * @return el resultado
     */
    public int guardar(Cliente c) {
        if (c.getId() == 0)
            return Jdbc.inserta("INSERT INTO clientes (documento,nombre,telefono,email) VALUES (?,?,?,?)",
                    c.getDocumento(), c.getNombre(), UsuarioDAO.vacioNulo(c.getTelefono()), UsuarioDAO.vacioNulo(c.getEmail()));
        Jdbc.actualiza("UPDATE clientes SET documento=?,nombre=?,telefono=?,email=? WHERE id=?",
                c.getDocumento(), c.getNombre(), UsuarioDAO.vacioNulo(c.getTelefono()), UsuarioDAO.vacioNulo(c.getEmail()), c.getId());
        return c.getId();
    }

    /**
     * Elimina un cliente; si tiene pedidos o reservas, la base lo impide y se muestra un aviso.
     *
     * @param id id del registro
     */
    public void eliminar(int id) { Jdbc.actualiza("DELETE FROM clientes WHERE id=?", id); }
}
