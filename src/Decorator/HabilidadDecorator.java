/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Decorator;

import Jugador_utils.*;
import java.util.*;

/**
 * Decorador base que envuelve a otro jugador y le pasa todo.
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

    // +++++++++++++++++++++++++++++++++++
    // METODOS QUE SE PASAN AL JUGADOR ENVUELTO
    // +++++++++++++++++++++++++++++++++++

    @Override
    public void habilidad(long ahoraMs) {
        player.habilidad(ahoraMs);
    }

    @Override
    public void ataque() {
        player.ataque();
    }

    @Override
    public void ataque(long ahoraMs) {
        player.ataque(ahoraMs);
    }

    @Override
    public Proyectil disparar() {
        return player.disparar();
    }

    @Override
    public Proyectil disparar(long ahoraMs) {
        return player.disparar(ahoraMs);
    }

    @Override
    public void recibirDano(int cantidad) {
        player.recibirDano(cantidad);
    }

    @Override
    public void recibirDano(int cantidad, long ahoraMs) {
        player.recibirDano(cantidad, ahoraMs);
    }

    @Override
    public int absorberDanoConEscudos(int cantidad) {
        return player.absorberDanoConEscudos(cantidad);
    }

    @Override
    public int absorberDanoConEscudos(int cantidad, long ahoraMs) {
        return player.absorberDanoConEscudos(cantidad, ahoraMs);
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
    public boolean isEscudoActivo(long ahoraMs) {
        return player.isEscudoActivo(ahoraMs);
    }

    @Override
    public int getAbsorcionEscudo() {
        return player.getAbsorcionEscudo();
    }

    @Override
    public int getAbsorcionEscudo(long ahoraMs) {
        return player.getAbsorcionEscudo(ahoraMs);
    }

    @Override
    public void mover(Posicion pos) {
        player.mover(pos);
    }

    @Override
    public boolean colisionar(Posicion pos) {
        return player.colisionar(pos);
    }

    @Override
    public void teclado() {
        player.teclado();
    }

    @Override
    public boolean moverEnDireccion(String direccion) {
        return player.moverEnDireccion(direccion);
    }

    @Override
    public boolean moverEnDireccion(String direccion, long ahoraMs) {
        return player.moverEnDireccion(direccion, ahoraMs);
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
    public void agregarCristal(int valor, long ahoraMs) {
        player.agregarCristal(valor, ahoraMs);
    }

    @Override
    public void curar(int cantidad) {
        player.curar(cantidad);
    }

    @Override
    public void recalcularVelocidad() {
        player.recalcularVelocidad();
    }

    @Override
    public void recalcularVelocidad(long ahoraMs) {
        player.recalcularVelocidad(ahoraMs);
    }

    @Override
    public List<Cristal> derramarCristales() {
        return player.derramarCristales();
    }

    @Override
    public List<Cristal> derramarCristales(long ahoraMs) {
        return player.derramarCristales(ahoraMs);
    }

    @Override
    public List<Cristal> extraerCristalesDerramados() {
        return player.extraerCristalesDerramados();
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
    public long getTiempoRestanteRespawnMs(long ahoraMs) {
        return player.getTiempoRestanteRespawnMs(ahoraMs);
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
    public boolean puedeActuar(long ahoraMs) {
        return player.puedeActuar(ahoraMs);
    }

    @Override
    public long getIntervaloPasoMs() {
        return player.getIntervaloPasoMs();
    }

    @Override
    public boolean puedeMoverse(long ahoraMs) {
        return player.puedeMoverse(ahoraMs);
    }

    @Override
    public void registrarPaso(long ahoraMs) {
        player.registrarPaso(ahoraMs);
    }

    @Override
    public boolean habilidadDisponible() {
        return player.habilidadDisponible();
    }

    @Override
    public boolean habilidadDisponible(long ahoraMs) {
        return player.habilidadDisponible(ahoraMs);
    }

    @Override
    public void iniciarCooldownHabilidad() {
        player.iniciarCooldownHabilidad();
    }

    @Override
    public void iniciarCooldownHabilidad(long ahoraMs) {
        player.iniciarCooldownHabilidad(ahoraMs);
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

    @Override
    public int getHp() {
        return player.getHp();
    }

    @Override
    public int getHpMax() {
        return player.getHpMax();
    }

    @Override
    public void setHp(int hp) {
        player.setHp(hp);
    }

    @Override
    public void setHp(int hp, long ahoraMs) {
        player.setHp(hp, ahoraMs);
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
    public void setCristales(int cristales, long ahoraMs) {
        player.setCristales(cristales, ahoraMs);
    }

    @Override
    public int getVelocidadActual() {
        return player.getVelocidadActual();
    }

    @Override
    public int getVelocidadBase() {
        return player.getVelocidadBase();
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
    public void setBrillo(int brillo) {
        player.setBrillo(brillo);
    }

    @Override
    public int getCooldown() {
        return player.getCooldown();
    }

    @Override
    public void setCooldown(long cooldownMs) {
        player.setCooldown(cooldownMs);
    }

    @Override
    public int getCooldownRestante() {
        return player.getCooldownRestante();
    }

    @Override
    public int getCooldownRestante(long ahoraMs) {
        return player.getCooldownRestante(ahoraMs);
    }

    @Override
    public Posicion getPosicion() {
        return player.getPosicion();
    }

    @Override
    public void setPosicion(Posicion posicion) {
        player.setPosicion(posicion);
    }

    @Override
    public Posicion getSpawnPoint() {
        return player.getSpawnPoint();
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
    public void setIncapacitado(boolean incapacitado, long ahoraMs) {
        player.setIncapacitado(incapacitado, ahoraMs);
    }

    @Override
    public void reiniciarEstado(long ahoraMs) {
        player.reiniciarEstado(ahoraMs);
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

    @Override
    public int getDuenoId() {
        return player.getDuenoId();
    }

    @Override
    public void setDuenoId(int duenoId) {
        player.setDuenoId(duenoId);
    }

    @Override
    public void actualizarEfectos() {
        player.actualizarEfectos();
    }

    @Override
    public void actualizarEfectos(long ahoraMs) {
        player.actualizarEfectos(ahoraMs);
    }

    @Override
    public void aplicarPropulsor(int incremento, long duracionMs, long ahoraMs) {
        player.aplicarPropulsor(incremento, duracionMs, ahoraMs);
    }

    @Override
    public void aplicarSupercargador(long duracionMs, long ahoraMs) {
        player.aplicarSupercargador(duracionMs, ahoraMs);
    }

    @Override
    public void aplicarCamuflaje(long duracionMs, long ahoraMs) {
        player.aplicarCamuflaje(duracionMs, ahoraMs);
    }

    @Override
    public boolean isPropulsorActivo() {
        return player.isPropulsorActivo();
    }

    @Override
    public boolean isPropulsorActivo(long ahoraMs) {
        return player.isPropulsorActivo(ahoraMs);
    }

    @Override
    public boolean isSupercargado() {
        return player.isSupercargado();
    }

    @Override
    public boolean isSupercargado(long ahoraMs) {
        return player.isSupercargado(ahoraMs);
    }

    @Override
    public boolean isCamuflajeActivo() {
        return player.isCamuflajeActivo();
    }

    @Override
    public boolean isCamuflajeActivo(long ahoraMs) {
        return player.isCamuflajeActivo(ahoraMs);
    }

    @Override
    public void aplicarParalisis(long duracionMs, long ahoraMs) {
        player.aplicarParalisis(duracionMs, ahoraMs);
    }

    @Override
    public boolean estaParalizado() {
        return player.estaParalizado();
    }

    @Override
    public boolean estaParalizado(long ahoraMs) {
        return player.estaParalizado(ahoraMs);
    }

    @Override
    public long getTiempoRestanteParalisisMs(long ahoraMs) {
        return player.getTiempoRestanteParalisisMs(ahoraMs);
    }
}
