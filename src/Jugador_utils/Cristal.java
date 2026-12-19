package Jugador_utils;

import Interfaces.Colision;

/**
 * Cristal recolectable que aumenta el contador del jugador.
 *
 * @author jesvid
 */
public class Cristal implements Colision {
    private Posicion posicion;
    private int valor;

    public Cristal(Posicion posicion) {
        this(posicion, 1);
    }

    public Cristal(Posicion posicion, int valor) {
        this.posicion = posicion == null ? new Posicion(0, 0) : posicion.copia();
        this.valor = Math.max(1, valor);
    }

    public void modificar(Player player) {
        if (player != null) {
            player.agregarCristal(valor);
        }
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public Posicion getPos() {
        return posicion;
    }

    public void setPosicion(Posicion posicion) {
        if (posicion != null) {
            this.posicion = posicion.copia();
        }
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        this.valor = Math.max(1, valor);
    }

    @Override
    public boolean Colicionar(Posicion pos) {
        return posicion != null && posicion.equals(pos);
    }
}
