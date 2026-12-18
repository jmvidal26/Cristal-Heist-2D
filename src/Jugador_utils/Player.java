/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;
import Interfaces.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.Timer;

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
    protected final int HP_MAX = 100;

    //Atributos de estado
    protected boolean invisible;
    protected boolean incapacitado;
    protected int brillo;
    protected final long cooldown = 5000;
    protected long cooldownAux =0;

    //Tiempo
    private long tiempoMuerte = 0;
    private final long TIEMPO_RESPAWN = 9000;


    public Player(int velocidad, int HP, Posicion posicion) {
        this.velocidad = velocidad;
        this.HP = HP;
        this.posicion = posicion;
    }


    //+++++++++++++++++++++++++++++++++++
    //               GETTERS
    //+++++++++++++++++++++++++++++++++++
    public int getHP() { 
        return HP; }

    public int getCristales() { 
        return cristales; }

    public int getVelocidad_actual() {
        return velocidad_actual; }

    public int getVelocidad_base() { 
        return velocidad_base; }

    public int getBrillo() { 
        return brillo; }

    public int getCooldown() { 
        return cooldown; }

    public int getCooldownRestante() { 
        return cooldownRestante; }

    public Posicion getPosicion() { 
        return posicion; }

    public Posicion getRespawn() { 
        return respawn; }

    public boolean isInvisible() { 
        return invisible; }

    public boolean isIncapacitado() { 
        return incapacitado; }



    
    
    //+++++++++++++++++++++++++++++++++++
    //              SETTERS
    //+++++++++++++++++++++++++++++++++++
    public void setHP(int HP) { this.HP = HP; }
    public void setCristales(int cristales) { this.cristales = cristales; }
    public void setVelocidad_actual(int velocidad_actual) { this.velocidad_actual = velocidad_actual; }
    public void setVelocidad_base(int velocidad_base) { this.velocidad_base = velocidad_base; }
    public void setBrillo(int brillo) { this.brillo = brillo; }
    public void setCooldown(int cooldown) { this.cooldown = cooldown; }
    public void setCooldownRestante(int cooldownRestante) { this.cooldownRestante = cooldownRestante; }
    public void setPosicion(Posicion posicion) { this.posicion = posicion; }
    public void setRespawn(Posicion respawn) { this.respawn = respawn; }
    public void setIncapacitado(boolean incapacitado) { this.incapacitado = incapacitado; }



    //+++++++++++++++++++++++++++++++++++
    //            INTERFACES
    //+++++++++++++++++++++++++++++++++++

    @Override
    public boolean Colision(Posicion pos){
        if (pos.x =! 0 || pos.y =! 0){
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

    //Pelea
    @Override
    public void RecibirDano(int cantidad) {
        if (invisible) return;
        if (HP == 0) return;
        HP -= cantidad;
        if (HP < 0) {
            HP = 0;
            incapacitado = true;
        }
    }

    public void Atacar(){
        if (
            Colision(new Posicion(posicion.x, posicion.y - 1))||
            Colision(new Posicion(posicion.x, posicion.y + 1))||
            Colision(new Posicion(posicion.x - 1, posicion.y))||
            Colision(new Posicion(posicion.x + 1, posicion.y))){
                if();//aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaayudaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
        }
        if();
    }


    //========================================
    //           Metodos Propios
    //========================================


    public abstract void Habilidad();
    public abstract Proyectil dispara();

    public void recolectarCristal(Cristal cristal){
        if (Colision(cristal.getPosicion())){
            cristal.modificar(Player player);            
        }
    }

    public void derramarCristales(){
        if (cristales == 0 && HP==0 && incapacitado){
            return;
        }
        if (cristales > 0 && HP==0 && incapacitado){
            Cristal[] cristalesDerramados = new Cristal[cristales];
            for (int i = 0; i < cristalesDerramados.length; i++) {
                cristalesDerramados[i] = new Cristal(posicion, 1);                
            }
            setCristales(0);
        }
    }

    public void Respawn()
    {

        if(incapacitado&&HP==0){
            if (tiempoMuerte == 0) {
                tiempoMuerte = System.currentTimeMillis();
            }

            if (System.currentTimeMillis() - tiempoMuerte >= TIEMPO_RESPAWN) {
                setHP(HP_MAX);
                setIncapacitado(false);
                setPosicion(respawn);
                tiempoMuerte = 0; 
            }
        }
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
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
