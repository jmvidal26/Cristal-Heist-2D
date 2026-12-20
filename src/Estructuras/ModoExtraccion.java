/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Interfaces.*;
import Seleccion.Jugador;
import java.util.*;

/**
 * Modo de juego de extraccion, gana quien deposite 10 cristales en su salida.
 *
 * @author jesvid
 */
public class ModoExtraccion implements Victoria {

    public static final int META_CRISTALES = 10;
    public static final int DURACION_CUENTA_SEG = 5;

    private long ultimoTickCuentaMs = 0L;

    @Override
    public Jugador evaluar(Laberinto laberinto, List<Jugador> jugadores) {
        return evaluar(laberinto, jugadores, System.currentTimeMillis());
    }

    public Jugador evaluar(Laberinto laberinto, List<Jugador> jugadores, long ahoraMs) {
        if (laberinto == null || jugadores == null) {
            return null;
        }
        // solo descuento la cuenta una vez por segundo
        boolean descontarSegundo = ultimoTickCuentaMs == 0L
                || (ahoraMs - ultimoTickCuentaMs) >= 1000L;
        if (descontarSegundo) {
            ultimoTickCuentaMs = ahoraMs;
        }

        for (Salidas salida : laberinto.getSalidas()) {
            // busco al dueno de la salida
            Jugador dueno = buscarJugadorPorId(jugadores, salida.getDuenoId());
            if (dueno == null || dueno.getPlayer() == null) {
                continue;
            }
            if (dueno.getPlayer().isIncapacitado()) {
                salida.cancelarCuentaRegresiva();
                continue;
            }
            if (salida.validarCristales()) {
                if (!salida.isEnCuentaRegresiva()) {
                    salida.iniciarCuentaRegresiva(DURACION_CUENTA_SEG);
                } else if (descontarSegundo) {
                    int restante = salida.getCuentaRegresiva() - 1;
                    if (restante <= 0) {
                        return dueno;
                    }
                    salida.iniciarCuentaRegresiva(restante);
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
