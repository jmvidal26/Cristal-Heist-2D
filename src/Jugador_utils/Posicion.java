/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

import java.util.Objects;

/**
 * Posicion en el mapa (x, y).
 *
 * @author jesvid
 */
public class Posicion {
    // coordenadas de la casilla en el mapa
    private int x;
    private int y;

    public Posicion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosicion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // devuelve una posicion nueva igual a esta
    public Posicion copia() {
        return new Posicion(x, y);
    }

    // distancia en cuadritos, sirve para la IA de los guardias
    public int distanciaManhattan(Posicion otra) {
        if (otra == null) {
            return Integer.MAX_VALUE;
        }
        return Math.abs(x - otra.x) + Math.abs(y - otra.y);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Posicion)) {
            return false;
        }
        Posicion otra = (Posicion) obj;
        return x == otra.x && y == otra.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return x + "," + y;
    }
}
