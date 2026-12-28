/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

import Interfaces.*;

import java.util.*;

/**
 * Clase abstracta base de todos los personajes del jugador.
 *
 * @author jesvid
 */
public abstract class Player implements Movimiento, Controlable, Personaje, Colision {

    public static final String DIR_ARRIBA = "ARRIBA";
    public static final String DIR_ABAJO = "ABAJO";
    public static final String DIR_IZQUIERDA = "IZQUIERDA";
    public static final String DIR_DERECHA = "DERECHA";

    public static final long TIEMPO_RESPAWN_MS = 5000L;
    public static final long DURACION_ESCUDO_MS = 5000L;

    private static int siguienteId = 1;

    // Atributos basicos del jugador
    protected int velocidadBase;
    protected int velocidadActual;
    protected Posicion posicion;
    protected Posicion spawnPoint;
    protected int hp;
    protected int hpMax;
    protected int cristales;

    // Atributos de estado
    protected boolean invisible;
    protected boolean incapacitado;
    protected int brillo;
    protected long cooldownBaseMs = 5000L;
    protected long cooldownInicioMs = -1L;
    protected long tiempoMuerteMs = -1L;
    protected long paralizadoHastaMs = 0L;
    protected long ultimoPasoMs = -10000L;

    // Efectos temporales (power ups y paralisis)
    protected long propulsorHastaMs = 0L;
    protected int incrementoPropulsor = 0;
    protected long supercargadoHastaMs = 0L;
    protected long camuflajeHastaMs = 0L;

    protected int duenoId = siguienteId++;
    protected String tipo = "Player";
    protected String direccion = DIR_ABAJO;

    // Cosas generadas en un ciclo que despues recoge el Laberinto
    protected final List<Proyectil> proyectilesPendientes = new ArrayList<>();
    protected final List<Trampa> trampasPendientes = new ArrayList<>();
    protected final List<Cristal> cristalesDerramadosPendientes = new ArrayList<>();

    protected Player() {
        this(6, 100, new Posicion(1, 1));
    }

    public Player(int velocidadBase, int hp, Posicion posicion) {
        this.velocidadBase = Math.max(1, velocidadBase);
        this.velocidadActual = this.velocidadBase;
        this.hpMax = Math.max(1, hp);
        this.hp = this.hpMax;
        this.posicion = posicion == null ? new Posicion(1, 1) : posicion.copia();
        this.spawnPoint = this.posicion.copia();
    }

    // +++++++++++++++++++++++++++++++++++
    // GETTERS
    // +++++++++++++++++++++++++++++++++++

    public int getHp() {
        return hp;
    }

    public int getHpMax() {
        return hpMax;
    }

    public int getCristales() {
        return cristales;
    }

    public int getVelocidadActual() {
        return velocidadActual;
    }

    public int getVelocidadBase() {
        return velocidadBase;
    }

    public int getBrillo() {
        return brillo;
    }

    public int getCooldown() {
        return getCooldownRestante(System.currentTimeMillis());
    }

    public int getCooldownRestante() {
        return getCooldownRestante(System.currentTimeMillis());
    }

