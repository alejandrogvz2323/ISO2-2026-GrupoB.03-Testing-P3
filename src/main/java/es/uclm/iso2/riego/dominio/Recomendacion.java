package es.uclm.iso2.riego.dominio;

/**
 * Posibles recomendaciones que puede emitir el sistema de riego.
 */
public enum Recomendacion {

    RIEGO_INTENSO("Riego Intenso"),
    RIEGO_LIGERO("Riego Ligero"),
    NO_REGAR("No Regar"),
    DRENAJE_EMERGENCIA("Drenaje de Emergencia"),
    RIEGO_CRITICO("Riego Crítico"),
    POSPONER_RIEGO("Posponer Riego"),
    SIN_ACCION("Sin Acción");

    private final String descripcion;

    Recomendacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
