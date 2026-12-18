package Decorator;
import Jugador_utils.*;
import Interfaces.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.Timer;

/**
 *
 * @author jesvid
 */

public abstract class HabilidadDecorator extends Player{
    protected Player player;
    
    public HabilidadDecorator(Player player){
        this.player = player;
    }
    
    @Override
    public void keyPressed(KeyEvent e){
        player.keyPressed(e);
    }

    @Override
    public void keyReleased(KeyEvent e){
        player.keyReleased(e);
    }
}
