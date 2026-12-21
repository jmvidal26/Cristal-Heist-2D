/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

import Interfaces.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase abstracta base de todos los personajes controlados por el jugador.
 * Implementa las interfaces de personaje, movimiento, colision y control.
 *
 * @author jesvid
 */
public abstract class Player implements Movimiento, Controlable, Personaje, Colision, KeyListener {
    public static final String DIR_ARRIBA = "ARRIBA";
    public static final String DIR_ABAJO = "ABAJO";
    public static final String DIR_IZQUIERDA = "IZQUIERDA";
    public static final String DIR_DERECHA = "DERECHA";

    public static final long TIEMPO_RESPAWN_MS = 5000L;
    public static final long DURACION_ESCUDO_MS = 5000L;

    // Atributos basicos del jugador
    protected int velocidad_base;
    protected int velocidad_actual;
    protected Posicion posicion;
    protected Posicion respawn;
    protected int HP;
    protected int cristales;
    protected int HP_MAX;

    // Atributos de estado
    protected boolean invisible;
    protected boolean incapacitado;
    protected int brillo;
    protected long cooldown = 5000L;
    protected long cooldownAux = 0L;
    protected long tiempoMuerte = 0L;
    protected long ultimoMovimientoMs = -10000L;

    protected String tipo = "Player";
    protected String direccion = DIR_ABAJO;
    protected int ultimaTecla = KeyEvent.VK_UNDEFINED;

    protected final List<Proyectil> proyectilesPendientes = new ArrayList<>();
    protected final List<Trampa> trampasPendientes = new ArrayList<>();
    protected final List<Cristal> cristalesDerramadosPendientes = new ArrayList<>();

    protected Player() {
        this(6, 100, new Posicion(1, 1));
    }

    public Player(int velocidad_base, int HP, Posicion posicion) {
        this.velocidad_base = Math.max(1, velocidad_base);
        this.velocidad_actual = this.velocidad_base;
        this.HP_MAX = Math.max(1, HP);
        this.HP = this.HP_MAX;
        this.posicion = posicion == null ? new Posicion(1, 1) : posicion.copia();
        this.respawn = this.posicion.copia();
    }

    // +++++++++++++++++++++++++++++++++++
    // GETTERS
    // +++++++++++++++++++++++++++++++++++
    public int getHP() {
        return HP;
    }

    public int getHp() {
        return HP;
    }

    public int getHpMax() {
        return HP_MAX;
    }

    public int getCristales() {
        return cristales;
    }

    public int getVelocidad_actual() {
        return velocidad_actual;
    }

    public int getVelocidadActual() {
        return velocidad_actual;
    }

    public int getVelocidad_base() {
        return velocidad_base;
    }

    public int getVelocidadBase() {
        return velocidad_base;
    }

    public int getBrillo() {
        return brillo;
    }

    public int getResplandor() {
        return brillo;
    }

    public int getCooldown() {
        return (int) Math.min(Integer.MAX_VALUE, cooldown);
    }

    public int getCooldownRestante() {
        if (cooldownAux <= 0L) {
            return 0;
        }
        long restante = cooldown - (System.currentTimeMillis() - cooldownAux);
        if (restante <= 0L) {
            cooldownAux = 0L;
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, restante);
    }

    public Posicion getPosicion() {
        return posicion == null ? null : posicion.copia();
    }

    public Posicion getPos() {
        return posicion;
    }

    public Posicion getRespawn() {
        return respawn;
    }

