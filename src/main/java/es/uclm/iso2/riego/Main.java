package es.uclm.iso2.riego;

import es.uclm.iso2.riego.dominio.RecomendadorRiego;
import es.uclm.iso2.riego.ui.AplicacionRiego;
import es.uclm.iso2.riego.ui.ConsolaEstandar;

/**
 * Punto de entrada: monta las dependencias y arranca la aplicación.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        new AplicacionRiego(new ConsolaEstandar(), new RecomendadorRiego()).ejecutar();
    }
}
