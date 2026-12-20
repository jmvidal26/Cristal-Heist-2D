/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.*;

/**
 * Power up que da velocidad temporal.
 *
 * @author jesvid
 */
public class PropulsorVelocidad extends PowerUps {

    private final int incremento;

    public PropulsorVelocidad(Posicion posicion) {
        this(posicion, 4);
    }

    public PropulsorVelocidad(Posicion posicion, int incremento) {
        super(posicion, 5000);
        this.incremento = Math.max(1, incremento);
    }

    @Override
    public void modificar(Player player, long ahoraMs) {
        if (recogido || player == null || player.isIncapacitado()) {
            return;
        }
        // le da un empujon de velocidad al jugador
        player.aplicarPropulsor(incremento, getDuracionMs(), ahoraMs);
        marcarRecogido();
    }

    @Override
    public String getNombreSprite() {
        return "pu_velocidad";
    }
}
