package qollana.util;

import java.util.List;
import qollana.model.Mesa;

/**
 * Dibuja el croquis del local (SVG) con las mesas en su posición.
 * Las paredes y áreas fijas (cocina, baños, escenario, barra, balcón) salen del croquis del restobar;
 * las mesas se leen de la base de datos (pos_x, pos_y, ancho, alto), así que el administrador puede moverlas.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public final class Plano {
    /**
     * Crea el objeto.
     */
    private Plano() {}

    /** Posiciones del croquis para las 17 mesas de ejemplo: numero, capacidad, etiqueta, x, y, ancho, alto. */
    public static final Object[][] CROQUIS = {
        {1, 6, "1", 20, 567, 78, 32}, {2, 4, "2", 25, 500, 66, 30}, {3, 4, "3", 25, 430, 66, 30},
        {4, 4, "4", 25, 345, 66, 28}, {5, 4, "5", 25, 270, 66, 30}, {6, 4, "6", 196, 495, 70, 30},
        {7, 4, "7", 192, 400, 72, 32}, {8, 4, "8", 192, 323, 68, 30}, {9, 2, "9", 296, 330, 70, 30},
        {10, 4, "10", 298, 267, 70, 24}, {11, 4, "11", 435, 273, 66, 28}, {12, 4, "12", 435, 185, 66, 30},
        {13, 1, "B1", 248, 206, 30, 30}, {14, 1, "B2", 294, 206, 30, 30}, {15, 1, "B3", 341, 206, 30, 30},
        {16, 2, "A1", 53, 685, 56, 34}, {17, 2, "A2", 248, 683, 58, 34}};

    /**
     * Colores de cada modo: interno (personal) o público (clientes).
     *
     * @author José Ricardo Mandujano Calderón
     * @author Joel Hugo León Huaman
     * @author Alejandra Cortez Sandoval
     * @version 3.2
     */
    private static final class Tema {
        /** Color del piso del local. */
        String fondo;
        /** Color de paredes, bordes y textos de las áreas. */
        String muro;
        /** Color de las áreas fijas (cocina y baños). */
        String area;
        /** Color del escenario y la cabina del DJ. */
        String esc;
        /** Color de las sillas. */
        String silla;
        /** Color de una mesa libre (o disponible en la página pública). */
        String libre;
        /** Color de una mesa ocupada. */
        String ocupada;
        /** Color de una mesa reservada. */
        String reservada;
        /** Color del número de la mesa. */
        String textoMesa;
        /** Color del texto «BARRA». */
        String textoBarra;
        /** Color del mostrador de la barra. */
        String barra;

        /** Crea un tema vacío; los colores se asignan en {@link Plano#tema(boolean)}. */
        Tema() {}
    }

    /**
     * Colores del plano: interno (personal) o público (clientes: fondo negro y dorado).
     *
     * @param publico true = página para clientes; false = personal
     * @return los colores
     */
    private static Tema tema(boolean publico) {
        Tema t = new Tema();
        if (publico) {
            // página para clientes: fondo negro, bordes dorados y textos blancos
            // página para clientes: plano claro (lila) que resalta sobre el fondo negro de la página
            t.fondo = "#f7f4fb"; t.muro = "#3a2a55"; t.area = "#e9e2f4"; t.esc = "#d7c3f5"; t.silla = "#cfc4e2";
            t.libre = "#3e8f63"; t.ocupada = "#9a8fb0"; t.reservada = "#9a8fb0"; t.textoMesa = "#fff"; t.textoBarra = "#fff";
            t.barra = t.muro;
        } else {
            t.fondo = "#fbfbf8"; t.muro = "#1D2A2E"; t.area = "#e4e7e1"; t.esc = "#efe3c9"; t.silla = "#c9cfc6";
            t.libre = "#2F6B4F"; t.ocupada = "#B8204F"; t.reservada = "#E2A52B"; t.textoMesa = "#fff"; t.textoBarra = "#fff";
            t.barra = t.muro;
        }
        return t;
    }

    /**
     * Dibuja el croquis del local en SVG con las mesas en su posición y el color de su estado.
     *
     * @param mesas   mesas a dibujar (las que no tienen posición se omiten)
     * @param publico true = página para clientes (sin enlaces internos, ocupada y reservada se ven igual)
     * @param enlace  prefijo del enlace de cada mesa (p. ej. "/qollana/mesas?accion=ver&amp;id="); null = sin enlace
     * @return el código SVG
     */
    public static String svg(List<Mesa> mesas, boolean publico, String enlace) {
        Tema t = tema(publico);
        StringBuilder s = new StringBuilder(9000);
        s.append("<svg class=\"plano-svg\" viewBox=\"10 -10 510 805\" role=\"img\" aria-label=\"Croquis del local con las mesas\" ")
         .append("font-family=\"system-ui,Segoe UI,Roboto,sans-serif\">");
        // paredes del local
        s.append("<polygon points=\"20,137 225,137 225,0 505,0 505,425 405,425 405,360 272,360 272,625 345,625 345,785 20,785\" fill=\"")
         .append(t.fondo).append("\" stroke=\"").append(t.muro).append("\" stroke-width=\"5\" stroke-linejoin=\"round\"/>");
        area(s, t, 225, 0, 180, 135, "COCINA", t.area, 16);
        area(s, t, 405, 0, 100, 135, "SS.HH. H", t.area, 13);
        area(s, t, 405, 360, 100, 65, "SS.HH. M", t.area, 13);
        area(s, t, 20, 137, 135, 88, "ESCENARIO", t.esc, 15);
        area(s, t, 155, 137, 70, 66, "DJ", t.esc, 15);
        s.append("<rect x=\"230\" y=\"168\" width=\"150\" height=\"26\" rx=\"4\" fill=\"").append(t.barra).append("\"/>")
         .append("<text x=\"305\" y=\"186\" text-anchor=\"middle\" font-size=\"12\" font-weight=\"700\" fill=\"").append(t.textoBarra).append("\">BARRA</text>");
        s.append("<line x1=\"20\" y1=\"630\" x2=\"272\" y2=\"630\" stroke=\"").append(t.muro).append("\" stroke-width=\"2\" stroke-dasharray=\"7 6\"/>")
         .append("<text x=\"182\" y=\"658\" text-anchor=\"middle\" font-size=\"16\" font-weight=\"700\" fill=\"").append(t.muro).append("\" opacity=\".7\">BALCÓN</text>");
        // ingreso: puerta doble (dos hojas juntas) en la pared del salón
        s.append("<line x1=\"272\" y1=\"545\" x2=\"272\" y2=\"615\" stroke=\"").append(t.fondo).append("\" stroke-width=\"7\"/>")
         .append("<path d=\"M272 545 h35 M307 545 A35 35 0 0 1 272 580 M272 615 h35 M307 615 A35 35 0 0 0 272 580\" fill=\"none\" stroke=\"")
         .append(t.muro).append("\" stroke-width=\"2.5\"/>")
         .append("<text x=\"313\" y=\"584\" font-size=\"12\" font-weight=\"700\" fill=\"").append(t.muro).append("\">INGRESO</text>");

        for (Mesa m : mesas) {
            if (m.getPosX() == null || m.getPosY() == null) continue;
            int x = m.getPosX(), y = m.getPosY();
            int w = m.getAncho() == null ? 66 : m.getAncho(), h = m.getAlto() == null ? 30 : m.getAlto();
            boolean taburete = "Barra".equals(m.getZona()) && m.getCapacidad() <= 1;
            if (!taburete) sillas(s, t, m, x, y, w, h);
            String color = "ocupada".equals(m.getEstado()) ? t.ocupada : "reservada".equals(m.getEstado()) ? t.reservada : t.libre;
            String nombre = esc(m.getNombre());
            String tc = t.textoMesa;   // color del texto de la mesa
            String estado = publico ? (m.isLibre() ? "disponible" : "no disponible") : m.getEstado();
            s.append("<g class=\"pm ").append(publico ? (m.isLibre() ? "libre" : "nodisp") : m.getEstado())
             .append("\" data-mesa=\"").append(nombre).append("\" data-cap=\"").append(m.getCapacidad()).append("\">");
            if (enlace != null) s.append("<a href=\"").append(enlace).append(m.getId()).append("\">");
            s.append("<title>Mesa ").append(nombre).append(" · ").append(m.getCapacidad())
             .append(m.getCapacidad() == 1 ? " persona" : " personas").append(" · ").append(estado).append("</title>");
            if (taburete) {
                int cx = x + w / 2, cy = y + h / 2;
                s.append("<circle cx=\"").append(cx).append("\" cy=\"").append(cy).append("\" r=\"").append(w / 2)
                 .append("\" fill=\"").append(color).append("\"/>")
                 .append("<text x=\"").append(cx).append("\" y=\"").append(cy + 4).append("\" text-anchor=\"middle\" font-size=\"11\" font-weight=\"800\" fill=\"").append(tc).append("\">")
                 .append(nombre).append("</text>");
            } else {
                s.append("<rect x=\"").append(x).append("\" y=\"").append(y).append("\" width=\"").append(w).append("\" height=\"").append(h)
                 .append("\" rx=\"6\" fill=\"").append(color).append("\"/>")
                 .append("<text x=\"").append(x + w / 2).append("\" y=\"").append(y + h / 2 + 6).append("\" text-anchor=\"middle\" font-size=\"17\" font-weight=\"800\" fill=\"").append(tc).append("\">")
                 .append(nombre).append("</text>");
                if (publico) s.append("<text x=\"").append(x + w - 4).append("\" y=\"").append(y + 11)
                              .append("\" text-anchor=\"end\" font-size=\"9\" fill=\"").append(tc).append("\">").append(m.getCapacidad()).append("p</text>");
            }
            if (enlace != null) s.append("</a>");
            s.append("</g>");
        }
        return s.append("</svg>").toString();
    }

    /**
     * Dibuja un área fija del local (cocina, baños, escenario, DJ) con su nombre.
     *
     * @param s código SVG que se va armando
     * @param t colores del plano
     * @param x objeto
     * @param y posición Y
     * @param w ancho
     * @param h alto
     * @param txt texto
     * @param fill color de relleno
     * @param fs tamaño de letra
     */
    private static void area(StringBuilder s, Tema t, int x, int y, int w, int h, String txt, String fill, int fs) {
        s.append("<rect x=\"").append(x).append("\" y=\"").append(y).append("\" width=\"").append(w).append("\" height=\"").append(h)
         .append("\" fill=\"").append(fill).append("\" stroke=\"").append(t.muro).append("\" stroke-width=\"2\"/>")
         .append("<text x=\"").append(x + w / 2).append("\" y=\"").append(y + h / 2 + 5).append("\" text-anchor=\"middle\" font-size=\"").append(fs)
         .append("\" font-weight=\"700\" fill=\"").append(t.muro).append("\" opacity=\".75\">").append(txt).append("</text>");
    }

    /**
     * Sillas alrededor de la mesa según su capacidad: 1–2 a los costados; 3 o más arriba y abajo.
     *
     * @param s código SVG que se va armando
     * @param t colores del plano
     * @param m mesa
     * @param x objeto
     * @param y posición Y
     * @param w ancho
     * @param h alto
     */
    private static void sillas(StringBuilder s, Tema t, Mesa m, int x, int y, int w, int h) {
        int c = m.getCapacidad();
        if (c <= 2) {
            int cy = y + h / 2;
            s.append(circulo(x - 14, cy, t.silla));
            if (c == 2) s.append(circulo(x + w + 14, cy, t.silla));
            return;
        }
        int arriba = (c + 1) / 2, abajo = c / 2;
        fila(s, t, x, w, y - 17, arriba);
        fila(s, t, x, w, y + h + 5, abajo);
    }

    /**
     * Dibuja una fila de sillas arriba o abajo de una mesa.
     *
     * @param s código SVG que se va armando
     * @param t colores del plano
     * @param x objeto
     * @param w ancho
     * @param y posición Y
     * @param n nombre del parámetro
     */
    private static void fila(StringBuilder s, Tema t, int x, int w, int y, int n) {
        if (n <= 0) return;
        double paso = (double) w / n;
        for (int k = 0; k < n; k++) {
            int cx = (int) Math.round(x + paso * k + paso / 2);
            s.append("<rect x=\"").append(cx - 8).append("\" y=\"").append(y).append("\" width=\"16\" height=\"12\" rx=\"3\" fill=\"")
             .append(t.silla).append("\"/>");
        }
    }

    /**
     * Código SVG de una silla redonda.
     *
     * @param cx conexión abierta
     * @param cy centro Y
     * @param fill color de relleno
     * @return el código SVG
     */
    private static String circulo(int cx, int cy, String fill) {
        return "<circle cx=\"" + cx + "\" cy=\"" + cy + "\" r=\"9\" fill=\"" + fill + "\"/>";
    }

    /**
     * Escapa un texto para ponerlo dentro del SVG.
     *
     * @param v texto
     * @return el texto escapado
     */
    private static String esc(String v) {
        if (v == null) return "";
        return v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
