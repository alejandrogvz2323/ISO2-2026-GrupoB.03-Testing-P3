package es.uclm.iso2.riego.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Implementación de {@link Consola} sobre flujos de entrada y salida
 * (por defecto, teclado y pantalla).
 */
public class ConsolaEstandar implements Consola {

    private final BufferedReader entrada;
    private final PrintStream salida;

    public ConsolaEstandar() {
        this(System.in, System.out);
    }

    public ConsolaEstandar(InputStream entrada, PrintStream salida) {
        this.entrada = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8));
        this.salida = salida;
    }

    @Override
    public String leerLinea() {
        try {
            return entrada.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException("Error al leer de la entrada", e);
        }
    }

    @Override
    public void escribir(String texto) {
        salida.print(texto);
        salida.flush();
    }

    @Override
    public void escribirLinea(String texto) {
        salida.println(texto);
    }
}
