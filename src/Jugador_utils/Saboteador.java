package Jugador_utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Heroe agil que coloca trampas en el mapa. Como maximo puede tener tres
 * trampas colocadas.
 *
 * @author jesvid
 */
public class Saboteador extends Player {

    private final List<Trampa> trampasColocadas;
    private final int maxTrampas;

    public Saboteador() {
        super(10, 90, new Posicion(1, 1));
        this.tipo = "Saboteador";
        this.cooldown = 5000L;
        this.trampasColocadas = new ArrayList<>();
        this.maxTrampas = 3;
    }

    @Override
    public void habilidad() {
        if (!habilidadDisponible() || trampasColocadas.size() >= maxTrampas) {
            return;
        }
        Trampa trampa = new Trampa(celdaSiguiente(), 10, 15);
        trampasColocadas.add(trampa);
        registrarTrampaPendiente(trampa);
        iniciarCooldownHabilidad();
    }

    public List<Trampa> getTrampasColocadas() {
        return new ArrayList<>(trampasColocadas);
    }

    public int getMaxTrampas() {
        return maxTrampas;
    }
}