    public int getCooldownRestante(long ahoraMs) {
        if (cooldownBaseMs <= 0L || cooldownInicioMs < 0L) {
            return 0;
        }
        if (isSupercargado(ahoraMs)) {
            return 0;
        }
        long transcurrido = Math.max(0L, ahoraMs - cooldownInicioMs);
        long restante = cooldownBaseMs - transcurrido;
        if (restante <= 0L) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, restante);
    }

    public Posicion getPosicion() {
        return posicion == null ? null : posicion.copia();
    }

    public Posicion getSpawnPoint() {
        return spawnPoint == null ? null : spawnPoint.copia();
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTipo() {
        return tipo;
    }

    public int getDuenoId() {
        return duenoId;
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

    public void setHp(int hp) {
        setHp(hp, System.currentTimeMillis());
    }

    public void setHp(int hp, long ahoraMs) {
        this.hp = Math.max(0, Math.min(hpMax, hp));
        // si baja a 0 muere de una vez
        if (this.hp == 0 && !incapacitado) {
            morir(ahoraMs);
        }
    }

    public void setCristales(int cristales) {
        setCristales(cristales, System.currentTimeMillis());
    }

    public void setCristales(int cristales, long ahoraMs) {
        this.cristales = Math.max(0, cristales);
        recalcularVelocidad(ahoraMs);
    }

    public void setVelocidadBase(int velocidadBase) {
        this.velocidadBase = Math.max(1, velocidadBase);
        recalcularVelocidad();
    }

    public void setBrillo(int brillo) {
        this.brillo = Math.max(0, brillo);
    }

    public void setCooldown(long cooldownMs) {
        this.cooldownBaseMs = Math.max(0L, cooldownMs);
        if (this.cooldownBaseMs == 0L) {
            cooldownInicioMs = -1L;
        }
    }

    public void setPosicion(Posicion posicion) {
        if (posicion != null) {
            this.posicion = posicion.copia();
        }
    }

    public void setSpawnPoint(Posicion spawnPoint) {
        if (spawnPoint != null) {
            this.spawnPoint = spawnPoint.copia();
        }
    }

    public void setIncapacitado(boolean incapacitado) {
        setIncapacitado(incapacitado, System.currentTimeMillis());
    }

    public void setIncapacitado(boolean incapacitado, long ahoraMs) {
        if (this.incapacitado == incapacitado) {
            return;
        }
        this.incapacitado = incapacitado;
        if (incapacitado) {
            if (tiempoMuerteMs < 0L) {
                tiempoMuerteMs = Math.max(0L, ahoraMs);
            }
        } else {
            tiempoMuerteMs = -1L;
        }
    }

    public void setInvisible(boolean invisible) {
        this.invisible = invisible;
    }

    public void setDuenoId(int duenoId) {
        this.duenoId = duenoId;
    }

    public void setDireccion(String direccion) {
        if (esDireccionValida(direccion)) {
            this.direccion = direccion;
        }
    }

    public static boolean esDireccionValida(String direccion) {
        return DIR_ARRIBA.equals(direccion) || DIR_ABAJO.equals(direccion)
                || DIR_IZQUIERDA.equals(direccion) || DIR_DERECHA.equals(direccion);
    }

    // +++++++++++++++++++++++++++++++++++
    // INTERFACES
    // +++++++++++++++++++++++++++++++++++

    @Override
    public boolean colisionar(Posicion pos) {
        return pos != null && posicion != null && posicion.equals(pos);
    }

    @Override
    public void mover(Posicion pos) {
        if (pos != null && !incapacitado) {
            setPosicion(pos);
        }
    }

    @Override
    public void teclado() {
        moverEnDireccion(direccion);
    }

    public boolean moverEnDireccion(String nuevaDireccion) {
        return moverEnDireccion(nuevaDireccion, System.currentTimeMillis());
    }

    public boolean moverEnDireccion(String nuevaDireccion, long ahoraMs) {
        if (!esDireccionValida(nuevaDireccion)) {
            return false;
        }
        this.direccion = nuevaDireccion;
        // si esta muerto o paralizado no se mueve
        if (!puedeActuar(ahoraMs)) {
            return false;
        }
        mover(celdaSiguiente());
        return true;
    }

    // +++++++++++++++++++++++++++++++++++
    // COMBATE
    // +++++++++++++++++++++++++++++++++++

    @Override
    public void ataque() {
        ataque(System.currentTimeMillis());
    }

    public void ataque(long ahoraMs) {
        if (!puedeActuar(ahoraMs)) {
            return;
        }
        Proyectil proyectil = disparar(ahoraMs);
        if (proyectil != null) {
            registrarProyectilPendiente(proyectil);
        }
    }

    /**
     * Alias conservado del metodo original del proyecto.
     */
    public void Atacar() {
        ataque();
    }

    @Override
    public void recibirDano(int cantidad) {
        recibirDano(cantidad, System.currentTimeMillis());
    }

    public void recibirDano(int cantidad, long ahoraMs) {
        if (cantidad <= 0 || incapacitado) {
            return;
        }
        // primero el escudo del tanque y despues la vida
        int restante = absorberDanoConEscudos(cantidad, ahoraMs);
        if (restante <= 0) {
            return;
        }
        hp -= restante;
        if (hp <= 0) {
            morir(ahoraMs);
        }
    }

    private void morir(long ahoraMs) {
        hp = 0;
        incapacitado = true;
        tiempoMuerteMs = Math.max(0L, ahoraMs);
        limpiarEfectosTemporales();
        invisible = false;
        paralizadoHastaMs = 0L;
        ultimoPasoMs = -10000L;
        cooldownInicioMs = -1L;
        // al morir suelta todos los cristales que tenia
        cristalesDerramadosPendientes.addAll(derramarCristales(ahoraMs));
        limpiarEscudosAlMorir();
    }

    public int absorberDanoConEscudos(int cantidad) {
        return absorberDanoConEscudos(cantidad, System.currentTimeMillis());
    }

    public int absorberDanoConEscudos(int cantidad, long ahoraMs) {
        return cantidad;
    }

    public void limpiarEscudosAlMorir() {
    }

    public boolean isEscudoActivo() {
        return isEscudoActivo(System.currentTimeMillis());
    }

    public boolean isEscudoActivo(long ahoraMs) {
        return false;
    }

    public int getAbsorcionEscudo() {
        return getAbsorcionEscudo(System.currentTimeMillis());
    }

    public int getAbsorcionEscudo(long ahoraMs) {
        return 0;
    }

    public abstract void habilidad(long ahoraMs);

    public boolean habilidadDisponible() {
        return habilidadDisponible(System.currentTimeMillis());
    }

    public boolean habilidadDisponible(long ahoraMs) {
        return puedeActuar(ahoraMs) && getCooldownRestante(ahoraMs) <= 0;
    }

    public void iniciarCooldownHabilidad() {
        iniciarCooldownHabilidad(System.currentTimeMillis());
    }

    public void iniciarCooldownHabilidad(long ahoraMs) {
        cooldownInicioMs = cooldownBaseMs > 0L ? Math.max(0L, ahoraMs) : -1L;
    }

    public Proyectil disparar() {
        return disparar(System.currentTimeMillis());
    }

    public Proyectil disparar(long ahoraMs) {
        if (!puedeActuar(ahoraMs)) {
            return null;
        }
        return new Proyectil(celdaSiguiente(), direccion, velocidadActual + 2, 10, 10, false, duenoId);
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
        // calcula la celda de adelante segun la direccion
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
        return puedeActuar(System.currentTimeMillis());
    }

    public boolean puedeActuar(long ahoraMs) {
        return !incapacitado && !estaParalizado(ahoraMs);
    }

    public long getIntervaloPasoMs() {
        return Math.max(70L, 1200L / Math.max(1, velocidadActual));
    }

    public boolean puedeMoverse(long ahoraMs) {
        if (ahoraMs < ultimoPasoMs) {
            return true;
        }
        return (ahoraMs - ultimoPasoMs) >= getIntervaloPasoMs();
    }

    public void registrarPaso(long ahoraMs) {
        this.ultimoPasoMs = ahoraMs;
    }

    // +++++++++++++++++++++++++++++++++++
    // CRISTALES, VELOCIDAD Y RESPAWN
    // +++++++++++++++++++++++++++++++++++

    public void recolectarCristal(Cristal cristal) {
        if (cristal == null || incapacitado) {
            return;
        }
        if (colisionar(cristal.getPosicion())) {
            cristal.modificar(this);
        }
    }

    public void agregarCristal(int valor) {
        agregarCristal(valor, System.currentTimeMillis());
    }

    public void agregarCristal(int valor, long ahoraMs) {
        if (valor <= 0) {
            return;
        }
        cristales += valor;
        if (!isCamuflajeActivo(ahoraMs)) {
            brillo += valor;
        }
        recalcularVelocidad(ahoraMs);
    }

    public void curar(int cantidad) {
        if (cantidad <= 0 || incapacitado) {
            return;
        }
        hp = Math.min(hpMax, hp + cantidad);
    }

    public void recalcularVelocidad() {
        recalcularVelocidad(System.currentTimeMillis());
    }

    public void recalcularVelocidad(long ahoraMs) {
        // cada cristal pesa un poco, el propulsor da un bono
        int reduccion = (int) Math.ceil((cristales * velocidadBase) / 20.0);
        int bono = isPropulsorActivo(ahoraMs) ? incrementoPropulsor : 0;
        velocidadActual = Math.max(1, velocidadBase + bono - reduccion);
    }

    public List<Cristal> derramarCristales() {
        return derramarCristales(System.currentTimeMillis());
    }

    public List<Cristal> derramarCristales(long ahoraMs) {
        List<Cristal> derramados = new ArrayList<>();
        if (cristales <= 0) {
            return derramados;
        }
        int cantidad = cristales;
        // los tira alrededor de la posicion donde murio
        for (int i = 0; i < cantidad; i++) {
            int dx = (i % 3) - 1;
            int dy = ((i / 3) % 3) - 1;
            Posicion p = new Posicion(posicion.getX() + dx, posicion.getY() + dy);
            derramados.add(new Cristal(p, 1));
        }
        cristales = 0;
        brillo = 0;
        recalcularVelocidad(ahoraMs);
        return derramados;
    }

    public List<Cristal> extraerCristalesDerramados() {
        List<Cristal> copia = new ArrayList<>(cristalesDerramadosPendientes);
        cristalesDerramadosPendientes.clear();
        return copia;
    }

    public void reiniciarEstado(long ahoraMs) {
        hp = hpMax;
        cristales = 0;
        brillo = 0;
        invisible = false;
        incapacitado = false;
        tiempoMuerteMs = -1L;
        cooldownInicioMs = -1L;
        paralizadoHastaMs = 0L;
        ultimoPasoMs = -10000L;
        limpiarEfectosTemporales();
        proyectilesPendientes.clear();
        trampasPendientes.clear();
        cristalesDerramadosPendientes.clear();
        recalcularVelocidad(ahoraMs);
        limpiarEscudosAlMorir();
    }

    public void respawn() {
        respawnEn(System.currentTimeMillis());
    }

    public boolean respawnEn(long ahoraMs) {
        if (!incapacitado) {
            return false;
        }
        long muerte = tiempoMuerteMs < 0L ? ahoraMs : tiempoMuerteMs;
        // hay que esperar los 5 segundos de respawn
        if (ahoraMs - muerte < TIEMPO_RESPAWN_MS) {
            return false;
        }
        // si ya pasaron 5 segundos se devuelve al spawn
        hp = hpMax;
        incapacitado = false;
        tiempoMuerteMs = -1L;
        invisible = false;
        brillo = 0;
        cristales = 0;
        cooldownInicioMs = -1L;
        paralizadoHastaMs = 0L;
        ultimoPasoMs = -10000L;
        limpiarEfectosTemporales();
        cristalesDerramadosPendientes.clear();
        posicion = spawnPoint == null ? new Posicion(1, 1) : spawnPoint.copia();
        recalcularVelocidad(ahoraMs);
        limpiarEscudosAlMorir();
        return true;
    }

    public long getTiempoRestanteRespawnMs() {
        return getTiempoRestanteRespawnMs(System.currentTimeMillis());
    }

    public long getTiempoRestanteRespawnMs(long ahoraMs) {
        if (!incapacitado || tiempoMuerteMs < 0L) {
            return 0L;
        }
        long transcurrido = Math.max(0L, ahoraMs - tiempoMuerteMs);
        return Math.max(0L, TIEMPO_RESPAWN_MS - transcurrido);
    }

    // +++++++++++++++++++++++++++++++++++
    // EFECTOS TEMPORALES Y PARALISIS
    // +++++++++++++++++++++++++++++++++++

    public void actualizarEfectos() {
        actualizarEfectos(System.currentTimeMillis());
    }

    public void actualizarEfectos(long ahoraMs) {
        // revisa si ya se acabo el tiempo de cada efecto
        if (camuflajeHastaMs > 0L && ahoraMs >= camuflajeHastaMs) {
            camuflajeHastaMs = 0L;
            invisible = false;
            brillo = cristales;
        }
        if (propulsorHastaMs > 0L && ahoraMs >= propulsorHastaMs) {
            propulsorHastaMs = 0L;
            incrementoPropulsor = 0;
            recalcularVelocidad(ahoraMs);
        }
        if (supercargadoHastaMs > 0L && ahoraMs >= supercargadoHastaMs) {
            supercargadoHastaMs = 0L;
        }
        if (cooldownInicioMs >= 0L && !isSupercargado(ahoraMs)
                && ahoraMs - cooldownInicioMs >= cooldownBaseMs) {
            cooldownInicioMs = -1L;
        }
    }

    public void aplicarPropulsor(int incremento, long duracionMs, long ahoraMs) {
        if (incremento <= 0 || duracionMs <= 0L) {
            return;
        }
        if (isPropulsorActivo(ahoraMs)) {
            incrementoPropulsor = Math.max(incrementoPropulsor, incremento);
            propulsorHastaMs = Math.max(propulsorHastaMs, ahoraMs + duracionMs);
        } else {
            incrementoPropulsor = incremento;
            propulsorHastaMs = ahoraMs + duracionMs;
        }
        recalcularVelocidad(ahoraMs);
    }

    public void aplicarSupercargador(long duracionMs, long ahoraMs) {
        if (duracionMs <= 0L) {
            return;
        }
        supercargadoHastaMs = Math.max(supercargadoHastaMs, ahoraMs + duracionMs);
    }

    public void aplicarCamuflaje(long duracionMs, long ahoraMs) {
        if (duracionMs <= 0L) {
            return;
        }
        camuflajeHastaMs = Math.max(camuflajeHastaMs, ahoraMs + duracionMs);
        invisible = true;
        brillo = 0;
    }

    public boolean isPropulsorActivo() {
        return isPropulsorActivo(System.currentTimeMillis());
    }

    public boolean isPropulsorActivo(long ahoraMs) {
        return propulsorHastaMs > 0L && propulsorHastaMs > ahoraMs && incrementoPropulsor > 0;
    }

    public boolean isSupercargado() {
        return isSupercargado(System.currentTimeMillis());
    }

    public boolean isSupercargado(long ahoraMs) {
        return supercargadoHastaMs > 0L && supercargadoHastaMs > ahoraMs;
    }

    public boolean isCamuflajeActivo() {
        return isCamuflajeActivo(System.currentTimeMillis());
    }

    public boolean isCamuflajeActivo(long ahoraMs) {
        return camuflajeHastaMs > 0L && camuflajeHastaMs > ahoraMs;
    }

    private void limpiarEfectosTemporales() {
        propulsorHastaMs = 0L;
        incrementoPropulsor = 0;
        supercargadoHastaMs = 0L;
        camuflajeHastaMs = 0L;
    }

    public void aplicarParalisis(long duracionMs, long ahoraMs) {
        long fin = ahoraMs + Math.max(0L, duracionMs);
        if (fin > paralizadoHastaMs) {
            paralizadoHastaMs = fin;
        }
    }

    public boolean estaParalizado() {
        return estaParalizado(System.currentTimeMillis());
    }

    public boolean estaParalizado(long ahoraMs) {
        return paralizadoHastaMs > 0L && paralizadoHastaMs > ahoraMs;
    }

    public long getTiempoRestanteParalisisMs(long ahoraMs) {
        return Math.max(0L, paralizadoHastaMs - ahoraMs);
    }
}
