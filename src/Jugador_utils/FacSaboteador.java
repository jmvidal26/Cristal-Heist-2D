/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

/**
 * Fabrica de saboteadores.
 *
 * @author jesvid
 */
public class FacSaboteador extends Creator {

    @Override
    public Player crear() {
        return new Saboteador();
    }
}
