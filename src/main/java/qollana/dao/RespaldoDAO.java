package qollana.dao;

import java.io.IOException;
import java.io.Writer;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import qollana.util.Jdbc;

/**
 * CUS-20 Almacenamiento de información: genera un respaldo completo en formato .sql.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class RespaldoDAO {
    /** Crea el acceso a datos. */
    public RespaldoDAO() {}

    /**
     * Nombres de las tablas de la base de datos.
     *
     * @return la lista de tablas
     */
    public List<String> tablas() {
        List<String> t = new ArrayList<>();
        for (var f : Jdbc.filas("SHOW TABLES")) t.add(String.valueOf(f.values().iterator().next()));
        return t;
    }

    /**
     * Cantidad total de registros de todas las tablas.
     *
     * @return la cantidad de registros
     */
    public long totalRegistros() {
        long n = 0;
        for (String t : tablas()) n += Jdbc.cuenta("SELECT COUNT(*) FROM `" + t + "`");
        return n;
    }

    /**
     * Escribe el respaldo completo de la base (estructura y datos) en formato SQL.
     *
     * @param w ancho
     * @throws IOException si falla la lectura o escritura de la respuesta
     * @throws SQLException si falla la base de datos
     */
    public void volcar(Writer w) throws IOException, SQLException {
        try (Connection cx = Jdbc.abrir(true); Statement st = cx.createStatement()) {
            w.write("-- Respaldo de qollana_db generado por la app\nSET NAMES utf8mb4;\nSET FOREIGN_KEY_CHECKS=0;\n\n");
            for (String t : tablas()) {
                try (ResultSet rs = st.executeQuery("SHOW CREATE TABLE `" + t + "`")) {
                    rs.next();
                    w.write("DROP TABLE IF EXISTS `" + t + "`;\n" + rs.getString(2) + ";\n\n");
                }
                try (Statement st2 = cx.createStatement(); ResultSet rs = st2.executeQuery("SELECT * FROM `" + t + "`")) {
                    ResultSetMetaData md = rs.getMetaData();
                    while (rs.next()) {
                        StringBuilder sb = new StringBuilder("INSERT INTO `" + t + "` VALUES (");
                        for (int i = 1; i <= md.getColumnCount(); i++) {
                            Object v = rs.getObject(i);
                            if (i > 1) sb.append(',');
                            if (v == null) sb.append("NULL");
                            else if (v instanceof Number || v instanceof Boolean) sb.append(v instanceof Boolean ? ((Boolean) v ? 1 : 0) : v);
                            else sb.append('\'').append(v.toString().replace("\\", "\\\\").replace("'", "''").replace("\n", "\\n").replace("\r", "")).append('\'');
                        }
                        w.write(sb.append(");\n").toString());
                    }
                }
                w.write("\n");
            }
            w.write("SET FOREIGN_KEY_CHECKS=1;\n");
        }
    }
}
