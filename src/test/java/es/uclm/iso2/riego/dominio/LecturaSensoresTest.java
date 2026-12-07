package es.uclm.iso2.riego.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Pruebas del constructor de LecturaSensores (unidad U1 del Paso 2): validación
 * de rangos, NaN y hora nula. Los valores son los del apartado 4 del Paso 2.
 */
@DisplayName("LecturaSensores · constructor (U1)")
class LecturaSensoresTest {

    private static final LocalTime NUEVE = LocalTime.of(9, 0);

    @Nested
    @DisplayName("Valores límite válidos")
    class ValoresValidos {

        @ParameterizedTest(name = "{0}: humedad={1}, temperatura={2}, lluvia={3}, hora={4}")
        @DisplayName("U1-1 a U1-4: la lectura guarda los datos tal cual")
        @CsvSource({
            "U1-1, 0,   -40, true,  00:00",
            "U1-2, 100,  60, false, 23:59",
            "U1-3, 40,   25, true,  12:00",
            "U1-4, 60,    5, false, 16:00"
        })
        void guardaLosDatos(String caso, double humedad, double temperatura, boolean lluvia, LocalTime hora)
                throws LecturaInvalidaException {
            LecturaSensores lectura = new LecturaSensores(humedad, temperatura, lluvia, hora);

            assertEquals(humedad, lectura.getHumedad());
            assertEquals(temperatura, lectura.getTemperatura());
            assertEquals(lluvia, lectura.hayPrevisionLluvia());
            assertEquals(hora, lectura.getHora());
        }

        @Test
        @DisplayName("U1-5: toString muestra los cuatro datos")
        void toStringMuestraLosDatos() throws LecturaInvalidaException {
            String texto = new LecturaSensores(30, 15, true, NUEVE).toString();

            assertEquals("LecturaSensores[humedad=30.0%, temperatura=15.0ºC, lluvia=true, hora=09:00]", texto);
        }
    }

    @Nested
    @DisplayName("Valores inválidos (condiciones SH, ST y SR)")
    class ValoresInvalidos {

        @ParameterizedTest(name = "{0}: humedad={1}")
        @DisplayName("U1-6 a U1-10: humedad fuera de [0, 100] o NaN -> HumedadInvalidaException")
        @CsvSource({ "U1-6, -10", "U1-7, -0.1", "U1-8, 100.1", "U1-9, 150", "U1-10, NaN" })
        void humedadInvalida(String caso, double humedad) {
            assertThrowsExactly(HumedadInvalidaException.class,
                    () -> new LecturaSensores(humedad, 15, false, NUEVE));
        }

        @ParameterizedTest(name = "{0}: temperatura={1}")
        @DisplayName("U1-11 a U1-15: temperatura fuera de [-40, 60] o NaN -> TemperaturaInvalidaException")
        @CsvSource({ "U1-11, -50", "U1-12, -40.1", "U1-13, 60.1", "U1-14, 70", "U1-15, NaN" })
        void temperaturaInvalida(String caso, double temperatura) {
            assertThrowsExactly(TemperaturaInvalidaException.class,
                    () -> new LecturaSensores(50, temperatura, false, NUEVE));
        }

        @Test
        @DisplayName("U1-16: hora nula -> HoraInvalidaException")
        void horaNula() {
            assertThrowsExactly(HoraInvalidaException.class, () -> new LecturaSensores(50, 15, false, null));
        }

        @Test
        @DisplayName("U1-17: con todo inválido salta primero la humedad (orden de validación)")
        void primeroLaHumedad() {
            assertThrowsExactly(HumedadInvalidaException.class,
                    () -> new LecturaSensores(Double.NaN, Double.NaN, true, null));
        }

        @Test
        @DisplayName("U1-18: las tres excepciones son LecturaInvalidaException")
        void jerarquiaDeExcepciones() {
            assertTrue(LecturaInvalidaException.class.isAssignableFrom(HumedadInvalidaException.class));
            assertTrue(LecturaInvalidaException.class.isAssignableFrom(TemperaturaInvalidaException.class));
            assertTrue(LecturaInvalidaException.class.isAssignableFrom(HoraInvalidaException.class));
        }
    }
}
