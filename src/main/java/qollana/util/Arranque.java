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
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
@WebListener
public class Arranque implements ServletContextListener {
    /** Crea el componente; lo instancia el servidor Tomcat. */
    public Arranque() {}

    /** Contraseñas de prueba de los usuarios de ejemplo; se guardan con hash al instalar. */
    private static final Map<String, String> CLAVES_INICIALES = Map.of(
        "admin", "admin123", "mquispe", "123456", "jramirez", "123456",
        "ecorimanya", "123456", "lhuaman", "123456", "rmeza", "123456");

    /**
     * Al encender la app: crea la base si no existe, la actualiza a la versión actual y asigna las
     * contraseñas iniciales.
     *
     * @param e evento del contenedor
     */
    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            if (!existeBase()) instalar();
            actualizarMesas();
            ajustarPermisos();
            stockPorArea();
            for (var c : CLAVES_INICIALES.entrySet())
                Jdbc.actualiza("UPDATE usuarios SET clave=? WHERE usuario=? AND clave='PENDIENTE'", Seguridad.hash(c.getValue()), c.getKey());
            e.getServletContext().removeAttribute("errorBD");
        } catch (Exception ex) {
            e.getServletContext().log("No se pudo preparar la base de datos", ex);
            e.getServletContext().setAttribute("errorBD", ex.getMessage());
        }
    }

    /**
     * Indica si la base de datos ya existe en el servidor MySQL.
     *
     * @return true si la base existe
     * @throws Exception si falla la operación
     */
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

    /**
     * Versión 3.2: Registro de venta solo para el mozo, Reservas para administrador, mozo y cajero,
     * Cierre de caja solo para administrador y cajero y Productos y carta solo para el administrador
     * (al cajero se le dan el Mapa de salón y Reservas).
     * Quita esos módulos a los usuarios de otros roles (por si se les asignaron antes).
     */
    private void ajustarPermisos() {
        Jdbc.actualiza("DELETE um FROM usuario_modulo um JOIN usuarios u ON u.id=um.usuario_id JOIN roles r ON r.id=u.rol_id "
            + "JOIN modulos m ON m.id=um.modulo_id WHERE (m.clave='RESERVAS' AND r.nombre NOT IN ('Administrador','Mozo','Cajero')) "
            + "OR (m.clave='CIERRE' AND r.nombre NOT IN ('Administrador','Cajero')) "
            + "OR (m.clave='PRODUCTOS' AND r.nombre<>'Administrador') "
            + "OR (m.clave='VENTA' AND r.nombre<>'Mozo')");
        // el cajero no toma pedidos, pero ve el mapa de mesas para saber qué cobrar y registra reservas
        Jdbc.actualiza("INSERT IGNORE INTO usuario_modulo (usuario_id,modulo_id) SELECT u.id,m.id FROM usuarios u "
            + "JOIN roles r ON r.id=u.rol_id JOIN modulos m ON m.clave IN ('MAPA','RESERVAS') WHERE r.nombre='Cajero'");
    }

    /**
     * Versión 3.2: cada área (cocina, bar y general) tiene su propio stock.
     * Si la tabla insumos no tiene la columna area, la agrega, pasa al bar los licores y bebidas,
     * y cambia el nombre único por nombre + área (así puede haber «Limón» en cocina y en bar).
     */
    private void stockPorArea() {
        if (Jdbc.cuenta("SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='insumos' AND COLUMN_NAME='area'") > 0) return;
        Jdbc.actualiza("ALTER TABLE insumos ADD area ENUM('cocina','bar','general') NOT NULL DEFAULT 'cocina' AFTER categoria");
        Jdbc.actualiza("UPDATE insumos SET area='bar' WHERE categoria IN ('Bebidas','Licores','Bar','Hierbas') OR nombre LIKE '%pisco%' OR nombre LIKE '%ron %' OR nombre LIKE '%cerveza%'");
        try { Jdbc.actualiza("ALTER TABLE insumos DROP INDEX nombre"); } catch (RuntimeException e) { /* el índice ya no existía */ }
        Jdbc.actualiza("ALTER TABLE insumos ADD UNIQUE KEY uk_insumo_area (nombre, area)");
    }

    /**
     * Ejecuta el script qollana_db.sql incluido en la app para crear la base con sus datos de ejemplo.
     *
     * @throws Exception si falla la operación
     */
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
