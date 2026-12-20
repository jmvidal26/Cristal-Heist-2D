/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package crystalheist2d;

import Estructuras.Laberinto;

/**
 * Entrada principal del juego por consola.
 *
 * @author jesvid
 */
public class CrystalHeist2D {

    public static void main(String[] args) {
        Laberinto arena = Laberinto.getInstance();
        System.out.println("Crystal Heist 2D - modo consola");
        System.out.println("Arena Reloj: " + arena.getColumnas() + "x" + arena.getFilas());
        System.out.println("Guardias: " + arena.getGuardias().size()
                + " | Salidas: " + arena.getSalidas().size());
    }
}
