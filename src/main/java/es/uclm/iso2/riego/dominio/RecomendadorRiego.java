package es.uclm.iso2.riego.dominio;

import java.time.LocalTime;

/**
 * Lógica de negocio: decide la recomendación de riego a partir de una lectura.
 *
 * Orden de prioridad de las reglas (ver README, "Decisiones de diseño"):
 * <ol>
 *   <li>Drenaje de Emergencia (humedad &gt; 60 % y temperatura &lt; 5 ºC).</li>
 *   <li>Riego Crítico (franja 12:00-16:00 y humedad &lt; 10 %).</li>
 *   <li>No Regar (humedad &lt; 40 % y previsión de lluvia).</li>
 *   <li>Riego Intenso (humedad &lt; 20 %, temperatura &gt; 25 ºC, sin lluvia).</li>
 *   <li>Riego Ligero (20 % &lt;= humedad &lt;= 40 %, temperatura &gt; 25 ºC, sin lluvia).</li>
 *   <li>Sin Acción en cualquier otro caso.</li>
 * </ol>
 * Si la regla 4 o la 5 se cumplen dentro de la franja de máxima insolación,
 * el resultado es Posponer Riego.
 */
public class RecomendadorRiego {

    public static final double HUMEDAD_CRITICA = 10.0;
    public static final double HUMEDAD_MUY_BAJA = 20.0;
    public static final double HUMEDAD_BAJA = 40.0;
    public static final double HUMEDAD_ALTA = 60.0;
    public static final double TEMPERATURA_CALOR = 25.0;
    public static final double TEMPERATURA_HELADA = 5.0;
    public static final LocalTime INICIO_INSOLACION = LocalTime.of(12, 0);
    public static final LocalTime FIN_INSOLACION = LocalTime.of(16, 0);

    /**
     * Calcula la recomendación de riego.
     *
     * @param lectura datos de los sensores (no nula)
     * @return la recomendación correspondiente
     * @throws LecturaInvalidaException si la lectura es nula
     */
    public Recomendacion recomendar(LecturaSensores lectura) throws LecturaInvalidaException {
        if (lectura == null) {
            throw new LecturaInvalidaException("La lectura de sensores no puede ser nula");
        }

        double humedad = lectura.getHumedad();
        double temperatura = lectura.getTemperatura();
        boolean lluvia = lectura.hayPrevisionLluvia();
        boolean franjaInsolacion = estaEnFranjaInsolacion(lectura.getHora());

        if (humedad > HUMEDAD_ALTA && temperatura < TEMPERATURA_HELADA) {
            return Recomendacion.DRENAJE_EMERGENCIA;
        }
        if (franjaInsolacion && humedad < HUMEDAD_CRITICA) {
            return Recomendacion.RIEGO_CRITICO;
        }
        if (humedad < HUMEDAD_BAJA && lluvia) {
            return Recomendacion.NO_REGAR;
        }
        if (humedad < HUMEDAD_MUY_BAJA && temperatura > TEMPERATURA_CALOR && !lluvia) {
            return franjaInsolacion ? Recomendacion.POSPONER_RIEGO : Recomendacion.RIEGO_INTENSO;
        }
        if (humedad >= HUMEDAD_MUY_BAJA && humedad <= HUMEDAD_BAJA && temperatura > TEMPERATURA_CALOR && !lluvia) {
            return franjaInsolacion ? Recomendacion.POSPONER_RIEGO : Recomendacion.RIEGO_LIGERO;
        }
        return Recomendacion.SIN_ACCION;
    }

    /**
     * Indica si una hora está en la franja de máxima insolación [12:00, 16:00).
     * Las 12:00 están dentro y las 16:00 ya están fuera.
     */
    public boolean estaEnFranjaInsolacion(LocalTime hora) {
        return !hora.isBefore(INICIO_INSOLACION) && hora.isBefore(FIN_INSOLACION);
    }
}
