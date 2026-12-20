/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

import Interfaces.*;

/**
 * Proyectil que disparan los personajes.
 *
 * @author jesvid
 */
public class Proyectil implements Movimiento, Colision {

    private Posicion posicion;
    private final String direccion;
    private int velocidad;
    private int alcance;
    private int dano;
    private boolean perforante;
    private int recorrido;
    private boolean activo;
    // con esto se sabe quien lo disparo y no se da dano a si mismo
    private final int duenoId;

    public Proyectil(Posicion posicion, String direccion, int velocidad,
                     int alcance, int dano, boolean perforante) {
        this(posicion, direccion, velocidad, alcance, dano, perforante, 0);
    }

    public Proyectil(Posicion posicion, String direccion, int velocidad,
                     int alcance, int dano, boolean perforante, int duenoId) {
        this.posicion = posicion == null ? new Posicion(0, 0) : posicion.copia();
        this.direccion = Player.esDireccionValida(direccion) ? direccion : Player.DIR_DERECHA;
        this.velocidad = Math.max(1, velocidad);
        this.alcance = Math.max(1, alcance);
        this.dano = Math.max(0, dano);
        this.perforante = perforante;
        this.recorrido = 0;
        this.activo = true;
        this.duenoId = duenoId;
    }

    @Override
    public void mover(Posicion destino) {
        if (destino != null) {
            posicion = destino.copia();
        }
    }

    @Override
    public boolean colisionar(Posicion pos) {
        return activo && posicion != null && posicion.equals(pos);
    }

    public void avanzar() {
        if (!activo) {
            return;
        }
        // avanzamos una casilla segun la direccion
        int x = posicion.getX();
        int y = posicion.getY();
        if (Player.DIR_ARRIBA.equals(direccion)) {
            y--;
        } else if (Player.DIR_ABAJO.equals(direccion)) {
            y++;
        } else if (Player.DIR_IZQUIERDA.equals(direccion)) {
            x--;
        } else if (Player.DIR_DERECHA.equals(direccion)) {
            x++;
        }
        posicion.setPosicion(x, y);
        recorrido++;
        if (recorrido > alcance) {
            activo = false;
        }
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public String getDireccion() {
        return direccion;
    }

    public int getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(int velocidad) {
        this.velocidad = Math.max(1, velocidad);
    }

    public int getAlcance() {
        return alcance;
    }

    public void setAlcance(int alcance) {
        this.alcance = Math.max(1, alcance);
    }

    public int getDano() {
        return dano;
    }

    public void setDano(int dano) {
        this.dano = Math.max(0, dano);
    }

    public boolean isPerforante() {
        return perforante;
    }

    public void setPerforante(boolean perforante) {
        this.perforante = perforante;
    }

    public int getRecorrido() {
        return recorrido;
    }

    public boolean isActivo() {
        return activo;
    }

    public int getDuenoId() {
        return duenoId;
    }

    public void desactivar() {
        activo = false;
    }
}
