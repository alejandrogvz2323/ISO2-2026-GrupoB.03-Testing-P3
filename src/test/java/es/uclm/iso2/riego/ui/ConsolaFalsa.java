package es.uclm.iso2.riego.ui;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/**
 * Consola simulada para las pruebas: devuelve las líneas que se le dan, una
 * por lectura (y null cuando se acaban, como un fin de entrada), y guarda todo
 * lo que el programa escribe.
 */
class ConsolaFalsa implements Consola {

    private final Deque<String> lineas;
    private final StringBuilder salida = new StringBuilder();

    ConsolaFalsa(String... lineas) {
        this.lineas = new ArrayDeque<>(Arrays.asList(lineas));
    }

    @Override
    public String leerLinea() {
        return lineas.pollFirst();
    }

    @Override
    public void escribir(String texto) {
        salida.append(texto);
    }

    @Override
    public void escribirLinea(String texto) {
        salida.append(texto).append('\n');
    }

    String salida() {
        return salida.toString();
    }

    int lineasSinLeer() {
        return lineas.size();
    }
}
