/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

/**
 * Personaje tanque, tiene mas vida y un escudo temporal.
 *
 * @author jesvid
 */
public class Tanque extends Player {

    private boolean escudoActivo;
    private int absorcionEscudo;
    private long finEscudoMs;
    private final int absorcionMaxima = 40;

    public Tanque() {
        super(6, 150, new Posicion(1, 1));
        this.tipo = "Tanque";
        this.cooldownBaseMs = 5000L;
        this.escudoActivo = false;
        this.absorcionEscudo = 0;
        this.finEscudoMs = 0L;
    }

    @Override
    public void habilidad(long ahoraMs) {
        if (!habilidadDisponible(ahoraMs)) {
            return;
        }
        // activa el escudo por 5 segundos
        escudoActivo = true;
        absorcionEscudo = absorcionMaxima;
        finEscudoMs = System.currentTimeMillis() + DURACION_ESCUDO_MS;
        iniciarCooldownHabilidad();
    }

    @Override
    public void actualizarEfectos(long ahoraMs) {
        super.actualizarEfectos(ahoraMs);
        actualizarEscudo(ahoraMs);
    }

    private void actualizarEscudo() {
        actualizarEscudo(System.currentTimeMillis());
    }

    private void actualizarEscudo(long ahoraMs) {
        if (escudoActivo && finEscudoMs > 0L && ahoraMs >= finEscudoMs) {
            escudoActivo = false;
            absorcionEscudo = 0;
            finEscudoMs = 0L;
        }
    }

    @Override
    public int absorberDanoConEscudos(int cantidad) {
        actualizarEscudo();
        if (!escudoActivo || absorcionEscudo <= 0) {
            return cantidad;
        }
        // el escudo aguanta lo que le queda
        int absorbido = Math.min(absorcionEscudo, Math.max(0, cantidad));
        absorcionEscudo -= absorbido;
        if (absorcionEscudo <= 0) {
            absorcionEscudo = 0;
            escudoActivo = false;
            finEscudoMs = 0L;
        }
        return Math.max(0, cantidad - absorbido);
    }

    @Override
    public void limpiarEscudosAlMorir() {
        escudoActivo = false;
        absorcionEscudo = 0;
        finEscudoMs = 0L;
    }

    @Override
    public boolean isEscudoActivo() {
        actualizarEscudo();
        return escudoActivo;
    }

    @Override
    public int getAbsorcionEscudo() {
        actualizarEscudo();
        return absorcionEscudo;
    }
}
