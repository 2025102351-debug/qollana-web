package qollana.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Catálogo de módulos de la app: clave en la BD, ruta (URL) y textos del menú.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public final class Modulos {
    /**
     * Datos de un módulo para el menú y la pantalla de inicio.
     *
     * @author José Ricardo Mandujano Calderón
     * @author Joel Hugo León Huaman
     * @author Alejandra Cortez Sandoval
     * @version 3.2
     */
    public static final class Info {
        /** Clave del módulo en la base de datos. */
        private final String clave, ruta, titulo, corto, texto;
        /** Si va en el menú principal. */
        private final boolean principal;
        /**
         * Crea el objeto con sus datos.
         *
         * @param clave clave
         * @param ruta dirección dentro de la aplicación (por ejemplo /pagos)
         * @param titulo título
         * @param corto nombre corto para el menú
         * @param texto texto
         * @param principal true si va en el menú principal
         */
        Info(String clave, String ruta, String titulo, String corto, String texto, boolean principal) {
            this.clave = clave; this.ruta = ruta; this.titulo = titulo; this.corto = corto; this.texto = texto; this.principal = principal;
        }
        /**
         * Devuelve: clave del módulo en la base de datos.
         *
         * @return clave del módulo en la base de datos
         */
        public String getClave() { return clave; }
        /**
         * Devuelve: dirección (URL) del módulo.
         *
         * @return dirección (URL) del módulo
         */
        public String getRuta() { return ruta; }
        /**
         * Devuelve: título.
         *
         * @return título
         */
        public String getTitulo() { return titulo; }
        /**
         * Devuelve: nombre corto para el menú.
         *
         * @return nombre corto para el menú
         */
        public String getCorto() { return corto; }
        /**
         * Devuelve: descripción para la pantalla de inicio.
         *
         * @return descripción para la pantalla de inicio
         */
        public String getTexto() { return texto; }
        /**
         * Devuelve: si va en el menú principal.
         *
         * @return si va en el menú principal
         */
        public boolean isPrincipal() { return principal; }
    }

    /** Todos los módulos, en el orden del menú. */
    public static final List<Info> TODOS = Collections.unmodifiableList(List.of(
        new Info("VENTA", "/venta", "Registro de venta", "Venta", "Toma pedidos por mesa y envíalos a cocina o barra.", true),
        new Info("PAGOS", "/pagos", "Pagos y comprobantes", "Pagos", "Cobra en efectivo, tarjeta o Yape/Plin y emite el comprobante.", true),
        new Info("MAPA", "/mesas", "Mapa de salón", "Mesas", "Mira qué mesas están libres, ocupadas o reservadas.", true),
        new Info("COMANDAS", "/comandas", "Comandas", "Comandas", "Sigue cada plato: nuevo, en preparación, listo, entregado.", true),
        new Info("STOCK", "/stock", "Gestión de stock", "Stock", "Controla insumos y recibe alertas de stock mínimo.", true),
        new Info("REPORTES", "/reportes", "Reportería", "Reportes", "Ventas, platos más pedidos y revisión de cierres de caja.", true),
        new Info("PERFILES", "/perfiles", "Perfiles", "Perfiles", "Crea usuarios y decide qué módulos usa cada uno.", true),
        new Info("RESERVAS", "/reservas", "Reservas", "Reservas", "Registra y confirma reservas de mesas.", false),
        new Info("CLIENTES", "/clientes", "Clientes", "Clientes", "Guarda los datos de tus clientes.", false),
        new Info("PRODUCTOS", "/productos", "Productos y carta", "Productos", "Administra platos, bebidas, categorías y precios.", false),
        new Info("PROVEEDORES", "/proveedores", "Proveedores", "Proveedores", "Datos de quienes te abastecen.", false),
        new Info("COMPRAS", "/compras", "Compras", "Compras", "Registra compras y suma el stock automáticamente.", false),
        new Info("CIERRE", "/cierre", "Cierre de caja", "Cierre", "Cuadra lo cobrado al final del turno.", false),
        new Info("ASISTENCIA", "/asistencia", "Asistencia", "Asistencia", "Marca tu ingreso y salida del trabajo.", false),
        new Info("PROMOCIONES", "/promociones", "Promociones", "Promos", "Crea promociones y compártelas en redes sociales.", false),
        new Info("SCRUM", "/scrum", "Daily Scrum", "Scrum", "Reunión diaria del equipo: ayer, hoy e impedimentos.", false),
        new Info("RESPALDO", "/respaldo", "Respaldo de datos", "Respaldo", "Descarga una copia completa de la información.", false)
    ));

    /**
     * Módulos que solo pueden usar ciertos roles, aunque se marquen en Perfiles.
     * Registro de venta (tomar pedidos de mesa): solo el mozo; el administrador supervisa y la cajera cobra.
     * Reservas: administrador, mozo y cajero. Cierre de caja: el cajero cierra y el administrador revisa.
     * Productos y carta: solo el administrador (el almacén maneja insumos, no la carta).
     */
    private static final Map<String, Set<String>> SOLO_ROLES = Map.of(
        "VENTA", Set.of("Mozo"),
        "RESERVAS", Set.of("Administrador", "Mozo", "Cajero"),
        "CIERRE", Set.of("Administrador", "Cajero"),
        "PRODUCTOS", Set.of("Administrador"));

    /**
     * Crea el objeto.
     */
    private Modulos() {}

    /**
     * true si el rol puede usar el módulo (los módulos sin restricción los puede usar cualquier rol).
     *
     * @param clave clave
     * @param rol nombre del rol
     * @return true si el rol puede usar el módulo
     */
    public static boolean permitidoParaRol(String clave, String rol) {
        Set<String> roles = SOLO_ROLES.get(clave);
        return roles == null || (rol != null && roles.contains(rol));
    }

    /**
     * Texto con los roles permitidos para un módulo restringido, o cadena vacía si no tiene restricción.
     *
     * @param clave clave
     * @return los roles, o cadena vacía si el módulo no tiene restricción
     */
    public static String rolesPermitidos(String clave) {
        Set<String> roles = SOLO_ROLES.get(clave);
        return roles == null ? "" : String.join(" y ", new java.util.TreeSet<>(roles));
    }

    /**
     * Clave del módulo al que pertenece una dirección.
     *
     * @param ruta dirección dentro de la aplicación (por ejemplo /pagos)
     * @return la clave, o null si la dirección no es de un módulo
     */
    public static String claveDeRuta(String ruta) {
        for (Info i : TODOS) if (i.ruta.equals(ruta)) return i.clave;
        return null;
    }

    /**
     * Datos de menú de los módulos indicados, en el orden del catálogo.
     *
     * @param claves claves de módulos
     * @return la lista de módulos
     */
    public static List<Info> de(List<String> claves) {
        List<Info> r = new ArrayList<>();
        for (Info i : TODOS) if (claves.contains(i.clave)) r.add(i);
        return r;
    }
}
