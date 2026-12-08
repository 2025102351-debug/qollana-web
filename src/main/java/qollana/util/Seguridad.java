package qollana.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Contraseñas con PBKDF2 (viene con Java, no necesita librerías) y token CSRF.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public final class Seguridad {
    /** Iteraciones de PBKDF2 (120 000). */
    private static final int ITER = 120_000;
    /** Generador seguro de números aleatorios para sales y tokens. */
    private static final SecureRandom RND = new SecureRandom();
    /**
     * Crea el objeto.
     */
    private Seguridad() {}

    /**
     * Calcula el hash PBKDF2 de una contraseña con una sal aleatoria nueva.
     *
     * @param clave clave
     * @return el texto iteraciones:sal:hash en Base64
     */
    public static String hash(String clave) {
        byte[] sal = new byte[16];
        RND.nextBytes(sal);
        return "pbkdf2$" + ITER + "$" + Base64.getEncoder().encodeToString(sal) + "$"
                + Base64.getEncoder().encodeToString(derivar(clave, sal, ITER));
    }

    /**
     * Compara una contraseña con su hash guardado, en tiempo constante.
     *
     * @param clave clave
     * @param guardado hash guardado
     * @return true si la contraseña es correcta
     */
    public static boolean verificar(String clave, String guardado) {
        try {
            String[] p = guardado.split("\\$");
            if (p.length != 4 || !p[0].equals("pbkdf2")) return false;
            byte[] esperado = Base64.getDecoder().decode(p[3]);
            byte[] actual = derivar(clave, Base64.getDecoder().decode(p[2]), Integer.parseInt(p[1]));
            return MessageDigest.isEqual(esperado, actual);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Deriva la clave con PBKDF2-HMAC-SHA256.
     *
     * @param clave clave
     * @param sal sal
     * @param iter iteraciones
     * @return los bytes derivados
     */
    private static byte[] derivar(String clave, byte[] sal, int iter) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(clave.toCharArray(), sal, iter, 256)).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Genera un token CSRF aleatorio de 24 bytes.
     *
     * @return el token en Base64
     */
    public static String tokenNuevo() {
        byte[] b = new byte[24];
        RND.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
