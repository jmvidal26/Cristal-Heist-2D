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
        finEscudoMs = ahoraMs + DURACION_ESCUDO_MS;
        iniciarCooldownHabilidad(ahoraMs);
    }

    @Override
    public void actualizarEfectos(long ahoraMs) {
        super.actualizarEfectos(ahoraMs);
        actualizarEscudo(ahoraMs);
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
        return absorberDanoConEscudos(cantidad, System.currentTimeMillis());
    }

    @Override
    public int absorberDanoConEscudos(int cantidad, long ahoraMs) {
        actualizarEscudo(ahoraMs);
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
        return isEscudoActivo(System.currentTimeMillis());
    }

    @Override
    public boolean isEscudoActivo(long ahoraMs) {
        actualizarEscudo(ahoraMs);
        return escudoActivo;
    }

    @Override
    public int getAbsorcionEscudo() {
        return getAbsorcionEscudo(System.currentTimeMillis());
    }

    @Override
    public int getAbsorcionEscudo(long ahoraMs) {
        actualizarEscudo(ahoraMs);
        return absorcionEscudo;
    }
}
