/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Seleccion;

import Excepciones.*;
import Jugador_utils.*;
import java.util.*;

/**
 * Maneja la seleccion de los tributos y crea sus personajes con las fabricas.
 *
 * @author jesvid
 */
public class ModoSeleccion {

    public static final int MAX_TRIBUTOS = 3;

    public static final String CLASE_TIRADOR = "Tirador";
    public static final String CLASE_TANQUE = "Tanque";
    public static final String CLASE_SABOTEADOR = "Saboteador";

    public static final String DEC_NINGUNO = "NINGUNO";
    public static final String DEC_CLON = "CLON";

    private final List<Jugador> tributos;
    private int siguienteId;

    public ModoSeleccion() {
        this.tributos = new ArrayList<>();
        this.siguienteId = 1;
    }

    public Creator obtenerFabrica(String clase) throws DatosInvalidosException {
        if (CLASE_TIRADOR.equalsIgnoreCase(clase)) {
            return new FacTirador();
        }
        if (CLASE_TANQUE.equalsIgnoreCase(clase)) {
            return new FacTanque();
        }
        if (CLASE_SABOTEADOR.equalsIgnoreCase(clase)) {
            return new FacSaboteador();
        }
        throw new DatosInvalidosException("Clase de tributo no reconocida: " + clase);
    }

    public String obtenerDistrito(String clase) {
        if (CLASE_TIRADOR.equalsIgnoreCase(clase)) {
            return "Distrito 12";
        }
        if (CLASE_TANQUE.equalsIgnoreCase(clase)) {
            return "Distrito 4";
        }
        if (CLASE_SABOTEADOR.equalsIgnoreCase(clase)) {
            return "Distrito 7";
        }
        return "Capitolio";
    }

    public Jugador registrarJugador(String nombre, String clase, String decorador)
            throws DatosInvalidosException, ArenaLlenaException {
        if (tributos.size() >= MAX_TRIBUTOS) {
            throw new ArenaLlenaException("La arena del 75th Vasallaje ya tiene 3 tributos.");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new DatosInvalidosException("Debes ingresar el nombre del tributo.");
        }
        // creo el jugador con su fabrica y su personaje
        Creator fabrica = obtenerFabrica(clase);
        Jugador jugador = new Jugador(siguienteId++, nombre.trim());
        jugador.setDistrito(obtenerDistrito(clase));
        jugador.elegirPersonaje(fabrica, decorador);
        jugador.conectarPartida();
        tributos.add(jugador);
        return jugador;
    }

    public void validarPuerto(String textoPuerto) throws DatosInvalidosException {
        if (textoPuerto == null || textoPuerto.trim().isEmpty()) {
            throw new DatosInvalidosException("El puerto no puede estar vacio.");
        }
        int puerto;
        try {
            puerto = Integer.parseInt(textoPuerto.trim());
        } catch (NumberFormatException ex) {
            throw new DatosInvalidosException("El puerto debe ser un numero entre 1 y 65535.");
        }
        if (puerto < 1 || puerto > 65535) {
            throw new DatosInvalidosException("El puerto esta fuera de rango (1 - 65535).");
        }
    }

    public void reiniciar() {
        tributos.clear();
        siguienteId = 1;
    }

    public List<Jugador> getTributos() {
        return new ArrayList<>(tributos);
    }

    public boolean estaCompleta() {
        return tributos.size() >= MAX_TRIBUTOS;
    }
}
