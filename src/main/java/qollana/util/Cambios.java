package qollana.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Contador de cambios para la actualización en tiempo real.
 * Cada vez que alguien guarda algo (cualquier formulario POST), el número sube.
 * Las pantallas abiertas lo consultan cada pocos segundos y se recargan solas si cambió.
 *
 * @author José Ricardo Mandujano Calderón
 * @author Joel Hugo León Huaman
 * @author Alejandra Cortez Sandoval
 * @version 3.2
 */
public final class Cambios {
    /** Número de cambios; empieza en la hora de arranque para no repetirse tras reiniciar. */
    private static final AtomicLong VERSION = new AtomicLong(System.currentTimeMillis());

    /**
     * Crea el objeto.
     */
    private Cambios() {}

    /** Registra que hubo un cambio. */
    public static void marcar() { VERSION.incrementAndGet(); }

    /**
     * Número actual de cambios.
     *
     * @return el número de cambios
     */
    public static long actual() { return VERSION.get(); }
}
