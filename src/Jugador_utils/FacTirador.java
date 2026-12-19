package Jugador_utils;

/**
 * Fabrica concreta de Tiradores.
 *
 * @author jesvid
 */
public class FacTirador extends Creator {

    @Override
    public Player crear() {
        return new Tirador();
    }
}
