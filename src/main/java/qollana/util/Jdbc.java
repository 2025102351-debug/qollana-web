package qollana.util;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Acceso a MySQL con JDBC. Todos los DAO usan estos métodos.
 * Dentro de transaccion(...) todas las consultas comparten una sola conexión
 * y se confirman juntas (o se deshacen todas si algo falla).
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public final class Jdbc {
    /** Conexión de la transacción en curso de este hilo (null si no hay transacción). */
    private static final ThreadLocal<Connection> TX = new ThreadLocal<>();
    /**
     * Crea el objeto.
     */
    private Jdbc() {}

    /**
     * Trabajo que se ejecuta dentro de una transacción.
     *
     * @param <T> tipo del resultado del trabajo
     *
     * @author José Ricardo Mandujano Calderón
     * @author Joel Hugo León Huaman
     * @author Alejandra Cortez Sandoval
     * @version 3.2
     */
    @FunctionalInterface
    public interface Trabajo<T> {
        /**
         * Ejecuta el trabajo.
         *
         * @return el resultado del trabajo
         * @throws Exception si algo falla; la transacción se deshace
         */
        T ejecutar() throws Exception;
    }

    // ---------------------------------------------------------------- conexión
    /**
     * Arma la dirección JDBC de MySQL o MariaDB, con o sin el nombre de la base.
     *
     * @param conBase true para incluir el nombre de la base
     * @return la URL de conexión
     */
    public static String url(boolean conBase) {
        String motor = Config.get("db.motor", "mysql");
        String base = conBase ? Config.get("db.name", "qollana_db") : "";
        String extra = motor.equals("mariadb")
                ? "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true"
                : "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&serverTimezone=America/Lima";
        return "jdbc:" + motor + "://" + Config.get("db.host", "localhost") + ":" + Config.get("db.port", "3306")
                + "/" + base + extra;
    }

    /**
     * Abre una conexión nueva a la base de datos.
     *
     * @param conBase true para incluir el nombre de la base
     * @return la conexión abierta
     * @throws SQLException si falla la base de datos
     */
    public static Connection abrir(boolean conBase) throws SQLException {
        for (String d : new String[]{"com.mysql.cj.jdbc.Driver", "org.mariadb.jdbc.Driver"}) {
            try { Class.forName(d); } catch (ClassNotFoundException e) { /* prueba el siguiente */ }
        }
        return DriverManager.getConnection(url(conBase), Config.get("db.user", "root"), Config.get("db.pass", ""));
    }

    // ----------------------------------------------------------- transacciones
    /**
     * Ejecuta un trabajo dentro de una transacción: si algo falla, se deshace todo.
     *
     * @param <T> tipo del resultado
     * @param trabajo trabajo a ejecutar
     * @return lo que devuelve el trabajo
     */
    public static <T> T transaccion(Trabajo<T> trabajo) {
        if (TX.get() != null) {            // ya hay una transacción abierta: se une a ella
            try { return trabajo.ejecutar(); } catch (RuntimeException e) { throw e; } catch (Exception e) { throw new RuntimeException(e); }
        }
        try (Connection cx = abrir(true)) {
            cx.setAutoCommit(false);
            TX.set(cx);
            try {
                T r = trabajo.ejecutar();
                cx.commit();
                return r;
            } catch (Exception e) {
                cx.rollback();
                if (e instanceof RuntimeException) throw (RuntimeException) e;
                if (e instanceof SQLException) throw traducir((SQLException) e);
                throw new RuntimeException(e);
            } finally {
                TX.remove();
            }
        } catch (SQLException e) {
            throw traducir(e);
        }
    }

    /**
     * Operación que usa una conexión abierta.
     *
     * @param <R> tipo del resultado
     *
     * @author José Ricardo Mandujano Calderón
     * @author Joel Hugo León Huaman
     * @author Alejandra Cortez Sandoval
     * @version 3.2
     */
    @FunctionalInterface
    private interface ConCx<R> {
        /**
         * Usa la conexión.
         *
         * @param cx conexión abierta
         * @return el resultado de la operación
         * @throws Exception si falla la operación
         */
        R usar(Connection cx) throws Exception;
    }

    /**
     * Ejecuta una operación con la conexión de la transacción actual o con una conexión nueva.
     *
     * @param <R> tipo del resultado
     * @param f fecha
     * @return lo que devuelve la operación
     */
    private static <R> R conexion(ConCx<R> f) {
        Connection tx = TX.get();
        try {
            if (tx != null) return f.usar(tx);
            try (Connection cx = abrir(true)) { return f.usar(cx); }
        } catch (SQLException e) {
            throw traducir(e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Convierte un error de SQL en un mensaje claro para el usuario.
     *
     * @param e error de SQL
     * @return la excepción con el mensaje
     */
    static RuntimeException traducir(SQLException e) {
        String m = String.valueOf(e.getMessage()).toLowerCase();
        if (e instanceof SQLIntegrityConstraintViolationException || m.contains("duplicate") || m.contains("foreign key")) {
            if (m.contains("duplicate")) return new AppException("Ya existe un registro con ese mismo valor (dato repetido).");
            return new AppException("No se puede completar: el registro está relacionado con otros datos. Mejor desactívalo.");
        }
        return new RuntimeException("Error de base de datos: " + e.getMessage(), e);
    }

    /**
     * Prepara una consulta parametrizada con sus valores (evita la inyección SQL).
     *
     * @param cx conexión abierta
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @param claves claves de módulos
     * @return la consulta preparada
     * @throws SQLException si falla la base de datos
     */
    private static PreparedStatement preparar(Connection cx, String sql, Object[] p, boolean claves) throws SQLException {
        PreparedStatement ps = claves ? cx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) : cx.prepareStatement(sql);
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
        return ps;
    }

    // ----------------------------------------------------------------- consultas
    /**
     * Ejecuta una consulta y convierte cada fila en un objeto de la clase indicada.
     *
     * @param <T> tipo del resultado
     * @param clase clase del objeto resultado
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @return la lista de objetos
     */
    public static <T> List<T> lista(Class<T> clase, String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, false); ResultSet rs = ps.executeQuery()) {
                List<T> r = new ArrayList<>();
                while (rs.next()) r.add(Mapeador.mapear(clase, rs));
                return r;
            }
        });
    }

    /**
     * Ejecuta una consulta y devuelve el primer resultado como objeto.
     *
     * @param <T> tipo del resultado
     * @param clase clase del objeto resultado
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @return el objeto, o null si no hay resultados
     */
    public static <T> T uno(Class<T> clase, String sql, Object... p) {
        List<T> r = lista(clase, sql, p);
        return r.isEmpty() ? null : r.get(0);
    }

    /**
     * Filas sin clase del modelo (para reportes): cada fila es un Map columna -> valor.
     *
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @return la lista de filas
     */
    public static List<Map<String, Object>> filas(String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, false); ResultSet rs = ps.executeQuery()) {
                List<Map<String, Object>> r = new ArrayList<>();
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> f = new LinkedHashMap<>();
                    for (int i = 1; i <= md.getColumnCount(); i++) f.put(md.getColumnLabel(i), rs.getObject(i));
                    r.add(f);
                }
                return r;
            }
        });
    }

    /**
     * Ejecuta una consulta que devuelve un solo valor.
     *
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @return el valor, o null si no hay resultados
     */
    public static Object escalar(String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, false); ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getObject(1) : null;
            }
        });
    }

    /**
     * Ejecuta una consulta COUNT.
     *
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @return la cantidad
     */
    public static long cuenta(String sql, Object... p) {
        Object o = escalar(sql, p);
        return o == null ? 0 : ((Number) o).longValue();
    }

    /**
     * Ejecuta una consulta que devuelve un monto.
     *
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @return el monto, o cero si es nulo
     */
    public static BigDecimal decimal(String sql, Object... p) {
        Object o = escalar(sql, p);
        return o == null ? BigDecimal.ZERO : new BigDecimal(o.toString());
    }

    // ------------------------------------------------------------------- cambios
    /**
     * Ejecuta un INSERT, UPDATE o DELETE.
     *
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @return la cantidad de filas afectadas
     */
    public static int actualiza(String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, false)) { return ps.executeUpdate(); }
        });
    }

    /**
     * INSERT que devuelve el id generado.
     *
     * @param sql consulta SQL con signos ?
     * @param p objeto a guardar
     * @return el id del registro creado
     */
    public static int inserta(String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, true)) {
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getInt(1) : 0; }
            }
        });
    }
}
