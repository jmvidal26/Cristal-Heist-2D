/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Interfaces.*;
import Jugador_utils.*;

/**
 * Clase base de los power ups que sueltan los setos.
 *
 * @author jesvid
 */
public abstract class PowerUps implements Modificador, Colision {

    protected Posicion posicion;
    protected int duracionMs;
    protected boolean recogido;

    // guardo la posicion y cuanto dura el efecto
    public PowerUps(Posicion posicion, int duracionMs) {
        this.posicion = posicion == null ? new Posicion(0, 0) : posicion.copia();
        this.duracionMs = Math.max(0, duracionMs);
        this.recogido = false;
    }

    @Override
    public boolean colisionar(Posicion pos) {
        return !recogido && posicion != null && posicion.equals(pos);
    }

    // este es el que usan los objetos que no necesitan saber la hora
    @Override
    public final void modificar(Player player) {
        modificar(player, System.currentTimeMillis());
    }

    public abstract void modificar(Player player, long ahoraMs);

    public abstract String getNombreSprite();

    public Posicion getPosicion() {
        return posicion;
    }

    public int getDuracionMs() {
        return duracionMs;
    }

    public boolean isRecogido() {
        return recogido;
    }

    public void marcarRecogido() {
        this.recogido = true;
    }
}
