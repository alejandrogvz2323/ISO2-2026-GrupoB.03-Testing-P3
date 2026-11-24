package es.uclm.iso2.riego.ui;

import java.time.LocalTime;

import es.uclm.iso2.riego.dominio.LecturaInvalidaException;
import es.uclm.iso2.riego.dominio.LecturaSensores;
import es.uclm.iso2.riego.dominio.Recomendacion;
import es.uclm.iso2.riego.dominio.RecomendadorRiego;

/**
 * Controlador de la interfaz de línea de comandos: pide los datos,
 * llama a la lógica de dominio y muestra la recomendación.
 */
public class AplicacionRiego {

    private final Consola consola;
    private final LectorDatos lector;
    private final RecomendadorRiego recomendador;

    public AplicacionRiego(Consola consola, RecomendadorRiego recomendador) {
        this.consola = consola;
        this.lector = new LectorDatos(consola);
        this.recomendador = recomendador;
    }

    /** Bucle principal: atiende consultas hasta que el usuario decide salir. */
    public void ejecutar() {
        consola.escribirLinea("=== Recomendador de riego para invernaderos ===");
        try {
            boolean continuar = true;
            while (continuar) {
                boolean correcta = atenderConsulta();
                while (!correcta) {
                    consola.escribirLinea("Vuelva a introducir los datos.");
                    correcta = atenderConsulta();
                }
                continuar = preguntarSiContinuar();
            }
        } catch (FinDeEntradaException e) {
            consola.escribirLinea("");
            consola.escribirLinea(e.getMessage());
        }
        consola.escribirLinea("Fin del programa.");
    }

    /**
     * Pide una lectura completa y muestra su recomendación.
     *
     * @return true si la consulta se ha completado, false si algún dato no era válido
     */
    boolean atenderConsulta() throws FinDeEntradaException {
        try {
            double humedad = lector.leerDecimal("Humedad del suelo (%): ");
            double temperatura = lector.leerDecimal("Temperatura ambiente (ºC): ");
            boolean lluvia = lector.leerSiNo("¿Hay previsión de lluvia en las próximas 24 h? (s/n): ");
            LocalTime hora = lector.leerHora("Hora actual (HH:mm): ");

            LecturaSensores lectura = new LecturaSensores(humedad, temperatura, lluvia, hora);
            Recomendacion recomendacion = recomendador.recomendar(lectura);
            consola.escribirLinea("Recomendación: " + recomendacion.getDescripcion());
            return true;
        } catch (EntradaInvalidaException | LecturaInvalidaException e) {
            consola.escribirLinea("Error: " + e.getMessage());
            return false;
        }
    }

    private boolean preguntarSiContinuar() throws FinDeEntradaException {
        while (true) {
            try {
                return lector.leerSiNo("¿Desea hacer otra consulta? (s/n): ");
            } catch (EntradaInvalidaException e) {
                consola.escribirLinea("Error: " + e.getMessage());
            }
        }
    }
}
