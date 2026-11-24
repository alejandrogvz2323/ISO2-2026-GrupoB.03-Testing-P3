package es.uclm.iso2.riego.ui;

/**
 * Se lanza cuando se cierra la entrada (no quedan líneas por leer).
 */
public class FinDeEntradaException extends Exception {

    private static final long serialVersionUID = 1L;

    public FinDeEntradaException() {
        super("No hay más datos de entrada");
    }
}
