package qollana.dao;

import java.util.List;
import qollana.model.Proveedor;
import qollana.util.AppException;
import qollana.util.Jdbc;

/** CUS-16 Registro de proveedores. */
public class ProveedorDAO {
    private static final String BASE = "SELECT id,ruc,razon_social,telefono,direccion,activo FROM proveedores ";

    public List<Proveedor> listar(String buscar, boolean soloActivos) {
        String like = "%" + buscar + "%";
        return Jdbc.lista(Proveedor.class, BASE + "WHERE (razon_social LIKE ? OR ruc LIKE ?) AND (?=0 OR activo=1) ORDER BY razon_social",
                like, like, soloActivos ? 1 : 0);
    }

    public Proveedor porId(int id) { return Jdbc.uno(Proveedor.class, BASE + "WHERE id=?", id); }

    public void guardar(Proveedor p) {
        if (!p.getRuc().matches("(10|20)\\d{9}")) throw new AppException("El RUC debe tener 11 dígitos y empezar con 10 o 20.");
        if (p.getRazonSocial().length() < 3) throw new AppException("Escribe la razón social o nombre del proveedor.");
        if (!p.getTelefono().isEmpty() && !p.getTelefono().matches("\\d{6,15}")) throw new AppException("El teléfono debe tener solo números (6 a 15).");
        if (Jdbc.cuenta("SELECT COUNT(*) FROM proveedores WHERE ruc=? AND id<>?", p.getRuc(), p.getId()) > 0)
            throw new AppException("Ya hay un proveedor con ese RUC.");
        if (p.getId() == 0) Jdbc.inserta("INSERT INTO proveedores (ruc,razon_social,telefono,direccion,activo) VALUES (?,?,?,?,?)",
                p.getRuc(), p.getRazonSocial(), UsuarioDAO.vacioNulo(p.getTelefono()), UsuarioDAO.vacioNulo(p.getDireccion()), p.isActivo());
        else Jdbc.actualiza("UPDATE proveedores SET ruc=?,razon_social=?,telefono=?,direccion=?,activo=? WHERE id=?",
                p.getRuc(), p.getRazonSocial(), UsuarioDAO.vacioNulo(p.getTelefono()), UsuarioDAO.vacioNulo(p.getDireccion()), p.isActivo(), p.getId());
    }

    public void eliminar(int id) { Jdbc.actualiza("DELETE FROM proveedores WHERE id=?", id); }
}
