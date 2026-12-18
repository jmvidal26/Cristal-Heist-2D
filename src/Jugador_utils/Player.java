/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;
import Interfaces.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 *
 * @author jesvid
 */
public abstract class Player implements Movimiento, Teclado, Personaje, Colision, KeyListener{
    //Atributos basicos del jugador
    protected int velocidad_base;
    protected int velocidad_actual;
    protected Posicion posicion;
    protected Posicion respawn;
    protected int HP, cristales;

    //Atributos de estado
    protected boolean invisible;
    protected boolean incapacitado;
    protected int brillo;
    protected int cooldown;
    protected int cooldownRestante;


    public Player(int velocidad, int HP, Posicion posicion) {
        this.velocidad = velocidad;
        this.HP = HP;
        this.posicion = posicion;
    }



    //+++++++++++++++++++++++++++++++++++
    //              INTERFACES
    //+++++++++++++++++++++++++++++++++++

    @Override
    public boolean Colision(Posicion pos){
        if (pos.x =! 0 && pos.y =! 0){
            return true;
        }
        return false;
    }
    @Override
    public void Mover(Posicion pos) {
        if (Colision(pos)) return;
        this.posicion = pos;
    }

    @Override
    public void Teclado(Component pantalla) {
        pantalla.addKeyListener(this);
        pantalla.setFocusable(true);
        pantalla.requestFocusInWindow();
    }

    @Override
    public void RecibirDano(int cantidad) {
        if (invisible) return;
        HP -= cantidad;
    }






















    //Metodos privados del teclado
    @Override
    public void keyPressed(KeyEvent e) {
        if (incapacitado) return;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> Mover(new Posicion(posicion.x, posicion.y - velocidad_actual));
            case KeyEvent.VK_S -> Mover(new Posicion(posicion.x, posicion.y + velocidad_actual));
            case KeyEvent.VK_A -> Mover(new Posicion(posicion.x - velocidad_actual, posicion.y));
            case KeyEvent.VK_D -> Mover(new Posicion(posicion.x + velocidad_actual, posicion.y));
            case KeyEvent.VK_E -> habilidad = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_E) {
            habilidad = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
