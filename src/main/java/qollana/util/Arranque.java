package qollana.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Al encender la app: si la base de datos no existe la crea con todos los datos de ejemplo,
 * y deja las contraseñas de prueba con hash seguro. Así no hace falta importar nada a mano.
 */
@WebListener
public class Arranque implements ServletContextListener {
    private static final Map<String, String> CLAVES_INICIALES = Map.of(
        "admin", "admin123", "mquispe", "123456", "jramirez", "123456",
        "ecorimanya", "123456", "lhuaman", "123456", "rmeza", "123456");

    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            if (!existeBase()) instalar();
            actualizarMesas();
            for (var c : CLAVES_INICIALES.entrySet())
                Jdbc.actualiza("UPDATE usuarios SET clave=? WHERE usuario=? AND clave='PENDIENTE'", Seguridad.hash(c.getValue()), c.getKey());
            e.getServletContext().removeAttribute("errorBD");
        } catch (Exception ex) {
            e.getServletContext().log("No se pudo preparar la base de datos", ex);
            e.getServletContext().setAttribute("errorBD", ex.getMessage());
        }
    }

    private boolean existeBase() throws Exception {
        String nombre = Config.get("db.name", "qollana_db");
        try (Connection cx = Jdbc.abrir(false); ResultSet rs = cx.getMetaData().getCatalogs()) {
            while (rs.next()) if (rs.getString(1).equalsIgnoreCase(nombre)) return true;
        }
        return false;
    }

    /**
     * Bases creadas con la versión anterior: agrega las columnas del croquis a la tabla mesas
     * y ubica las 17 mesas de ejemplo. Así no hace falta borrar la base para ver el nuevo mapa.
     */
    private void actualizarMesas() {
        long tiene = Jdbc.cuenta("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() "
            + "AND table_name='mesas' AND column_name='etiqueta'");
        if (tiene > 0) return;
        Jdbc.actualiza("ALTER TABLE mesas ADD COLUMN etiqueta VARCHAR(4) NULL UNIQUE, ADD COLUMN pos_x INT NULL, "
            + "ADD COLUMN pos_y INT NULL, ADD COLUMN ancho INT NULL, ADD COLUMN alto INT NULL");
        for (Object[] f : Plano.CROQUIS)
            Jdbc.actualiza("UPDATE mesas SET capacidad=?, etiqueta=?, pos_x=?, pos_y=?, ancho=?, alto=? WHERE numero=?",
                f[1], f[2], f[3], f[4], f[5], f[6], f[0]);
    }

    private void instalar() throws Exception {
        String sql;
        try (InputStream in = Arranque.class.getResourceAsStream("/qollana_db.sql")) {
            if (in == null) throw new IOException("Falta qollana_db.sql dentro de la aplicación.");
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        sql = sql.replace("qollana_db", Config.get("db.name", "qollana_db")).replaceAll("--[^\\n]*", "");
        try (Connection cx = Jdbc.abrir(false); Statement st = cx.createStatement()) {
            for (String s : sql.split(";")) if (!s.trim().isEmpty()) st.execute(s.trim());
        }
    }
}
