package Jugador_utils;
import Interfaces.*;

/**
 *
 * @author jesvid
 */

public class FacSaboteador extends Creator{
    
    @Override
    public Player createPlayer() {
        return new Saboteador();
    }
}
