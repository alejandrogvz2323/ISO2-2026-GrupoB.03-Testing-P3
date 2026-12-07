package es.uclm.iso2.riego;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Prueba de humo de Main: arranca el programa con la entrada y la salida
 * estándar redirigidas a memoria.
 */
@DisplayName("Main · arranque del programa")
class MainTest {

    private final InputStream entradaOriginal = System.in;
    private final PrintStream salidaOriginal = System.out;

    @AfterEach
    void restaurar() {
        System.setIn(entradaOriginal);
        System.setOut(salidaOriginal);
    }

    @Test
    @DisplayName("MA-1: una consulta completa por la entrada estándar")
    void consultaCompleta() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        System.setIn(new ByteArrayInputStream("5\n15\nn\n14:00\nn\n".getBytes(StandardCharsets.UTF_8)));
        System.setOut(new PrintStream(bytes, true, StandardCharsets.UTF_8));

        Main.main(new String[0]);

        String salida = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(salida.contains("Recomendación: Riego Crítico"));
        assertTrue(salida.contains("Fin del programa."));
    }
}
