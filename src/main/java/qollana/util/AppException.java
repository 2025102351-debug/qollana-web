package qollana.util;

/**
 * Error "esperado" cuyo mensaje se muestra tal cual al usuario (validaciones, reglas del negocio).
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public class AppException extends RuntimeException {
    /**
     * Crea el objeto con sus datos.
     *
     * @param mensaje texto del aviso
     */
    public AppException(String mensaje) { super(mensaje); }
}
