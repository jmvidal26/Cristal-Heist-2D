/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.*;

/**
 * Power up que cura vida.
 *
 * @author jesvid
 */
public class PocionSalud extends PowerUps {

    private final int curacion;

    public PocionSalud(Posicion posicion) {
        this(posicion, 35);
    }

    public PocionSalud(Posicion posicion, int curacion) {
        super(posicion, 0);
        this.curacion = Math.max(1, curacion);
    }

    @Override
    public void modificar(Player player, long ahoraMs) {
        if (recogido || player == null || player.isIncapacitado()) {
            return;
        }
        // cura y se marca como usado
        player.curar(curacion);
        marcarRecogido();
    }

    @Override
    public String getNombreSprite() {
        return "pu_salud";
    }
}
