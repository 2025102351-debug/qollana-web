package qollana.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/** Lee db.properties. Se puede sobreescribir con -Dqollana.db.host=... o variables QOLLANA_DB_HOST. */
public final class Config {
    private static final Properties P = new Properties();
    static {
        try (InputStream in = Config.class.getResourceAsStream("/db.properties")) {
            if (in != null) P.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) { /* se usan los valores por defecto */ }
    }
    private Config() {}

    public static String get(String clave, String defecto) {
        String v = System.getProperty("qollana." + clave);
        if (v == null) v = System.getenv("QOLLANA_" + clave.toUpperCase().replace('.', '_'));
        if (v == null) v = P.getProperty(clave);
        return v == null ? defecto : v.trim();
    }
}
