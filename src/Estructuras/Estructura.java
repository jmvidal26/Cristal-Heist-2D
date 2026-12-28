/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Interfaces.Colision;
import Jugador_utils.Posicion;

/**
 * Clase base para las cosas que estan fijas en la arena.
 *
 * @author jesvid
 */
public abstract class Estructura implements Colision {

    protected Posicion posicion;
    protected boolean bloqueaPaso;
    protected boolean bloqueaVision;

    public Estructura(Posicion posicion) {
        this.posicion = posicion == null ? new Posicion(0, 0) : posicion.copia();
        this.bloqueaPaso = true;
        this.bloqueaVision = false;
    }

    @Override
    public boolean colisionar(Posicion pos) {
        return posicion != null && posicion.equals(pos);
    }

    public Posicion getPosicion() {
        return posicion == null ? null : posicion.copia();
    }

    public void setPosicion(Posicion posicion) {
        if (posicion != null) {
            this.posicion = posicion.copia();
        }
    }

    public boolean isBloqueaPaso() {
        return bloqueaPaso;
    }

    public void setBloqueaPaso(boolean bloqueaPaso) {
        this.bloqueaPaso = bloqueaPaso;
    }

    public boolean isBloqueaVision() {
        return bloqueaVision;
    }

    public void setBloqueaVision(boolean bloqueaVision) {
        this.bloqueaVision = bloqueaVision;
    }

    public abstract String getTipo();
}
