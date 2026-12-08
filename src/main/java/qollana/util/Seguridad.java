package qollana.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Contraseñas con PBKDF2 (viene con Java, no necesita librerías) y token CSRF. */
public final class Seguridad {
    private static final int ITER = 120_000;
    private static final SecureRandom RND = new SecureRandom();
    private Seguridad() {}

    public static String hash(String clave) {
        byte[] sal = new byte[16];
        RND.nextBytes(sal);
        return "pbkdf2$" + ITER + "$" + Base64.getEncoder().encodeToString(sal) + "$"
                + Base64.getEncoder().encodeToString(derivar(clave, sal, ITER));
    }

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

    private static byte[] derivar(String clave, byte[] sal, int iter) {
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(new PBEKeySpec(clave.toCharArray(), sal, iter, 256)).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static String tokenNuevo() {
        byte[] b = new byte[24];
        RND.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}
