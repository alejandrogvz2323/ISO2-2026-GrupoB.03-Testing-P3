package es.uclm.iso2.riego.dominio;

import java.time.LocalTime;

/**
 * Datos de entrada del sistema: una lectura de los sensores del invernadero
 * junto con la previsión meteorológica y la hora en la que se toma.
 *
 * Las comprobaciones se hacen al construir el objeto (a través de los
 * métodos privados de asignación), de modo que nunca puede existir una
 * lectura con datos no válidos.
 */
public final class LecturaSensores {

    public static final double HUMEDAD_MINIMA = 0.0;
    public static final double HUMEDAD_MAXIMA = 100.0;
    public static final double TEMPERATURA_MINIMA = -40.0;
    public static final double TEMPERATURA_MAXIMA = 60.0;

    private double humedad;
    private double temperatura;
    private boolean previsionLluvia;
    private LocalTime hora;

    /**
     * @param humedad         humedad del suelo en %, en el rango [0, 100]
     * @param temperatura     temperatura ambiente en ºC, en el rango [-40, 60]
     * @param previsionLluvia true si hay previsión de lluvia en las próximas 24 horas
     * @param hora            hora del día en la que se toma la lectura (no nula)
     * @throws LecturaInvalidaException si algún dato no es válido
     */
    public LecturaSensores(double humedad, double temperatura, boolean previsionLluvia, LocalTime hora)
            throws LecturaInvalidaException {
        setHumedad(humedad);
        setTemperatura(temperatura);
        setPrevisionLluvia(previsionLluvia);
        setHora(hora);
    }

    public double getHumedad() {
        return humedad;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public boolean hayPrevisionLluvia() {
        return previsionLluvia;
    }

    public LocalTime getHora() {
        return hora;
    }

    private void setHumedad(double humedad) throws HumedadInvalidaException {
        if (Double.isNaN(humedad) || humedad < HUMEDAD_MINIMA || humedad > HUMEDAD_MAXIMA) {
            throw new HumedadInvalidaException(
                    "La humedad debe estar entre " + HUMEDAD_MINIMA + " y " + HUMEDAD_MAXIMA + " %: " + humedad);
        }
        this.humedad = humedad;
    }

    private void setTemperatura(double temperatura) throws TemperaturaInvalidaException {
        if (Double.isNaN(temperatura) || temperatura < TEMPERATURA_MINIMA || temperatura > TEMPERATURA_MAXIMA) {
            throw new TemperaturaInvalidaException(
                    "La temperatura debe estar entre " + TEMPERATURA_MINIMA + " y " + TEMPERATURA_MAXIMA
                            + " ºC: " + temperatura);
        }
        this.temperatura = temperatura;
    }

    private void setPrevisionLluvia(boolean previsionLluvia) {
        this.previsionLluvia = previsionLluvia;
    }

    private void setHora(LocalTime hora) throws HoraInvalidaException {
        if (hora == null) {
            throw new HoraInvalidaException("La hora de la lectura no puede ser nula");
        }
        this.hora = hora;
    }

    @Override
    public String toString() {
        return "LecturaSensores[humedad=" + humedad + "%, temperatura=" + temperatura
                + "ºC, lluvia=" + previsionLluvia + ", hora=" + hora + "]";
    }
}
