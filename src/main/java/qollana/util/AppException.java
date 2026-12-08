package qollana.util;

/** Error "esperado" cuyo mensaje se muestra tal cual al usuario (validaciones, reglas del negocio). */
public class AppException extends RuntimeException {
    public AppException(String mensaje) { super(mensaje); }
}
