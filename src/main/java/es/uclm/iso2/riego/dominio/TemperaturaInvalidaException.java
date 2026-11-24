package es.uclm.iso2.riego.dominio;

/**
 * Se lanza cuando la temperatura está fuera del rango que admite el sensor.
 */
public class TemperaturaInvalidaException extends LecturaInvalidaException {

    private static final long serialVersionUID = 1L;

    public TemperaturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
