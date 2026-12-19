package Jugador_utils;

/**
 *
 * @author jesvid
 */

public class FacSaboteador extends Creator {

    @Override
    public Player crear() {
        return new Saboteador();
    }
}
