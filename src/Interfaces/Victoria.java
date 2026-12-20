/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Interfaces;

import Estructuras.*;
import Seleccion.Jugador;
import java.util.*;

/**
 * Interfaz para revisar si algun jugador ya gano.
 *
 * @author jesvid
 */
public interface Victoria {
    public Jugador evaluar(Laberinto laberinto, List<Jugador> jugadores);
}
