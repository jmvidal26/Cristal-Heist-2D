/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

import Interfaces.*;

/**
 * Trampa que deja el saboteador.
 *
 * @author jesvid
 */
public class Trampa implements Colision {

    private Posicion posicion;
    private int hp;
    private int dano;
    private boolean activa;
    private String tipo;
    private int duenoId;

    public Trampa() {
        this(new Posicion(0, 0), 10, 15);
    }

    public Trampa(Posicion posicion) {
        this(posicion, 10, 15);
    }

    public Trampa(Posicion posicion, int hp, int dano) {
        this.posicion = posicion == null ? new Posicion(0, 0) : posicion.copia();
        this.hp = Math.max(0, hp);
        this.dano = Math.max(0, dano);
        this.activa = true;
        this.tipo = "Trampa";
        this.duenoId = 0;
    }

    public void activar(Personaje objetivo) {
        activar(objetivo, System.currentTimeMillis());
    }

    public void activar(Personaje objetivo, long ahoraMs) {
        if (!activa || objetivo == null) {
            return;
        }
        // si es un jugador le paso la hora para que el dano sea controlado
        if (objetivo instanceof Player jugador) {
            jugador.recibirDano(dano, ahoraMs);
        } else {
            objetivo.recibirDano(dano);
        }
        hp = 0;
        activa = false;
    }

    @Override
    public boolean colisionar(Posicion pos) {
        return activa && posicion != null && posicion.equals(pos);
    }

    public Posicion getPosicion() {
        return posicion == null ? null : posicion.copia();
    }

    public void setPosicion(Posicion posicion) {
        if (posicion != null) {
            this.posicion = posicion.copia();
        }
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, hp);
    }

    public int getDano() {
        return dano;
    }

    public void setDano(int dano) {
        this.dano = Math.max(0, dano);
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        if (tipo != null) {
            this.tipo = tipo;
        }
    }

    public int getDuenoId() {
        return duenoId;
    }

    public void setDuenoId(int duenoId) {
        this.duenoId = duenoId;
    }
}
