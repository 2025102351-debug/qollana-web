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
 */
public final class Red {
    private Red() {}

    public static String linkReservas(HttpServletRequest req) {
        String fija = Config.get("local.url", "");
        if (!fija.isEmpty()) return fija.replaceAll("/+$", "") + "/ambiente";
        String host = req.getServerName();
        int puerto = req.getServerPort();
        if (esLocal(host)) {
            String ip = ipLocal();
            if (ip != null) host = ip;
        }
        boolean puertoNormal = ("http".equals(req.getScheme()) && puerto == 80) || ("https".equals(req.getScheme()) && puerto == 443);
        return req.getScheme() + "://" + host + (puertoNormal ? "" : ":" + puerto) + req.getContextPath() + "/ambiente";
    }

    /** true si el link armado solo funciona en esta misma PC (no se encontró red). */
    public static boolean soloEstaPc(String link) {
        try { return esLocal(new java.net.URL(link).getHost()); } catch (Exception e) { return true; }
    }

    private static boolean esLocal(String host) {
        return host == null || host.equalsIgnoreCase("localhost") || host.startsWith("127.") || host.equals("0:0:0:0:0:0:0:1") || host.equals("::1");
    }

    /** IP de la PC en la red local, evitando adaptadores virtuales (VirtualBox, VMware, Hyper-V, WSL, Docker, VPN). */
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
