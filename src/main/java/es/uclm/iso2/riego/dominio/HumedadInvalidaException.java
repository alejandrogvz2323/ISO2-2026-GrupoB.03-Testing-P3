package es.uclm.iso2.riego.dominio;

/**
 * Se lanza cuando la humedad del suelo está fuera del rango [0, 100] %.
 */
public class HumedadInvalidaException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public HumedadInvalidaException(String mensaje) {
        super(mensaje);
    }
}