    public Posicion getSpawnPoint() {
        return respawn == null  ? null: respawn.copia();
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTipo() {
        return tipo;
    }

    public boolean isInvisible() {
        return invisible;
    }

    public boolean isIncapacitado() {
        return incapacitado;
    }

    // +++++++++++++++++++++++++++++++++++
    // SETTERS
    // +++++++++++++++++++++++++++++++++++
    public void setHP(int HP) {
        this.HP = Math.max(0, Math.min(HP_MAX, HP));
        if (this.HP == 0 && !incapacitado) {
            incapacitado = true;
            tiempoMuerte = System.currentTimeMillis();
        }
    }

    public void setHp(int hp) {
        setHP(hp);
    }

    public void setCristales(int cristales) {
        this.cristales = Math.max(0, cristales);
        recalcularVelocidad();
    }

    public void setVelocidad_actual(int velocidad_actual) {
        this.velocidad_actual = Math.max(1, velocidad_actual);
    }

    public void setVelocidad_base(int velocidad_base) {
        this.velocidad_base = Math.max(1, velocidad_base);
        recalcularVelocidad();
    }

    public void setVelocidadBase(int velocidadBase) {
        setVelocidad_base(velocidadBase);
    }

    public void setBrillo(int brillo) {
        this.brillo = Math.max(0, brillo);
    }

    public void setCooldown(long cooldown) {
        this.cooldown = Math.max(0L, cooldown);
        if (this.cooldown == 0L) {
            cooldownAux = 0L;
        }
    }

    public void setCooldownRestante(long restante) {
        if (restante <= 0L || cooldown <= 0L) {
            cooldownAux = 0L;
        } else {
            cooldownAux = System.currentTimeMillis() - (cooldown - restante);
        }
    }

    public void setPosicion(Posicion posicion) {
        if (posicion != null) {
            this.posicion = posicion.copia();
        }
    }

    public void setPos(Posicion posicion) {
        setPosicion(posicion);
    }

    public void setRespawn(Posicion respawn) {
        if (respawn != null) {
            this.respawn = respawn.copia();
        }
    }

    public void setSpawnPoint(Posicion spawnPoint) {
        setRespawn(spawnPoint);
    }

    public void setIncapacitado(boolean incapacitado) {
        this.incapacitado = incapacitado;
        if (incapacitado && tiempoMuerte == 0L) {
            tiempoMuerte = System.currentTimeMillis();
        }
        if (!incapacitado) {
            tiempoMuerte = 0L;
        }
    }

    public void setInvisible(boolean invisible) {
        this.invisible = invisible;
    }

    public void setDireccion(String direccion) {
        if (DIR_ARRIBA.equals(direccion) || DIR_ABAJO.equals(direccion)
                || DIR_IZQUIERDA.equals(direccion) || DIR_DERECHA.equals(direccion)) {
            this.direccion = direccion;
        }
    }

    // +++++++++++++++++++++++++++++++++++
    // INTERFACES
    // +++++++++++++++++++++++++++++++++++

    /**
     * Indica si la posicion recibida coincide con la posicion actual del personaje.
     */
    @Override
    public boolean Colicionar(Posicion pos) {
        return pos != null && posicion != null && posicion.equals(pos);
    }

    @Override
    public void Mover(Posicion pos) {
        if (pos == null || incapacitado) {
            return;
        }
        this.posicion = pos.copia();
    }

    @Override
    public void Teclado() {
        if (incapacitado || ultimaTecla == KeyEvent.VK_UNDEFINED) {
            return;
        }
        aplicarMovimiento(ultimaTecla);
    }

    private void aplicarMovimiento(int tecla) {
        int x = posicion.getX();
        int y = posicion.getY();
        switch (tecla) {
            case KeyEvent.VK_W -> {
                direccion = DIR_ARRIBA;
                Mover(new Posicion(x, y - velocidad_actual));
            }
            case KeyEvent.VK_S -> {
                direccion = DIR_ABAJO;
                Mover(new Posicion(x, y + velocidad_actual));
            }
            case KeyEvent.VK_A -> {
                direccion = DIR_IZQUIERDA;
                Mover(new Posicion(x - velocidad_actual, y));
            }
            case KeyEvent.VK_D -> {
                direccion = DIR_DERECHA;
                Mover(new Posicion(x + velocidad_actual, y));
            }
            default -> {
            }
        }
    }

    // +++++++++++++++++++++++++++++++++++
    // PELEA
    // +++++++++++++++++++++++++++++++++++
    @Override
    public void ataque() {
        Proyectil proyectil = dispara();
        if (proyectil != null) {
            registrarProyectilPendiente(proyectil);
        }
    }

    /**
     * Alias conservado 
     */
    public void Atacar() {
        ataque();
    }

    @Override
    public void recibirDano(int cantidad) {
        if (cantidad <= 0 || incapacitado) {
            return;
        }
        int restante = absorberDanoConEscudos(cantidad);
        if (restante <= 0) {
            return;
        }
        HP -= restante;
        if (HP <= 0) {
            HP = 0;
            incapacitado = true;
            tiempoMuerte = System.currentTimeMillis();
            invisible = false;
            cristalesDerramadosPendientes.addAll(derramarCristales());
            limpiarEscudosAlMorir();
        }
    }

    /**
     * Gancho para que las subclases con escudo absorban parte del dano.
     * Devuelve el dano que debe aplicarse al HP.
     */
    public int absorberDanoConEscudos(int cantidad) {
        return cantidad;
    }

    public void limpiarEscudosAlMorir() {
    }

    public boolean isEscudoActivo() {
        return false;
    }

    public int getAbsorcionEscudo() {
        return 0;
    }

    // ========================================
    // Metodos Propios
    // ========================================
    public abstract void habilidad();

    /**
     * Alias en mayuscula conservado de la version anterior de Player.
     */
    public void Habilidad() {
        habilidad();
    }

    public boolean habilidadDisponible() {
        return puedeActuar() && getCooldownRestante() <= 0;
    }

    public void iniciarCooldownHabilidad() {
        cooldownAux = System.currentTimeMillis();
    }

    public Proyectil dispara() {
        if (!puedeActuar()) {
            return null;
        }
        return new Proyectil(celdaSiguiente(), direccion, velocidad_actual + 2, 10, 10, false);
    }

    public Proyectil disparar() {
        return dispara();
    }

    public void registrarProyectilPendiente(Proyectil proyectil) {
        if (proyectil != null) {
            proyectilesPendientes.add(proyectil);
        }
    }

    public void registrarTrampaPendiente(Trampa trampa) {
        if (trampa != null) {
            trampasPendientes.add(trampa);
        }
    }

    public List<Proyectil> extraerProyectilesGenerados() {
        List<Proyectil> copia = new ArrayList<>(proyectilesPendientes);
        proyectilesPendientes.clear();
        return copia;
    }

    public List<Trampa> extraerTrampasGeneradas() {
        List<Trampa> copia = new ArrayList<>(trampasPendientes);
        trampasPendientes.clear();
        return copia;
    }

    public Posicion celdaSiguiente() {
        int x = posicion.getX();
        int y = posicion.getY();
        if (DIR_ARRIBA.equals(direccion)) {
            y--;
        } else if (DIR_ABAJO.equals(direccion)) {
            y++;
        } else if (DIR_IZQUIERDA.equals(direccion)) {
            x--;
        } else if (DIR_DERECHA.equals(direccion)) {
            x++;
        }
        return new Posicion(x, y);
    }

    public boolean puedeActuar() {
        return !incapacitado;
    }

    // ========================================
    // CRISTALES, VELOCIDAD Y RESPAWN
    // ========================================
    public void recolectarCristal(Cristal cristal) {
        if (cristal == null || incapacitado) {
            return;
        }
        if (Colicionar(cristal.getPosicion())) {
            cristal.modificar(this);
        }
    }

    public void agregarCristal(int valor) {
        if (valor <= 0) {
            return;
        }
        cristales += valor;
        brillo += valor;
        recalcularVelocidad();
    }

    public void recalcularVelocidad() {
        int reduccion = (int) Math.ceil((cristales * velocidad_base) / 20.0);
        velocidad_actual = Math.max(1, velocidad_base - reduccion);
    }

    /**
     * Derrama los cristales que lleva el personaje y los deja pendientes para
     * que el juego los coloque en el mapa.
     */
    public List<Cristal> derramarCristales() {
        List<Cristal> derramados = new ArrayList<>();
        if (cristales <= 0) {
            return derramados;
        }
        int cantidad = cristales;
        for (int i = 0; i < cantidad; i++) {
            int dx = (i % 3) - 1;
            int dy = ((i / 3) % 3) - 1;
            Posicion p = new Posicion(posicion.getX() + dx, posicion.getY() + dy);
            derramados.add(new Cristal(p, 1));
        }
        cristales = 0;
        brillo = 0;
        recalcularVelocidad();
        return derramados;
    }

    public List<Cristal> extraerCristalesDerramados() {
        List<Cristal> copia = new ArrayList<>(cristalesDerramadosPendientes);
        cristalesDerramadosPendientes.clear();
        return copia;
    }

    public void Respawn() {
        respawn();
    }

    public void respawn() {
        respawnEn(System.currentTimeMillis());
    }

    public boolean respawnEn(long ahoraMs) {
        if (!incapacitado) {
            return false;
        }
        if (tiempoMuerte == 0L) {
            tiempoMuerte = ahoraMs;
            return false;
        }
        if (ahoraMs - tiempoMuerte < TIEMPO_RESPAWN_MS) {
            return false;
        }
        setHP(HP_MAX);
        incapacitado = false;
        tiempoMuerte = 0L;
        invisible = false;
        cooldownAux = 0L;
        ultimaTecla = KeyEvent.VK_UNDEFINED;
        cristales = 0;
        brillo = 0;
        posicion = respawn == null ? new Posicion(1, 1) : respawn.copia();
        recalcularVelocidad();
        limpiarEscudosAlMorir();
        return true;
    }

    public long getTiempoRestanteRespawnMs() {
        if (!incapacitado || tiempoMuerte == 0L) {
            return 0L;
        }
        long transcurrido = System.currentTimeMillis() - tiempoMuerte;
        return Math.max(0L, TIEMPO_RESPAWN_MS - transcurrido);
    }

    // ========================================
    // TECLADO
    // ========================================
    @Override
    public void keyPressed(KeyEvent e) {
        if (e == null || incapacitado) {
            return;
        }
        int tecla = e.getKeyCode();
        switch (tecla) {
            case KeyEvent.VK_W, KeyEvent.VK_A, KeyEvent.VK_S, KeyEvent.VK_D -> {
                ultimaTecla = tecla;
                aplicarMovimiento(tecla);
            }
            case KeyEvent.VK_E, KeyEvent.VK_F -> habilidad();
            default -> {
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}
