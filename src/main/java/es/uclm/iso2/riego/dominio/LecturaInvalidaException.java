package es.uclm.iso2.riego.dominio;

/**
 * Se lanza cuando los datos de una lectura de sensores no son válidos.
 * Es la superclase de las excepciones concretas de cada dato.
 */
public class LecturaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    public LecturaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
