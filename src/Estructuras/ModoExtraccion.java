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

    private final Map<Integer, Long> ultimoTickPorSalida = new HashMap<>();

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
                ultimoTickPorSalida.remove(idSalida);
                continue;
            }
            if (salida.validarCristales()) {
                if (!salida.isEnCuentaRegresiva()) {
                    salida.iniciarCuentaRegresiva(DURACION_CUENTA_SEG);
                    ultimoTickPorSalida.put(idSalida, ahoraMs);
                } else {
                    long ultimoTick = ultimoTickPorSalida.getOrDefault(idSalida, ahoraMs);
                    if ((ahoraMs - ultimoTick) >= 1000L) {
                        ultimoTickPorSalida.put(idSalida, ahoraMs);
                        int restante = salida.getCuentaRegresiva() - 1;
                        if (restante <= 0) {
                            ultimoTickPorSalida.remove(idSalida);
                            return dueno;
                        }
                        salida.iniciarCuentaRegresiva(restante);
                    }
                }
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