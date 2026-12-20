/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.*;

/**
 * Power up de camuflaje, deja invisible al jugador por un rato.
 *
 * @author jesvid
 */
public class Camuflaje extends PowerUps {

    public Camuflaje(Posicion posicion) {
        super(posicion, 5000);
    }

    @Override
    public void modificar(Player player, long ahoraMs) {
        if (recogido || player == null || player.isIncapacitado()) {
            return;
        }
        // lo pongo invisible y sin brillo por un rato
        player.aplicarCamuflaje(getDuracionMs(), ahoraMs);
        marcarRecogido();
    }

    @Override
    public String getNombreSprite() {
        return "pu_camuflaje";
    }
}
