package es.uclm.iso2.riego.ui;

/**
 * Abstracción de la entrada/salida por línea de comandos.
 * Permite sustituir el teclado y la pantalla por otra implementación (por ejemplo, en los tests).
 */
public interface Consola {

    /**
     * Lee una línea de la entrada.
     *
     * @return la línea leída, o null si no hay más entrada
     */
    String leerLinea();

    /** Escribe un texto sin salto de línea. */
    void escribir(String texto);

    /** Escribe un texto seguido de un salto de línea. */
    void escribirLinea(String texto);
}
