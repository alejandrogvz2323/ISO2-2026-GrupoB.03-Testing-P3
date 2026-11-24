package es.uclm.iso2.riego.dominio;

/**
 * Se lanza cuando no se indica la hora de la lectura (hora nula).
 */
public class HoraInvalidaException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public HoraInvalidaException(String mensaje) {
        super(mensaje);
    }
}
