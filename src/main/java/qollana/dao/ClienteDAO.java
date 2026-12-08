package qollana.dao;

import java.util.List;
import qollana.model.Cliente;
import qollana.util.Jdbc;

/** CUS-05 Registro de clientes. */
public class ClienteDAO {
    private static final String BASE = "SELECT id,documento,nombre,telefono,email,creado_en FROM clientes";

    public List<Cliente> listar(String buscar) {
        String like = "%" + buscar + "%";
        return Jdbc.lista(Cliente.class, BASE + " WHERE nombre LIKE ? OR documento LIKE ? OR telefono LIKE ? ORDER BY nombre", like, like, like);
    }

    public Cliente porId(int id) { return Jdbc.uno(Cliente.class, BASE + " WHERE id=?", id); }

    public Cliente porDocumento(String doc) { return Jdbc.uno(Cliente.class, BASE + " WHERE documento=?", doc); }

    public boolean documentoRepetido(String doc, int exceptoId) {
        return Jdbc.cuenta("SELECT COUNT(*) FROM clientes WHERE documento=? AND id<>?", doc, exceptoId) > 0;
    }

    public int guardar(Cliente c) {
        if (c.getId() == 0)
            return Jdbc.inserta("INSERT INTO clientes (documento,nombre,telefono,email) VALUES (?,?,?,?)",
                    c.getDocumento(), c.getNombre(), UsuarioDAO.vacioNulo(c.getTelefono()), UsuarioDAO.vacioNulo(c.getEmail()));
        Jdbc.actualiza("UPDATE clientes SET documento=?,nombre=?,telefono=?,email=? WHERE id=?",
                c.getDocumento(), c.getNombre(), UsuarioDAO.vacioNulo(c.getTelefono()), UsuarioDAO.vacioNulo(c.getEmail()), c.getId());
        return c.getId();
    }

    public void eliminar(int id) { Jdbc.actualiza("DELETE FROM clientes WHERE id=?", id); }
}
