/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.Posicion;

/**
 * Seto destructible que suelta un power up random al romperse.
 *
 * @author jesvid
 */
public class MuroDesc extends Estructura {

    private int hp;
    private final int hpMax;
    private boolean destruido;
    private boolean bonusSoltado;

    public MuroDesc(Posicion posicion) {
        this(posicion, 30);
    }

    public MuroDesc(Posicion posicion, int hpMax) {
        super(posicion);
        this.hpMax = Math.max(1, hpMax);
        this.hp = this.hpMax;
        this.destruido = false;
        this.bonusSoltado = false;
        this.bloqueaPaso = true;
        this.bloqueaVision = true;
    }

    public void recibirDano(int cantidad) {
        if (destruido || cantidad <= 0) {
            return;
        }
        hp = Math.max(0, hp - cantidad);
        if (hp == 0) {
            destruir();
        }
    }

    public PowerUps destruirYSoltarBonus() {
        return destruirYSoltarBonus(posicion);
    }

    public PowerUps destruirYSoltarBonus(Posicion posicionDrop) {
        if (bonusSoltado) {
            return null;
        }
        bonusSoltado = true;
        destruir();
        Posicion drop = posicionDrop == null ? posicion : posicionDrop;
        // hay 20% de que no suelte nada
        double r = Math.random();
        if (r < 0.20) {
            return null;
        }
        double tipo = Math.random();
        if (tipo < 0.25) {
            return new PocionSalud(drop);
        }
        if (tipo < 0.50) {
            return new PropulsorVelocidad(drop);
        }
        if (tipo < 0.75) {
            return new Supercargador(drop);
        }
        return new Camuflaje(drop);
    }

    public void destruir() {
        hp = 0;
        destruido = true;
        bonusSoltado = true;
        bloqueaPaso = false;
        bloqueaVision = false;
    }

    public boolean isDanado() {
        return !destruido && hp < hpMax;
    }

    public boolean isDestruido() {
        return destruido;
    }

    public int getHp() {
        return hp;
    }

    public int getHpMax() {
        return hpMax;
    }

    @Override
    public boolean colisionar(Posicion pos) {
        return !destruido && super.colisionar(pos);
    }

    @Override
    public String getTipo() {
        if (destruido) {
            return "SUELO";
        }
        return isDanado() ? "SETO_DANADO" : "SETO";
    }
}
