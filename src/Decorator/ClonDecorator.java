package Decorator;

import Jugador_utils.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Decorador de habilidad que invoca clones alrededor del jugador y despues
 * ejecuta la habilidad original del personaje envuelto.
 *
 * @author jesvid
 */
public class ClonDecorator extends HabilidadDecorator {

    private final int cantidadClones;
    private final int duracionClon;
    private int clonesActivos;
    private final List<Posicion> posicionesClones;

    public ClonDecorator(Player player) {
        this(player, 2, 5000);
    }

    public ClonDecorator(Player player, int cantidadClones, int duracionClon) {
        super(player);
        this.cantidadClones = Math.max(1, cantidadClones);
        this.duracionClon = Math.max(0, duracionClon);
        this.clonesActivos = 0;
        this.posicionesClones = new ArrayList<>();
    }

    @Override
    public void habilidad() {
        if (!habilidadDisponible()) {
            return;
        }
        invocarClones();
        super.habilidad();
    }

    private void invocarClones() {
        clonesActivos = cantidadClones;
        posicionesClones.clear();
        Posicion base = player.getPosicion();
        int[][] offsets = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}};
        for (int i = 0; i < cantidadClones; i++) {
            int[] offset = offsets[i % offsets.length];
            posicionesClones.add(new Posicion(base.getX() + offset[0], base.getY() + offset[1]));
        }
    }

    public int getCantidadClones() {
        return cantidadClones;
    }

    public int getDuracionClon() {
        return duracionClon;
    }

    public int getClonesActivos() {
        return clonesActivos;
    }

    public List<Posicion> getPosicionesClones() {
        return new ArrayList<>(posicionesClones);
    }
}
