package es.uclm.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Pruebas de LectorDatos (unidad U4 del Paso 2). Cada valor de la tabla de U4
 * del apartado 4 es un caso, con el resultado que se indica allí.
 */
@DisplayName("LectorDatos · leerDecimal, leerSiNo y leerHora (U4)")
class LectorDatosTest {

    private static LectorDatos lectorCon(String linea) {
        return new LectorDatos(new ConsolaFalsa(linea));
    }

    @Nested
    @DisplayName("leerDecimal")
    class LeerDecimal {

        @ParameterizedTest(name = "{0}: \"{1}\" -> {2}")
        @DisplayName("U4-1 a U4-6: números con punto o coma, espacios, notación científica y NaN")
        @CsvSource({
            "U4-1, '30',   30.0",
            "U4-2, '30,5', 30.5",
            "U4-3, '30.5', 30.5",
            "U4-4, ' -3 ', -3.0",
            "U4-5, '1e2',  100.0",
            "U4-6, 'NaN',  NaN"
        })
        void numeroValido(String caso, String texto, double esperado) throws Exception {
            assertEquals(esperado, lectorCon(texto).leerDecimal("Humedad: "));
        }

        @ParameterizedTest(name = "{0}: \"{1}\"")
        @DisplayName("U4-7 a U4-9: texto que no es un número -> EntradaInvalidaException")
        @CsvSource({ "U4-7, 'abc'", "U4-8, ''", "U4-9, '1.000,5'" })
        void textoNoNumerico(String caso, String texto) {
            assertThrowsExactly(EntradaInvalidaException.class, () -> lectorCon(texto).leerDecimal("Humedad: "));
        }
    }

    @Nested
    @DisplayName("leerSiNo")
    class LeerSiNo {

        @ParameterizedTest(name = "\"{0}\" -> true")
        @DisplayName("U4-10 a U4-14: respuestas afirmativas, también en mayúsculas")
        @ValueSource(strings = { "s", "si", "sí", "S", "SI" })
        void afirmativo(String texto) throws Exception {
            assertTrue(lectorCon(texto).leerSiNo("¿Lluvia? "));
        }

        @ParameterizedTest(name = "\"{0}\" -> false")
        @DisplayName("U4-15 a U4-17: respuestas negativas")
        @ValueSource(strings = { "n", "no", "N" })
        void negativo(String texto) throws Exception {
            assertFalse(lectorCon(texto).leerSiNo("¿Lluvia? "));
        }

        @ParameterizedTest(name = "{0}: \"{1}\"")
        @DisplayName("U4-18 y U4-19: otra respuesta -> EntradaInvalidaException")
        @CsvSource({ "U4-18, 'x'", "U4-19, ''" })
        void otraRespuesta(String caso, String texto) {
            assertThrowsExactly(EntradaInvalidaException.class, () -> lectorCon(texto).leerSiNo("¿Lluvia? "));
        }
    }

    @Nested
    @DisplayName("leerHora")
    class LeerHora {

        @ParameterizedTest(name = "{0}: \"{1}\" -> {2}")
        @DisplayName("U4-20 a U4-26: horas válidas")
        @CsvSource({
            "U4-20, '09:00', 09:00",
            "U4-21, '9:00',  09:00",
            "U4-22, '11:59', 11:59",
            "U4-23, '12:00', 12:00",
            "U4-24, '15:59', 15:59",
            "U4-25, '16:00', 16:00",
            "U4-26, '23:59', 23:59"
        })
        void horaValida(String caso, String texto, LocalTime esperada) throws Exception {
            assertEquals(esperada, lectorCon(texto).leerHora("Hora: "));
        }

        @ParameterizedTest(name = "{0}: \"{1}\"")
        @DisplayName("U4-27 a U4-29: horas inválidas -> EntradaInvalidaException")
        @CsvSource({ "U4-27, '12:60'", "U4-28, '12:5'", "U4-29, 'abc'" })
        void horaInvalida(String caso, String texto) {
            assertThrowsExactly(EntradaInvalidaException.class, () -> lectorCon(texto).leerHora("Hora: "));
        }

        @Test
        @DisplayName("U4-30: \"24:00\" se acepta como 00:00 sin avisar (hallazgo 1 del Paso 2)")
        void veinticuatroHoras() throws Exception {
            assertEquals(LocalTime.MIDNIGHT, lectorCon("24:00").leerHora("Hora: "));
        }
    }

    @Nested
    @DisplayName("Mensaje y fin de la entrada")
    class FinDeEntrada {

        @Test
        @DisplayName("U4-31: escribe el mensaje antes de leer")
        void escribeElMensaje() throws Exception {
            ConsolaFalsa consola = new ConsolaFalsa("30");

            new LectorDatos(consola).leerDecimal("Humedad del suelo (%): ");

            assertEquals("Humedad del suelo (%): ", consola.salida());
        }

        @Test
        @DisplayName("U4-32: leerDecimal sin más líneas -> FinDeEntradaException")
        void finEnLeerDecimal() {
            assertThrowsExactly(FinDeEntradaException.class,
                    () -> new LectorDatos(new ConsolaFalsa()).leerDecimal("Humedad: "));
        }

        @Test
        @DisplayName("U4-33: leerSiNo sin más líneas -> FinDeEntradaException")
        void finEnLeerSiNo() {
            assertThrowsExactly(FinDeEntradaException.class,
                    () -> new LectorDatos(new ConsolaFalsa()).leerSiNo("¿Lluvia? "));
        }

        @Test
        @DisplayName("U4-34: leerHora sin más líneas -> FinDeEntradaException")
        void finEnLeerHora() {
            assertThrowsExactly(FinDeEntradaException.class,
                    () -> new LectorDatos(new ConsolaFalsa()).leerHora("Hora: "));
        }
    }
}
