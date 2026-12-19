package Jugador_utils;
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

    public boolean mismaPosicion(Posicion otra){
        if (otra == nuill) {
            return false;
        }
        return this.x == otra.getX() && this.y == otra.getY();
    }

}
