package Jugador_utils;

@author emmjruiz

import Interfaces.Colision;
import Interfaces.Movimiento;
import Interfaces.Personaje;

public class Proyectil implements Movimiento, Colision{
    priuvate Posicion pos;
    private int velocidad;
    private int alcance;
    private int dano;
    private boolean perforante;

    //Atributos 

    private int dirX;
    private int dirY;
    priuvate int distanciaRecorrida;
    private boolean activo;

    public Proyectil (Posicion pos, int velocidad, int alcance, int dano, boolean perforante, int dirX, int dirY){
        this.pos = new Posicion(pos.getX(), pos.getY());
        this.velocidad = velocidad;
        this.alcance = alcance;
        this.dano = dano;
        this.perforante = perforante;
        this.dirX = dirX;
        this.dirY = dirY;
        this.distanciaRecorrida = 0;
        this.activo = true;


    }

    @Override
    public void Mover(Posicion destino){
        if (!activo || destino == null) {
            return;
        }
        this.pos.setPosicion(destino.getX(), destino.getY()); 
    }
    // Mueve el proyectil un paso en su dirección y controla el alcance máximo
    public void avanzar() {
        if (!activo) {
            return;
        }
        int nuevoX = pos.getX() + (dirX * velocidad);
        int nuevoY = pos.getY() + (dirY * velocidad);
        Mover(new Posicion(nuevoX, nuevoY));

        distanciaRecorrida += velocidad;
        if (distanciaRecorrida >= alcance) {
            activo = false;
        }
    }

    @Override
    public boolean Colisionar(Posicion otraPos) {
        return activo && pos.mismaPosicion(otraPos);
    }

    public void impactar(Personaje objetivo) {
        if (!activo || objetivo == null) {
            return;
        }
        objetivo.recibirDano(this.dano);
        if (!perforante) {
            this.activo = false;
        }
    }

    public Posicion getPos() { return pos; }
    public int getVelocidad() { return velocidad; }
    public int getAlcance() { return alcance; }
    public int getDano() { return dano; }
    public boolean isPerforante() { return perforante; }
    public boolean isActivo() { return activo; }
    public void desactivar() { this.activo = false; }
}


