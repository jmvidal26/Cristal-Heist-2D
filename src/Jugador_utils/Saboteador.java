package Jugador_utils;
import Interfaces.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.Timer;

/**
 *
 * @author jesvid
 */

public class Saboteador extends Player{
    public Saboteador() {
        super();
    }
    
    @Override
    public void Disparar() {
        
    }

    @Override
    public void habilidad(){
        if (cooldownAux == 0) {
                cooldownAux = System.currentTimeMillis();
                Trampa t = new Trampa();
                t.setPosicion(this.posicion);
            }

            if (System.currentTimeMillis() - cooldownAux >= cooldown) {
                cooldownAux = 0;
            }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (incapacitado) return;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> Mover(new Posicion(posicion.x, posicion.y - velocidad_actual));
            case KeyEvent.VK_S -> Mover(new Posicion(posicion.x, posicion.y + velocidad_actual));
            case KeyEvent.VK_A -> Mover(new Posicion(posicion.x - velocidad_actual, posicion.y));
            case KeyEvent.VK_D -> Mover(new Posicion(posicion.x + velocidad_actual, posicion.y));
            case KeyEvent.VK_F -> habilidad();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
