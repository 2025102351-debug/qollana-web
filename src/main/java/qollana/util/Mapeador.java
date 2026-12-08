package qollana.util;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Convierte una fila de ResultSet en un objeto del modelo.
 * La columna "rol_id" se guarda con setRolId(), "creado_en" con setCreadoEn(), etc.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
final class Mapeador {
    /** Métodos set por clase, para no buscarlos en cada fila. */
    private static final Map<Class<?>, Map<String, Method>> CACHE = new ConcurrentHashMap<>();
    /**
     * Crea el objeto.
     */
    private Mapeador() {}

    /**
     * Convierte la fila actual del resultado en un objeto, llenando sus campos por nombre de columna.
     *
     * @param <T> tipo del resultado
     * @param clase clase del objeto resultado
     * @param rs resultado de la consulta
     * @return el objeto lleno
     * @throws Exception si falla la operación
     */
    static <T> T mapear(Class<T> clase, ResultSet rs) throws Exception {
        T obj = clase.getDeclaredConstructor().newInstance();
        Map<String, Method> setters = CACHE.computeIfAbsent(clase, Mapeador::setters);
        ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            Method m = setters.get(md.getColumnLabel(i).toLowerCase().replace("_", ""));
            if (m == null) continue;
            Object v = leer(rs, i, m.getParameterTypes()[0]);
            if (v != null || !m.getParameterTypes()[0].isPrimitive()) m.invoke(obj, v);
        }
        return obj;
    }

    /**
     * Métodos set de una clase, indexados por el nombre de columna equivalente (guardados en caché).
     *
     * @param c clase del modelo
     * @return el mapa de columnas a métodos
     */
    private static Map<String, Method> setters(Class<?> c) {
        Map<String, Method> mapa = new HashMap<>();
        for (Method m : c.getMethods())
            if (m.getName().startsWith("set") && m.getParameterCount() == 1)
                mapa.put(m.getName().substring(3).toLowerCase(), m);
        return mapa;
    }

    /**
     * Lee una columna con el tipo que espera el método set.
     *
     * @param rs resultado de la consulta
     * @param i número de columna (desde 1)
     * @param t colores del plano
     * @return el valor leído
     * @throws Exception si falla la operación
     */
    private static Object leer(ResultSet rs, int i, Class<?> t) throws Exception {
        if (t == String.class) return rs.getString(i);
        if (t == int.class) return rs.getInt(i);
        if (t == Integer.class) { int v = rs.getInt(i); return rs.wasNull() ? null : v; }
        if (t == long.class) return rs.getLong(i);
        if (t == boolean.class) return rs.getBoolean(i);
        if (t == BigDecimal.class) return rs.getBigDecimal(i);
        if (t == java.sql.Date.class) return rs.getDate(i);
        if (t == Time.class) return rs.getTime(i);
        if (t == Timestamp.class) return rs.getTimestamp(i);
        if (t == double.class) return rs.getDouble(i);
        return rs.getObject(i);
    }
}
