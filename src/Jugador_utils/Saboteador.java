/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

import java.util.*;

/**
 * Personaje saboteador, pone trampas en el mapa.
 *
 * @author jesvid
 */
public class Saboteador extends Player {

    private final List<Trampa> trampasColocadas;
    private final int maxTrampas;
    private boolean siguienteEsMuro;

    public Saboteador() {
        super(10, 90, new Posicion(1, 1));
        this.tipo = "Saboteador";
        this.cooldownBaseMs = 5000L;
        this.trampasColocadas = new ArrayList<>();
        this.maxTrampas = 3;
        this.siguienteEsMuro = false;
    }

    @Override
    public void habilidad(long ahoraMs) {
        // primero limpio las trampas que ya no sirven
        purgarTrampasInactivas();
        if (!habilidadDisponible(ahoraMs) || trampasColocadas.size() >= maxTrampas) {
            return;
        }
        Trampa trampa = siguienteEsMuro
                ? new Trampa(celdaSiguiente(), 40, 0)
                : new Trampa(celdaSiguiente(), 10, 15);
        trampa.setTipo(siguienteEsMuro ? "TrampaMuro" : "Trampa");
        siguienteEsMuro = !siguienteEsMuro;
        trampa.setDuenoId(duenoId);
        trampasColocadas.add(trampa);
        registrarTrampaPendiente(trampa);
        iniciarCooldownHabilidad(ahoraMs);
    }

    @Override
    public void reiniciarEstado(long ahoraMs) {
        super.reiniciarEstado(ahoraMs);
        trampasColocadas.clear();
        siguienteEsMuro = false;
    }

    // quito de la lista las trampas que ya se activaron o rompieron
    public void purgarTrampasInactivas() {
        Iterator<Trampa> it = trampasColocadas.iterator();
        while (it.hasNext()) {
            Trampa trampa = it.next();
            if (trampa == null || !trampa.isActiva() || trampa.getHp() <= 0) {
                it.remove();
            }
        }
    }

    public List<Trampa> getTrampasColocadas() {
        purgarTrampasInactivas();
        return new ArrayList<>(trampasColocadas);
    }

    public int getMaxTrampas() {
        return maxTrampas;
    }
}
