package Decorator;

import Jugador_utils.*;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Decorador base de habilidades. Envuelve a otro Player y delega en el todo
 * el estado y comportamiento para que las clases decoradoras solo anadan su
 * efecto especial.
 *
 * @author jesvid
 */
public abstract class HabilidadDecorator extends Player {
    protected Player player;

    public HabilidadDecorator(Player player) {
        super();
        if (player == null) {
            throw new IllegalArgumentException("El jugador envuelto no puede ser nulo");
        }
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public void habilidad() {
        player.habilidad();
    }

    @Override
    public void ataque() {
        player.ataque();
    }

    @Override
    public Proyectil dispara() {
        return player.dispara();
    }

    @Override
    public void recibirDano(int cantidad) {
        player.recibirDano(cantidad);
    }

    @Override
    public int absorberDanoConEscudos(int cantidad) {
        return player.absorberDanoConEscudos(cantidad);
    }

    @Override
    public void limpiarEscudosAlMorir() {
        player.limpiarEscudosAlMorir();
    }

    @Override
    public boolean isEscudoActivo() {
        return player.isEscudoActivo();
    }

    @Override
    public int getAbsorcionEscudo() {
        return player.getAbsorcionEscudo();
    }

    @Override
    public void Mover(Posicion pos) {
        player.Mover(pos);
    }

    @Override
    public boolean Colicionar(Posicion pos) {
        return player.Colicionar(pos);
    }

    @Override
    public void Teclado() {
        player.Teclado();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        player.keyPressed(e);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        player.keyReleased(e);
    }

    @Override
    public void keyTyped(KeyEvent e) {
        player.keyTyped(e);
    }

    @Override
    public void recolectarCristal(Cristal cristal) {
        player.recolectarCristal(cristal);
    }

    @Override
    public void agregarCristal(int valor) {
        player.agregarCristal(valor);
    }

    @Override
    public void recalcularVelocidad() {
        player.recalcularVelocidad();
    }

    @Override
    public List<Cristal> derramarCristales() {
        return player.derramarCristales();
    }

    @Override
    public List<Cristal> extraerCristalesDerramados() {
        return player.extraerCristalesDerramados();
    }

    @Override
    public void Respawn() {
        player.Respawn();
    }

    @Override
    public void respawn() {
        player.respawn();
    }

    @Override
    public boolean respawnEn(long ahoraMs) {
        return player.respawnEn(ahoraMs);
    }

    @Override
    public long getTiempoRestanteRespawnMs() {
        return player.getTiempoRestanteRespawnMs();
    }

    @Override
    public Posicion celdaSiguiente() {
        return player.celdaSiguiente();
    }

    @Override
    public boolean puedeActuar() {
        return player.puedeActuar();
    }

    @Override
    public boolean habilidadDisponible() {
        return player.habilidadDisponible();
    }

    @Override
    public void iniciarCooldownHabilidad() {
        player.iniciarCooldownHabilidad();
    }

    @Override
    public void registrarProyectilPendiente(Proyectil proyectil) {
        player.registrarProyectilPendiente(proyectil);
    }

    @Override
    public void registrarTrampaPendiente(Trampa trampa) {
        player.registrarTrampaPendiente(trampa);
    }

    @Override
    public List<Proyectil> extraerProyectilesGenerados() {
        return player.extraerProyectilesGenerados();
    }

    @Override
    public List<Trampa> extraerTrampasGeneradas() {
        return player.extraerTrampasGeneradas();
    }

    // -------------------- Estado delegado --------------------

    @Override
    public int getHP() {
        return player.getHP();
    }

    @Override
    public int getHp() {
        return player.getHp();
    }

    @Override
    public int getHpMax() {
        return player.getHpMax();
    }

    @Override
    public void setHP(int HP) {
        player.setHP(HP);
    }

    @Override
    public void setHp(int hp) {
        player.setHp(hp);
    }

    @Override
    public int getCristales() {
        return player.getCristales();
    }

    @Override
    public void setCristales(int cristales) {
        player.setCristales(cristales);
    }

    @Override
    public int getVelocidad_actual() {
        return player.getVelocidad_actual();
    }

    @Override
    public int getVelocidadActual() {
        return player.getVelocidadActual();
    }

    @Override
    public void setVelocidad_actual(int velocidad_actual) {
        player.setVelocidad_actual(velocidad_actual);
    }

    @Override
    public int getVelocidad_base() {
        return player.getVelocidad_base();
    }

    @Override
    public int getVelocidadBase() {
        return player.getVelocidadBase();
    }

    @Override
    public void setVelocidad_base(int velocidad_base) {
        player.setVelocidad_base(velocidad_base);
    }

    @Override
    public void setVelocidadBase(int velocidadBase) {
        player.setVelocidadBase(velocidadBase);
    }

    @Override
    public int getBrillo() {
        return player.getBrillo();
    }

    @Override
    public int getResplandor() {
        return player.getResplandor();
    }

    @Override
    public void setBrillo(int brillo) {
        player.setBrillo(brillo);
    }

    @Override
    public int getCooldown() {
        return player.getCooldown();
    }

    @Override
    public void setCooldown(long cooldown) {
        player.setCooldown(cooldown);
    }

    @Override
    public int getCooldownRestante() {
        return player.getCooldownRestante();
    }

    @Override
    public void setCooldownRestante(long cooldownRestante) {
        player.setCooldownRestante(cooldownRestante);
    }

    @Override
    public Posicion getPosicion() {
        return player.getPosicion();
    }

    @Override
    public Posicion getPos() {
        return player.getPos();
    }

    @Override
    public void setPosicion(Posicion posicion) {
        player.setPosicion(posicion);
    }

    @Override
    public void setPos(Posicion posicion) {
        player.setPos(posicion);
    }

    @Override
    public Posicion getRespawn() {
        return player.getRespawn();
    }

    @Override
    public Posicion getSpawnPoint() {
        return player.getSpawnPoint();
    }

    @Override
    public void setRespawn(Posicion respawn) {
        player.setRespawn(respawn);
    }

    @Override
    public void setSpawnPoint(Posicion spawnPoint) {
        player.setSpawnPoint(spawnPoint);
    }

    @Override
    public boolean isInvisible() {
        return player.isInvisible();
    }

    @Override
    public void setInvisible(boolean invisible) {
        player.setInvisible(invisible);
    }

    @Override
    public boolean isIncapacitado() {
        return player.isIncapacitado();
    }

    @Override
    public void setIncapacitado(boolean incapacitado) {
        player.setIncapacitado(incapacitado);
    }

    @Override
    public String getDireccion() {
        return player.getDireccion();
    }

    @Override
    public void setDireccion(String direccion) {
        player.setDireccion(direccion);
    }

    @Override
    public String getTipo() {
        return player.getTipo();
    }
}
