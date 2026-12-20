package Jugador_utils;

/**
 *
 * @author jesvid
 */

public class FacSaboteador extends Creator {

    @Override
    public Player crear() {
        return new Saboteador();
    public Player crear() {
        return new Saboteador(new Posicion(0, 0));
    }
}
