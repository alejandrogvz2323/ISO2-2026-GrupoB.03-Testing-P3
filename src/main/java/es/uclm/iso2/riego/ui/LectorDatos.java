package es.uclm.iso2.riego.ui;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Lee y convierte los datos que escribe el usuario.
 * Solo comprueba el formato; los rangos válidos los comprueba el dominio.
 */
public class LectorDatos {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("H:mm");

    private final Consola consola;

    public LectorDatos(Consola consola) {
        this.consola = consola;
    }

    /** Pide un número decimal. Admite coma o punto como separador. */
    public double leerDecimal(String mensaje) throws EntradaInvalidaException, FinDeEntradaException {
        String texto = leer(mensaje);
        try {
            return Double.parseDouble(texto.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new EntradaInvalidaException("\"" + texto + "\" no es un número válido");
        }
    }

    /** Pide una respuesta de sí o no (s/n). */
    public boolean leerSiNo(String mensaje) throws EntradaInvalidaException, FinDeEntradaException {
        String texto = leer(mensaje).toLowerCase();
        switch (texto) {
            case "s":
            case "si":
            case "sí":
                return true;
            case "n":
            case "no":
                return false;
            default:
                throw new EntradaInvalidaException("Responda s (sí) o n (no)");
        }
    }

    /** Pide una hora con formato HH:mm. */
    public LocalTime leerHora(String mensaje) throws EntradaInvalidaException, FinDeEntradaException {
        String texto = leer(mensaje);
        try {
            return LocalTime.parse(texto, FORMATO_HORA);
        } catch (DateTimeParseException e) {
            throw new EntradaInvalidaException("\"" + texto + "\" no es una hora válida (formato HH:mm)");
        }
    }

    private String leer(String mensaje) throws FinDeEntradaException {
        consola.escribir(mensaje);
        String linea = consola.leerLinea();
        if (linea == null) {
            throw new FinDeEntradaException();
        }
        return linea.trim();
    }
}
