package Jugador_utils;

/**
 *
 * @author jesvid
 */

public class Saboteador extends Player {

    public Saboteador(Posicion spawn) {
        super(6, 90, spawn);
    }

    @Override
    public void Habilidad() {
        if (incapacitado) {
            return;
        }
        // Aquí colocará trampas (0..3) cuando implementemos la clase Trampa
    }
}