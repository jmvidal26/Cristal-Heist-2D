/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

import Interfaces.*;

/**
 * Cristal que se recoge para aumentar el contador del jugador.
 *
 * @author jesvid
 */
public class Cristal implements Colision, Modificador {

    private Posicion posicion;
    private int valor;

    // constructores
    public Cristal(Posicion posicion) {
        this(posicion, 1);
    }

    public Cristal(Posicion posicion, int valor) {
        this.posicion = posicion == null ? new Posicion(0, 0) : posicion.copia();
        this.valor = Math.max(1, valor);
    }

    // le suma los cristales al jugador cuando lo recoge
    @Override
    public void modificar(Player player) {
        if (player != null) {
            player.agregarCristal(valor);
        }
    }

    public void modificar(Player player, long ahoraMs) {
        if (player != null) {
            player.agregarCristal(valor, ahoraMs);
        }
    }

    public Posicion getPosicion() {
        return posicion == null ? null : posicion.copia();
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
    public boolean colisionar(Posicion pos) {
        return posicion != null && posicion.equals(pos);
    }
}
