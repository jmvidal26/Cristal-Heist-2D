package Estructuras;

import Interfaces.*;
import Seleccion.Jugador;
import java.util.*;

/**
 * Modo de juego de extraccion, gana quien deposite 10 cristales en su salida.
 *
 * @author jesvid
 * @author emmjruiz
 */
public class ModoExtraccion implements Victoria {

    public static final int META_CRISTALES = 10;
    public static final int DURACION_CUENTA_SEG = 5;

    private final Map<Integer, Long> deadlinePorSalida = new HashMap<>();

    public void reiniciar() {
        deadlinePorSalida.clear();
    }

    @Override
    public Jugador evaluar(Laberinto laberinto, List<Jugador> jugadores) {
        return evaluar(laberinto, jugadores, System.currentTimeMillis());
    }

    public Jugador evaluar(Laberinto laberinto, List<Jugador> jugadores, long ahoraMs) {
        if (laberinto == null || jugadores == null) {
            return null;
        }

        for (Salidas salida : laberinto.getSalidas()) {
            Jugador dueno = buscarJugadorPorId(jugadores, salida.getDuenoId());
            if (dueno == null || dueno.getPlayer() == null) {
                continue;
            }
            int idSalida = salida.getDuenoId();
            if (dueno.getPlayer().isIncapacitado()) {
                salida.cancelarCuentaRegresiva();
                deadlinePorSalida.remove(idSalida);
                continue;
            }
            if (!salida.validarCristales()) {
                continue;
            }
            if (!deadlinePorSalida.containsKey(idSalida)) {
                // arranca (o reanuda tras reiniciar) la cuenta atrás con fecha absoluta
                deadlinePorSalida.put(idSalida, ahoraMs + DURACION_CUENTA_SEG * 1000L);
                salida.iniciarCuentaRegresiva(DURACION_CUENTA_SEG);
                continue;
            }
            long restanteMs = deadlinePorSalida.get(idSalida) - ahoraMs;
            if (restanteMs <= 0L) {
                deadlinePorSalida.remove(idSalida);
                return dueno;
            }
            long segundos = (restanteMs + 999L) / 1000L;
            if (segundos != salida.getCuentaRegresiva()) {
                salida.iniciarCuentaRegresiva((int) segundos);
            }
        }
        return null;
    }

    private Jugador buscarJugadorPorId(List<Jugador> jugadores, int id) {
        for (Jugador j : jugadores) {
            if (j != null && j.getId() == id) {
                return j;
            }
        }
        return null;
    }
}