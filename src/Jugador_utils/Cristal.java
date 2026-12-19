package Jugador_utils;

@author emmjruiz

import Interfaces.Colision;
import Interfaces.Modificador;

public class Cristal implemets Modificador, Colision {
    private posicion pos;
    private int valor;
    private boolean recolectado;

    public Cristal(Posicion pos, int valor){
        this.pos = new Posicion(pos.getX(), pos.getY());
        this.valor = valor;
        this.recolectado = false;
    }

    @Override
    public void modificar(Player player) {
        if (recolectado || player == null || player.isIncapacitado()) {
            return;
        }
        player.sumarCristales(this.valor);
        this.recolectado = true;
    }

    @Override
    public boolean Colisionar(Posicion otraPos) {
        return !recolectado && pos.mismaPosicion(otraPos);
    }

    public Posicion getPosicion() { return pos; }
    public int getValor() { return valor; }
    public boolean isRecolectado() { return recolectado; }
}