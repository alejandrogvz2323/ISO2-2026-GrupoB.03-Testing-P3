package es.uclm.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas de RecomendadorRiego (unidades U2 y U3 del Paso 2).
 *
 * Los casos son los que diseñó la pareja 1 en el Paso 2. Cada técnica está en
 * una clase anidada y sus casos se leen de un CSV de src/test/resources/riego.
 * El caso de la lectura nula no cabe en el CSV y va en un @Test aparte.
 */
@DisplayName("RecomendadorRiego · recomendar (U2) y estaEnFranjaInsolacion (U3)")
class RecomendadorRiegoTest {

    private final RecomendadorRiego recomendador = new RecomendadorRiego();

    /**
     * Crea la lectura, pide la recomendación y la compara con el resultado
     * esperado. Si se espera una excepción, comprueba que salta justo esa
     * clase (y no una subclase o la clase padre).
     */
    private void comprobar(double humedad, double temperatura, boolean lluvia, LocalTime hora, String esperado)
            throws LecturaInvalidaException {
        if (esperado.endsWith("Exception")) {
            assertThrowsExactly(excepcion(esperado),
                    () -> recomendador.recomendar(new LecturaSensores(humedad, temperatura, lluvia, hora)));
        } else {
            Recomendacion obtenida = recomendador.recomendar(new LecturaSensores(humedad, temperatura, lluvia, hora));
            assertEquals(Recomendacion.valueOf(esperado), obtenida);
        }
    }

    private static Class<? extends LecturaInvalidaException> excepcion(String nombre) {
        switch (nombre) {
            case "HumedadInvalidaException":
                return HumedadInvalidaException.class;
            case "TemperaturaInvalidaException":
                return TemperaturaInvalidaException.class;
            case "HoraInvalidaException":
                return HoraInvalidaException.class;
            case "LecturaInvalidaException":
                return LecturaInvalidaException.class;
            default:
                throw new IllegalArgumentException("Excepción desconocida en el CSV: " + nombre);
        }
    }

    private void comprobarLecturaNula() {
        assertThrowsExactly(LecturaInvalidaException.class, () -> recomendador.recomendar(null));
    }

    @Nested
    @DisplayName("Each use (apartado 6)")
    class EachUse {

        @ParameterizedTest(name = "{0}: humedad={1}, temperatura={2}, lluvia={3}, hora={4} -> {5}")
        @DisplayName("EU-1 a EU-26: cada valor de prueba aparece al menos una vez")
        @CsvFileSource(resources = "/riego/each-use.csv", numLinesToSkip = 1, nullValues = "null")
        void casosEachUse(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora,
                String esperado) throws LecturaInvalidaException {
            comprobar(humedad, temperatura, lluvia, hora, esperado);
        }

        @Test
        @DisplayName("EU-27: lectura nula -> LecturaInvalidaException")
        void lecturaNula() {
            comprobarLecturaNula();
        }
    }

    @Nested
    @DisplayName("Pairwise (apartado 7)")
    class Pairwise {

        @ParameterizedTest(name = "{0}: humedad={1}, temperatura={2}, lluvia={3}, hora={4} -> {5}")
        @DisplayName("PW-1 a PW-468: todos los pares humedad-temperatura")
        @CsvFileSource(resources = "/riego/pairwise.csv", numLinesToSkip = 1, nullValues = "null")
        void casosPairwise(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora,
                String esperado) throws LecturaInvalidaException {
            comprobar(humedad, temperatura, lluvia, hora, esperado);
        }

        @Test
        @DisplayName("PW-469: lectura nula -> LecturaInvalidaException")
        void lecturaNula() {
            comprobarLecturaNula();
        }
    }

    @Nested
    @DisplayName("Cobertura de decisiones (apartado 8)")
    class CoberturaDecisiones {

        @Test
        @DisplayName("DC-1: lectura nula -> D0 = T, LecturaInvalidaException")
        void lecturaNula() {
            comprobarLecturaNula();
        }

        @ParameterizedTest(name = "{0}: humedad={1}, temperatura={2}, lluvia={3}, hora={4} -> {5}")
        @DisplayName("DC-2 a DC-12: cada decisión toma los valores T y F")
        @CsvFileSource(resources = "/riego/decisiones.csv", numLinesToSkip = 1, nullValues = "null")
        void casosDecisiones(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora,
                String esperado) throws LecturaInvalidaException {
            comprobar(humedad, temperatura, lluvia, hora, esperado);
        }
    }

    @Nested
    @DisplayName("Cobertura MC/DC (apartado 9)")
    class CoberturaMcdc {

        @Test
        @DisplayName("MCDC-0: lectura nula -> LecturaInvalidaException")
        void lecturaNula() {
            comprobarLecturaNula();
        }

        @ParameterizedTest(name = "{0}: humedad={1}, temperatura={2}, lluvia={3}, hora={4} -> {5}")
        @DisplayName("MCDC-1 a MCDC-24: cada condición demuestra que influye por sí sola")
        @CsvFileSource(resources = "/riego/mcdc.csv", numLinesToSkip = 1, nullValues = "null")
        void casosMcdc(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora,
                String esperado) throws LecturaInvalidaException {
            comprobar(humedad, temperatura, lluvia, hora, esperado);
        }
    }

    @Nested
    @DisplayName("Franja de insolación [12:00, 16:00) (U3)")
    class FranjaInsolacion {

        @ParameterizedTest(name = "{0}: hora={1} -> {2}")
        @DisplayName("FR-1 a FR-10: valores de la hora del apartado 4")
        @CsvSource({
            "FR-1,  00:00, false",
            "FR-2,  09:00, false",
            "FR-3,  11:59, false",
            "FR-4,  12:00, true",
            "FR-5,  12:01, true",
            "FR-6,  14:00, true",
            "FR-7,  15:59, true",
            "FR-8,  16:00, false",
            "FR-9,  16:01, false",
            "FR-10, 20:00, false"
        })
        void valoresDeLaHora(String caso, LocalTime hora, boolean esperado) {
            assertEquals(esperado, recomendador.estaEnFranjaInsolacion(hora));
        }

        @ParameterizedTest(name = "{0}: hora={1} -> {2}")
        @DisplayName("FR-11 y FR-12: límites exactos del dominio (prueba opcional del apartado 4)")
        @CsvSource({
            "FR-11, 11:59:59.999999999, false",
            "FR-12, 15:59:59.999999999, true"
        })
        void limitesExactos(String caso, LocalTime hora, boolean esperado) {
            assertEquals(esperado, recomendador.estaEnFranjaInsolacion(hora));
        }

        @Test
        @DisplayName("FR-13: hora nula -> NullPointerException (hallazgo 2 del Paso 2)")
        void horaNula() {
            assertThrows(NullPointerException.class, () -> recomendador.estaEnFranjaInsolacion(null));
        }
    }
}
