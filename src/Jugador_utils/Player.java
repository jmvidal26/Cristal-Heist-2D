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
    protected long cooldownRestante = 0;

    // Control de disparo y dirección 
    protected long ultimoDisparo = 0;
    protected int dirX = 1;
    protected int dirY = 0;
    protected List<Proyectil> proyectilesActivos = new ArrayList<>();

    //Tiempo de respawn
    private long tiempoMuerte = 0;
    private final long TIEMPO_RESPAWN = 9000;

    // Constructor protegido sin parámetros para HabilidadDecorator
    protected Player() {
    }

    public Player(int velocidad, int HP, Posicion posicion) {
        this.velocidad_base = velocidad;
        this.velocidad_actual = velocidad;
        this.HP_MAX = HP;
        this.HP = HP;
        this.posicion = new Posicion(posicion.getX(), posicion.getY());
        this.respawn = new Posicion(posicion.getX(), posicion.getY());
        this.cristales = 0;
        this.brillo = 0;
        this.invisible = false;
        this.incapacitado = false;
    }

    // +++++++++++++++++++++++++++++++++++
    //              GETTERS
    // +++++++++++++++++++++++++++++++++++
    public int getHP() { return HP; }
    public int getHP_MAX() { return HP_MAX; }
    public int getCristales() { return cristales; }
    public int getVelocidad_actual() { return velocidad_actual; }
    public int getVelocidad_base() { return velocidad_base; }
    public int getBrillo() { return brillo; }
    public long getCooldown() { return cooldown; }
    public long getCooldownRestante() {
        long transcurrido = System.currentTimeMillis() - ultimoDisparo;
        cooldownRestante = Math.max(0, cooldown - transcurrido);
        return cooldownRestante;
    }
    public Posicion getPosicion() { return posicion; }
    public Posicion getRespawn() { return respawn; }
    public boolean isInvisible() { return invisible; }
    public boolean isIncapacitado() { return incapacitado; }
    public List<Proyectil> getProyectilesActivos() { return proyectilesActivos; }

    // +++++++++++++++++++++++++++++++++++
    //              SETTERS
    // +++++++++++++++++++++++++++++++++++
    public void setHP(int HP) { this.HP = Math.min(HP, HP_MAX); }
    public void setCristales(int cristales) {
        this.cristales = Math.max(0, cristales);
        recalcularPesoYBrillo();
    }
    public void setVelocidad_actual(int velocidad_actual) { this.velocidad_actual = velocidad_actual; }
    public void setVelocidad_base(int velocidad_base) { this.velocidad_base = velocidad_base; }
    public void setBrillo(int brillo) { this.brillo = brillo; }
    public void setCooldown(long cooldown) { this.cooldown = cooldown; }
    public void setCooldownRestante(long cooldownRestante) { this.cooldownRestante = Math.max(0, cooldownRestante); }
    public void setPosicion(Posicion posicion) { this.posicion = posicion; }
    public void setRespawn(Posicion respawn) { this.respawn = respawn; }
    public void setInvisible(boolean invisible) { this.invisible = invisible; }
    public void setIncapacitado(boolean incapacitado) { this.incapacitado = incapacitado; }

    // +++++++++++++++++++++++++++++++++++
    //            INTERFACES
    // +++++++++++++++++++++++++++++++++++
    @Override
    public boolean Colisionar(Posicion pos) {
        return this.posicion != null && this.posicion.mismaPosicion(pos);
    }

    @Override
    public void Mover(Posicion pos) {
        if (incapacitado || pos == null || Colisionar(pos)) {
            return;
        }
        this.posicion = pos;
    }

    @Override
    public void Teclado(Component pantalla) {
        pantalla.addKeyListener(this);
        pantalla.setFocusable(true);
        pantalla.requestFocusInWindow();
    }

    @Override
    public void recibirDano(int cantidad) {
        if (invisible || incapacitado || cantidad <= 0) {
            return;
        }
        HP -= cantidad;
        if (HP <= 0) {
            HP = 0;
            incapacitado = true;
            tiempoMuerte = System.currentTimeMillis();
        }
    }

    @Override
    public void ataque() {
        Proyectil p = disparar();
        if (p != null) {
            proyectilesActivos.add(p);
        }
    }

    // ========================================
    //            MÉTODOS PROPIOS
    // ========================================
    public abstract void Habilidad();

    public Proyectil disparar() {
        if (incapacitado) {
            return null;
        }
        long ahora = System.currentTimeMillis();
        if (ultimoDisparo != 0 && (ahora - ultimoDisparo) < cooldown) {
            cooldownRestante = cooldown - (ahora - ultimoDisparo);
            return null;
        }
        ultimoDisparo = ahora;
        cooldownRestante = cooldown;
        return new Proyectil(posicion, 10, 120, 15, false, dirX, dirY);
    }

    public void sumarCristales(int cantidad) {
        if (cantidad <= 0) {
            return;
        }
        this.cristales += cantidad;
        recalcularPesoYBrillo();
    }

    protected void recalcularPesoYBrillo() {
        this.velocidad_actual = Math.max(VELOCIDAD_MINIMA, this.velocidad_base - this.cristales);
        this.brillo = this.cristales * 10;
    }

    public void recolectarCristal(Cristal cristal) {
        if (!incapacitado && cristal != null && cristal.Colisionar(this.posicion)) {
            cristal.modificar(this);
        }
    }

    public List<Cristal> derramarCristales() {
        List<Cristal> cristalesDerramados = new ArrayList<>();
        if (cristales > 0 && HP == 0 && incapacitado) {
            for (int i = 0; i < cristales; i++) {
                cristalesDerramados.add(new Cristal(posicion, 1));
            }
            setCristales(0);
        }
        return cristalesDerramados;
    }

    public void Respawn() {
        if (incapacitado && HP == 0) {
            if (tiempoMuerte == 0) {
                tiempoMuerte = System.currentTimeMillis();
            }
            if (System.currentTimeMillis() - tiempoMuerte >= TIEMPO_RESPAWN) {
                setHP(HP_MAX);
                setIncapacitado(false);
                setPosicion(new Posicion(respawn.getX(), respawn.getY()));
                setCristales(0);
                tiempoMuerte = 0;
            }
        }
    }

    // ========================================
    //            EVENTOS DE TECLADO
    // ========================================
    @Override
    public void keyPressed(KeyEvent e) {
        if (incapacitado) {
            return;
        }
        switch (e.getKeyCode()) {
            case KeyEvent.VK_W -> {
                dirX = 0; dirY = -1;
                Mover(new Posicion(posicion.getX(), posicion.getY() - velocidad_actual));
            }
            case KeyEvent.VK_S -> {
                dirX = 0; dirY = 1;
                Mover(new Posicion(posicion.getX(), posicion.getY() + velocidad_actual));
            }
            case KeyEvent.VK_A -> {
                dirX = -1; dirY = 0;
                Mover(new Posicion(posicion.getX() - velocidad_actual, posicion.getY()));
            }
            case KeyEvent.VK_D -> {
                dirX = 1; dirY = 0;
                Mover(new Posicion(posicion.getX() + velocidad_actual, posicion.getY()));
            }
            case KeyEvent.VK_SPACE -> ataque();
            case KeyEvent.VK_E -> Habilidad();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}
    