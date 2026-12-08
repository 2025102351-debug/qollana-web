package qollana.util;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Collections;
import java.util.Locale;
import javax.servlet.http.HttpServletRequest;

/**
 * Arma el link público de reservas sin que nadie tenga que buscar la IP.
 * 1) Si en db.properties se definió local.url (app publicada en internet), usa esa dirección.
 * 2) Si la página se abrió con una IP o dominio (no localhost), reutiliza esa misma dirección.
 * 3) Si se abrió con localhost, detecta la IP de la PC en la red Wi-Fi o cableada.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public final class Red {
    /**
     * Crea el objeto.
     */
    private Red() {}

    /**
     * Link de la página pública de reservas para clientes (…/ambiente).
     *
     * @param req solicitud HTTP
     * @return el link
     */
    public static String linkReservas(HttpServletRequest req) { return base(req) + "/ambiente"; }

    /**
     * Link para que el personal entre a la app desde su celular (…/login).
     *
     * @param req solicitud HTTP
     * @return el link
     */
    public static String linkPersonal(HttpServletRequest req) { return base(req) + "/login"; }

    /**
     * Dirección base de la app (http://IP:puerto/qollana) que funciona desde otros equipos de la red.
     *
     * @param req solicitud HTTP
     * @return la dirección base
     */
    public static String base(HttpServletRequest req) {
        String fija = Config.get("local.url", "");
        if (!fija.isEmpty()) return fija.replaceAll("/+$", "");
        String host = req.getServerName();
        int puerto = req.getServerPort();
        if (esLocal(host)) {
            String ip = ipLocal();
            if (ip != null) host = ip;
        }
        boolean puertoNormal = ("http".equals(req.getScheme()) && puerto == 80) || ("https".equals(req.getScheme()) && puerto == 443);
        return req.getScheme() + "://" + host + (puertoNormal ? "" : ":" + puerto) + req.getContextPath();
    }

    /**
     * true si el link armado solo funciona en esta misma PC (no se encontró red).
     *
     * @param link link
     * @return true si el link usa localhost
     */
    public static boolean soloEstaPc(String link) {
        try { return esLocal(new java.net.URL(link).getHost()); } catch (Exception e) { return true; }
    }

    /**
     * Indica si una dirección es local (localhost o 127.x).
     *
     * @param host nombre o IP del equipo
     * @return true si es local
     */
    private static boolean esLocal(String host) {
        return host == null || host.equalsIgnoreCase("localhost") || host.startsWith("127.") || host.equals("0:0:0:0:0:0:0:1") || host.equals("::1");
    }

    /**
     * IP de la PC en la red local, evitando adaptadores virtuales (VirtualBox, VMware, Hyper-V, WSL, Docker,
     * VPN).
     *
     * @return la IP, o null si no hay red
     */
    public static String ipLocal() {
        String mejor = null;
        int mejorPuntos = -1;
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                String nombre = (ni.getName() + " " + ni.getDisplayName()).toLowerCase(Locale.ROOT);
                if (nombre.matches(".*(virtual|vmware|vbox|hyper-v|vethernet|docker|wsl|tap|tun|vpn|bluetooth|loopback|zerotier|hamachi|tailscale).*")) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                    if (!(a instanceof Inet4Address) || a.isLoopbackAddress() || a.isLinkLocalAddress()) continue;
                    String ip = a.getHostAddress();
                    int puntos = 1;
                    if (a.isSiteLocalAddress()) puntos += 2;
                    if (ip.startsWith("192.168.")) puntos += 2;
                    else if (ip.startsWith("10.")) puntos += 1;
                    if (nombre.matches(".*(wi-?fi|wlan|wireless|ethernet|eth|en[0-9]|wl).*")) puntos += 2;
                    if (puntos > mejorPuntos) { mejorPuntos = puntos; mejor = ip; }
                }
            }
        } catch (Exception e) { /* sin red: se devuelve null */ }
        return mejor;
    }
}
