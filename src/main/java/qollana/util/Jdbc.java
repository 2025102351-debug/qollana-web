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
 */
public final class Jdbc {
    private static final ThreadLocal<Connection> TX = new ThreadLocal<>();
    private Jdbc() {}

    @FunctionalInterface
    public interface Trabajo<T> { T ejecutar() throws Exception; }

    // ---------------------------------------------------------------- conexión
    public static String url(boolean conBase) {
        String motor = Config.get("db.motor", "mysql");
        String base = conBase ? Config.get("db.name", "qollana_db") : "";
        String extra = motor.equals("mariadb")
                ? "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useUnicode=true"
                : "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&serverTimezone=America/Lima";
        return "jdbc:" + motor + "://" + Config.get("db.host", "localhost") + ":" + Config.get("db.port", "3306")
                + "/" + base + extra;
    }

    public static Connection abrir(boolean conBase) throws SQLException {
        for (String d : new String[]{"com.mysql.cj.jdbc.Driver", "org.mariadb.jdbc.Driver"}) {
            try { Class.forName(d); } catch (ClassNotFoundException e) { /* prueba el siguiente */ }
        }
        return DriverManager.getConnection(url(conBase), Config.get("db.user", "root"), Config.get("db.pass", ""));
    }

    // ----------------------------------------------------------- transacciones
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

    @FunctionalInterface
    private interface ConCx<R> { R usar(Connection cx) throws Exception; }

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

    static RuntimeException traducir(SQLException e) {
        String m = String.valueOf(e.getMessage()).toLowerCase();
        if (e instanceof SQLIntegrityConstraintViolationException || m.contains("duplicate") || m.contains("foreign key")) {
            if (m.contains("duplicate")) return new AppException("Ya existe un registro con ese mismo valor (dato repetido).");
            return new AppException("No se puede completar: el registro está relacionado con otros datos. Mejor desactívalo.");
        }
        return new RuntimeException("Error de base de datos: " + e.getMessage(), e);
    }

    private static PreparedStatement preparar(Connection cx, String sql, Object[] p, boolean claves) throws SQLException {
        PreparedStatement ps = claves ? cx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS) : cx.prepareStatement(sql);
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
        return ps;
    }

    // ----------------------------------------------------------------- consultas
    public static <T> List<T> lista(Class<T> clase, String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, false); ResultSet rs = ps.executeQuery()) {
                List<T> r = new ArrayList<>();
                while (rs.next()) r.add(Mapeador.mapear(clase, rs));
                return r;
            }
        });
    }

    public static <T> T uno(Class<T> clase, String sql, Object... p) {
        List<T> r = lista(clase, sql, p);
        return r.isEmpty() ? null : r.get(0);
    }

    /** Filas sin clase del modelo (para reportes): cada fila es un Map columna -> valor. */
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

    public static Object escalar(String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, false); ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getObject(1) : null;
            }
        });
    }

    public static long cuenta(String sql, Object... p) {
        Object o = escalar(sql, p);
        return o == null ? 0 : ((Number) o).longValue();
    }

    public static BigDecimal decimal(String sql, Object... p) {
        Object o = escalar(sql, p);
        return o == null ? BigDecimal.ZERO : new BigDecimal(o.toString());
    }

    // ------------------------------------------------------------------- cambios
    public static int actualiza(String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, false)) { return ps.executeUpdate(); }
        });
    }

    /** INSERT que devuelve el id generado. */
    public static int inserta(String sql, Object... p) {
        return conexion(cx -> {
            try (PreparedStatement ps = preparar(cx, sql, p, true)) {
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getInt(1) : 0; }
            }
        });
    }
}
