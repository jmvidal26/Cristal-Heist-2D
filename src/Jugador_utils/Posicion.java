package Jugador_utils;

import java.util.Objects;

/**
 *
 * @author jesvid
 */
public class Posicion {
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

    public Posicion copia() {
        return new Posicion(x, y);
    }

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
