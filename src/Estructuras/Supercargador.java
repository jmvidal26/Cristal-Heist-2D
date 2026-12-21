/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.*;

/**
 * Power up que deja la habilidad lista por un rato.
 *
 * @author jesvid
 */
public class Supercargador extends PowerUps {

    public Supercargador(Posicion posicion) {
        super(posicion, 4000);
    }

    @Override
    public void modificar(Player player, long ahoraMs) {
        if (recogido || player == null || player.isIncapacitado()) {
            return;
        }
        // deja la habilidad sin cooldown por un tiempo
        player.aplicarSupercargador(getDuracionMs(), ahoraMs);
        marcarRecogido();
    }

    @Override
    public String getNombreSprite() {
        return "pu_supercargador";
    }
}
