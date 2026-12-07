package es.uclm.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de ConsolaEstandar con flujos en memoria en lugar del teclado y la
 * pantalla.
 */
@DisplayName("ConsolaEstandar · lectura y escritura")
class ConsolaEstandarTest {

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final PrintStream salida = new PrintStream(bytes, true, StandardCharsets.UTF_8);

    private static InputStream entrada(String texto) {
        return new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8));
    }

    private String escrito() {
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("CE-1: lee las líneas en orden y null al acabar")
    void leeLineas() {
        ConsolaEstandar consola = new ConsolaEstandar(entrada("30\nsí\n"), salida);

        assertEquals("30", consola.leerLinea());
        assertEquals("sí", consola.leerLinea());
        assertNull(consola.leerLinea());
    }

    @Test
    @DisplayName("CE-2: escribir no añade salto de línea y escribirLinea sí")
    void escribe() {
        ConsolaEstandar consola = new ConsolaEstandar(entrada(""), salida);

        consola.escribir("Humedad: ");
        consola.escribirLinea("Fin");

        assertEquals("Humedad: Fin" + System.lineSeparator(), escrito());
    }

    @Test
    @DisplayName("CE-3: un error al leer -> UncheckedIOException")
    void errorAlLeer() {
        InputStream rota = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("entrada rota");
            }
        };
        ConsolaEstandar consola = new ConsolaEstandar(rota, salida);

        assertThrowsExactly(UncheckedIOException.class, consola::leerLinea);
    }
}
