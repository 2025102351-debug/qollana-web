package qollana.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Catálogo de módulos de la app: clave en la BD, ruta (URL) y textos del menú. */
public final class Modulos {
    public static final class Info {
        private final String clave, ruta, titulo, corto, texto;
        private final boolean principal;
        Info(String clave, String ruta, String titulo, String corto, String texto, boolean principal) {
            this.clave = clave; this.ruta = ruta; this.titulo = titulo; this.corto = corto; this.texto = texto; this.principal = principal;
        }
        public String getClave() { return clave; }
        public String getRuta() { return ruta; }
        public String getTitulo() { return titulo; }
        public String getCorto() { return corto; }
        public String getTexto() { return texto; }
        public boolean isPrincipal() { return principal; }
    }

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

    private Modulos() {}

    public static String claveDeRuta(String ruta) {
        for (Info i : TODOS) if (i.ruta.equals(ruta)) return i.clave;
        return null;
    }

    public static List<Info> de(List<String> claves) {
        List<Info> r = new ArrayList<>();
        for (Info i : TODOS) if (claves.contains(i.clave)) r.add(i);
        return r;
    }
}
