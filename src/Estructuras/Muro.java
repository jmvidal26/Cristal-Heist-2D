/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.Posicion;

/**
 * Muro de la arena, no se puede destruir.
 *
 * @author jesvid
 */
public class Muro extends Estructura {

    private final boolean campoEnergia;

    public Muro(Posicion posicion) {
        this(posicion, true, false);
    }

    public Muro(Posicion posicion, boolean bloqueaVision, boolean campoEnergia) {
        super(posicion);
        this.bloqueaPaso = true;
        this.bloqueaVision = bloqueaVision;
        this.campoEnergia = campoEnergia;
    }

    public boolean isCampoEnergia() {
        return campoEnergia;
    }

    @Override
    public String getTipo() {
        return campoEnergia ? "MURO_ENERGIA" : "MURO_FIJO";
    }
}
