package Jugador_utils;

import Interfaces.Colision;
import Interfaces.Personaje;

/**
 * Trampa colocada en el mapa por el Saboteador.
 *
 * @author jesvid
 */
public class Trampa implements Colision {
    private Posicion posicion;
    private int hp;
    private int dano;
    private boolean activa;
    private String tipo;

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
    }

    public void activar(Personaje objetivo) {
        if (!activa || objetivo == null) {
            return;
        }
        objetivo.recibirDano(dano);
        hp = 0;
        activa = false;
    }

    @Override
    public boolean Colicionar(Posicion pos) {
        return activa && posicion != null && posicion.equals(pos);
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public Posicion getPos() {
        return posicion;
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
}
