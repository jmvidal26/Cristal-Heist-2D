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
import Ui.Ventana;
import javax.swing.SwingUtilities;

public class CrystalHeist2D {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Ventana::new);
    }
}