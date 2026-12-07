package es.uclm.iso2.riego.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import es.uclm.iso2.riego.dominio.RecomendadorRiego;

/**
 * Pruebas de integración de AplicacionRiego (unidad U5 del Paso 2): el flujo de
 * la consola, los reintentos y el fin de la entrada, con una consola simulada.
 * El Paso 2 no detalla casos para U5; estos recorren cada camino del flujo.
 */
@DisplayName("AplicacionRiego · ejecutar y atenderConsulta (U5)")
class AplicacionRiegoTest {

    private static AplicacionRiego aplicacion(ConsolaFalsa consola) {
        return new AplicacionRiego(consola, new RecomendadorRiego());
    }

    @Nested
    @DisplayName("atenderConsulta")
    class AtenderConsulta {

        @Test
        @DisplayName("U5-1: datos correctos -> muestra la recomendación y devuelve true")
        void datosCorrectos() throws Exception {
            ConsolaFalsa consola = new ConsolaFalsa("15", "35", "n", "09:00");

            assertTrue(aplicacion(consola).atenderConsulta());
            assertTrue(consola.salida().contains("Recomendación: Riego Intenso"));
        }

        @Test
        @DisplayName("U5-2: texto no numérico -> muestra el error y devuelve false")
        void entradaInvalida() throws Exception {
            ConsolaFalsa consola = new ConsolaFalsa("abc");

            assertFalse(aplicacion(consola).atenderConsulta());
            assertTrue(consola.salida().contains("Error: \"abc\" no es un número válido"));
        }

        @Test
        @DisplayName("U5-3: humedad fuera de rango -> muestra el error del dominio y devuelve false")
        void lecturaInvalida() throws Exception {
            ConsolaFalsa consola = new ConsolaFalsa("150", "15", "n", "09:00");

            assertFalse(aplicacion(consola).atenderConsulta());
            assertTrue(consola.salida().contains("Error: La humedad debe estar entre"));
        }

        @Test
        @DisplayName("U5-4: se acaba la entrada -> FinDeEntradaException")
        void finDeEntrada() {
            ConsolaFalsa consola = new ConsolaFalsa("15");

            assertThrowsExactly(FinDeEntradaException.class, () -> aplicacion(consola).atenderConsulta());
        }
    }

    @Nested
    @DisplayName("ejecutar")
    class Ejecutar {

        @Test
        @DisplayName("U5-5: una consulta y no seguir -> recomendación y fin del programa")
        void unaConsulta() {
            ConsolaFalsa consola = new ConsolaFalsa("30", "15", "s", "09:00", "n");

            aplicacion(consola).ejecutar();

            String salida = consola.salida();
            assertTrue(salida.startsWith("=== Recomendador de riego para invernaderos ==="));
            assertTrue(salida.contains("Recomendación: No Regar"));
            assertTrue(salida.endsWith("Fin del programa.\n"));
            assertEquals(0, consola.lineasSinLeer());
        }

        @Test
        @DisplayName("U5-6: dos consultas seguidas")
        void dosConsultas() {
            ConsolaFalsa consola = new ConsolaFalsa(
                    "80", "0", "n", "09:00", "s",
                    "30", "35", "n", "14:00", "n");

            aplicacion(consola).ejecutar();

            assertTrue(consola.salida().contains("Recomendación: Drenaje de Emergencia"));
            assertTrue(consola.salida().contains("Recomendación: Posponer Riego"));
            assertEquals(0, consola.lineasSinLeer());
        }

        @Test
        @DisplayName("U5-7: datos incorrectos -> pide que se vuelvan a introducir")
        void reintento() {
            ConsolaFalsa consola = new ConsolaFalsa(
                    "50", "70", "n", "09:00",
                    "30", "35", "n", "09:00", "n");

            aplicacion(consola).ejecutar();

            assertTrue(consola.salida().contains("Error: La temperatura debe estar entre"));
            assertTrue(consola.salida().contains("Vuelva a introducir los datos."));
            assertTrue(consola.salida().contains("Recomendación: Riego Ligero"));
        }

        @Test
        @DisplayName("U5-8: respuesta no válida al preguntar si seguir -> la vuelve a pedir")
        void respuestaInvalidaAlContinuar() {
            ConsolaFalsa consola = new ConsolaFalsa("50", "15", "n", "20:00", "quizá", "n");

            aplicacion(consola).ejecutar();

            assertTrue(consola.salida().contains("Recomendación: Sin Acción"));
            assertTrue(consola.salida().contains("Error: Responda s (sí) o n (no)"));
            assertTrue(consola.salida().endsWith("Fin del programa.\n"));
        }

        @Test
        @DisplayName("U5-9: fin de la entrada a mitad de una consulta -> avisa y termina")
        void finDeEntrada() {
            ConsolaFalsa consola = new ConsolaFalsa("15", "35");

            aplicacion(consola).ejecutar();

            assertTrue(consola.salida().contains("No hay más datos de entrada"));
            assertTrue(consola.salida().endsWith("Fin del programa.\n"));
        }
    }
}
