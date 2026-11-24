package es.uclm.iso2.riego.ui;

/**
 * Se lanza cuando el texto introducido por el usuario no tiene el formato esperado.
 */
public class EntradaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public EntradaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
