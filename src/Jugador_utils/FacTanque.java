package Jugador_utils;

/**
 * Fabrica concreta de Tanques.
 *
 * @author jesvid
 */
public class FacTanque extends Creator {

    @Override
    public Player crear() {
        return new Tanque();
    }
}
