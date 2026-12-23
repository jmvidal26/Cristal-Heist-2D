/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Decorator;

import Jugador_utils.*;
import java.util.*;

/**
 * Decorador que crea clones alrededor del jugador cuando usa la habilidad.
 *
 * @author jesvid
 */
public class ClonDecorator extends HabilidadDecorator {

    private final int cantidadClones;
    private final int duracionClon;
    private int clonesActivos;
    private long expiracionClonesMs;
    private final List<Posicion> posicionesClones;

    public ClonDecorator(Player player) {
        this(player, 2, 5000);
    }

    public ClonDecorator(Player player, int cantidadClones, int duracionClon) {
        super(player);
        this.cantidadClones = Math.max(1, cantidadClones);
        this.duracionClon = Math.max(0, duracionClon);
        this.clonesActivos = 0;
        this.expiracionClonesMs = 0L;
        this.posicionesClones = new ArrayList<>();
    }

    @Override
    public void habilidad(long ahoraMs) {
        habilidadEn(ahoraMs);
    }

    public void habilidadEn(long ahoraMs) {
        if (!habilidadDisponible(ahoraMs)) {
            return;
        }
        invocarClones(ahoraMs);
        super.habilidad(ahoraMs);
    }

    private void invocarClones(long ahoraMs) {
        clonesActivos = cantidadClones;
        // los clones duran hasta este tiempo, despues se quitan
        expiracionClonesMs = ahoraMs + duracionClon;
        posicionesClones.clear();
        Posicion base = player.getPosicion();
        int[][] offsets = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}};
        for (int i = 0; i < cantidadClones; i++) {
            int[] offset = offsets[i % offsets.length];
            posicionesClones.add(new Posicion(base.getX() + offset[0], base.getY() + offset[1]));
        }
    }

    public void actualizarClones(long ahoraMs) {
        // si ya paso el tiempo se borran los clones
        if (clonesActivos > 0 && ahoraMs >= expiracionClonesMs) {
            clonesActivos = 0;
            expiracionClonesMs = 0L;
            posicionesClones.clear();
        }
    }

    @Override
    public void actualizarEfectos() {
        actualizarEfectos(System.currentTimeMillis());
    }

    @Override
    public void actualizarEfectos(long ahoraMs) {
        super.actualizarEfectos(ahoraMs);
        actualizarClones(ahoraMs);
    }

    @Override
    public void reiniciarEstado(long ahoraMs) {
        super.reiniciarEstado(ahoraMs);
        clonesActivos = 0;
        expiracionClonesMs = 0L;
        posicionesClones.clear();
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
