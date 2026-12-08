package qollana.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Lee db.properties. Se puede sobreescribir con -Dqollana.db.host=... o variables QOLLANA_DB_HOST.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public final class Config {
    /** Configuración leída de db.properties. */
    private static final Properties P = new Properties();
    static {
        try (InputStream in = Config.class.getResourceAsStream("/db.properties")) {
            if (in != null) P.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) { /* se usan los valores por defecto */ }
    }
    /**
     * Crea el objeto.
     */
    private Config() {}

    /**
     * Valor de una clave de configuración: primero propiedad del sistema, luego variable de entorno y luego
     * db.properties.
     *
     * @param clave clave
     * @param defecto defecto
     * @return el valor configurado, o el valor por defecto
     */
    public static String get(String clave, String defecto) {
        String v = System.getProperty("qollana." + clave);
        if (v == null) v = System.getenv("QOLLANA_" + clave.toUpperCase().replace('.', '_'));
        if (v == null) v = P.getProperty(clave);
        return v == null ? defecto : v.trim();
    }
}
