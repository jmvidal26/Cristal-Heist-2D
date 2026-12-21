/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Interfaces;

import Jugador_utils.Posicion;

/**
 * Interfaz para saber si algo colisiona con una posicion.
 *
 * @author jesvid
 */
public interface Colision {
    public boolean colisionar(Posicion pos);
}
