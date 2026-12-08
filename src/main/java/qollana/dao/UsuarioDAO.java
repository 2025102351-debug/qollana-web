package qollana.dao;

import java.util.List;
import qollana.model.Usuario;
import qollana.util.AppException;
import qollana.util.Jdbc;
import qollana.util.Seguridad;

/**
 * Acceso a datos de usuarios (CUS-18 Registro de trabajadores) y credenciales.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class UsuarioDAO {
    /** Crea el acceso a datos. */
    public UsuarioDAO() {}

    /** Consulta base (SELECT con sus uniones) que comparten los métodos de esta clase. */
    private static final String BASE =
        "SELECT u.id,u.nombres,u.usuario,u.clave,u.dni,u.telefono,u.rol_id,u.activo,u.creado_en,r.nombre AS rol_nombre,"
        + "(SELECT GROUP_CONCAT(m.clave ORDER BY m.id) FROM usuario_modulo um JOIN modulos m ON m.id=um.modulo_id "
        + "WHERE um.usuario_id=u.id) AS claves FROM usuarios u JOIN roles r ON r.id=u.rol_id";

    /**
     * Usuarios cuyo nombre o usuario contiene el texto buscado.
     *
     * @param buscar texto a buscar (nombre, documento o número)
     * @return la lista de usuarios
     */
    public List<Usuario> listar(String buscar) {
        String like = "%" + buscar + "%";
        return Jdbc.lista(Usuario.class, BASE + " WHERE u.nombres LIKE ? OR u.usuario LIKE ? ORDER BY u.nombres", like, like);
    }

    /**
     * Busca un usuario por su id, con su rol y sus módulos.
     *
     * @param id id del registro
     * @return el usuario, o null si no existe
     */
    public Usuario porId(int id) { return Jdbc.uno(Usuario.class, BASE + " WHERE u.id=?", id); }

    /**
     * Busca un usuario por su nombre de usuario.
     *
     * @param usuario usuario
     * @return el usuario, o null si no existe
     */
    public Usuario porUsuario(String usuario) { return Jdbc.uno(Usuario.class, BASE + " WHERE u.usuario=?", usuario); }

    /**
     * CUS-01: devuelve el usuario si las credenciales son correctas y está activo.
     *
     * @param usuario usuario
     * @param clave clave
     * @return el usuario autenticado
     */
    public Usuario autenticar(String usuario, String clave) {
        Usuario u = porUsuario(usuario);
        if (u == null || !Seguridad.verificar(clave, u.getClave()))
            throw new AppException("Usuario o contraseña incorrectos.");
        if (!u.isActivo()) throw new AppException("Tu usuario está inactivo. Habla con el administrador.");
        return u;
    }

    /**
     * Indica si otro usuario ya usa ese nombre de usuario.
     *
     * @param usuario usuario
     * @param exceptoId excepto id
     * @return true si ya existe
     */
    public boolean usuarioRepetido(String usuario, int exceptoId) {
        return Jdbc.cuenta("SELECT COUNT(*) FROM usuarios WHERE usuario=? AND id<>?", usuario, exceptoId) > 0;
    }

    /**
     * Crea (id=0) o actualiza. Si clave está vacía al editar, conserva la anterior.
     *
     * @param u usuario
     * @param clavePlana clave plana
     * @param modulos modulos
     * @return el resultado
     */
    public int guardar(Usuario u, String clavePlana, int[] modulos) {
        return Jdbc.transaccion(() -> {
            int id = u.getId();
            if (id == 0) {
                id = Jdbc.inserta("INSERT INTO usuarios (nombres,usuario,clave,dni,telefono,rol_id,activo) VALUES (?,?,?,?,?,?,?)",
                        u.getNombres(), u.getUsuario(), Seguridad.hash(clavePlana), vacioNulo(u.getDni()),
                        vacioNulo(u.getTelefono()), u.getRolId(), u.isActivo());
            } else {
                Jdbc.actualiza("UPDATE usuarios SET nombres=?,usuario=?,dni=?,telefono=?,rol_id=?,activo=? WHERE id=?",
                        u.getNombres(), u.getUsuario(), vacioNulo(u.getDni()), vacioNulo(u.getTelefono()),
                        u.getRolId(), u.isActivo(), id);
                if (!clavePlana.isEmpty())
                    Jdbc.actualiza("UPDATE usuarios SET clave=? WHERE id=?", Seguridad.hash(clavePlana), id);
            }
            Jdbc.actualiza("DELETE FROM usuario_modulo WHERE usuario_id=?", id);
            for (int m : modulos) Jdbc.actualiza("INSERT INTO usuario_modulo (usuario_id,modulo_id) VALUES (?,?)", id, m);
            return id;
        });
    }

    /**
     * Elimina un usuario; si tiene historial (pedidos, pagos), la base lo impide y se muestra un aviso para
     * desactivarlo.
     *
     * @param id id del registro
     */
    public void eliminar(int id) { Jdbc.actualiza("DELETE FROM usuarios WHERE id=?", id); }

    /**
     * Cambia la contraseña del usuario (se guarda con PBKDF2).
     *
     * @param id id del registro
     * @param nueva contraseña nueva
     */
    public void cambiarClave(int id, String nueva) {
        Jdbc.actualiza("UPDATE usuarios SET clave=? WHERE id=?", Seguridad.hash(nueva), id);
    }

    /**
     * Convierte un texto vacío en null para guardarlo en la base.
     *
     * @param s código SVG que se va armando
     * @return el texto, o null si estaba vacío
     */
    static String vacioNulo(String s) { return s == null || s.isEmpty() ? null : s; }
}
