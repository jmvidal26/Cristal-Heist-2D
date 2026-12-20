/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.*;
import Seleccion.Jugador;
import java.util.Collections;

/**
 * Controla la partida en la arena: iniciar, mover, atacar y revisar si alguien gano.
 *
 * @author jesvid
 */
public class ControladorArena {

    private static final long VENTANA_CAMINATA_MS = 220L;

    private final Laberinto arena;
    private final ModoExtraccion modoExtraccion;
    private Jugador jugador;
    private Jugador ganador;
    private long ultimoMovimientoMs;
    private boolean activo;

    public ControladorArena() {
        this(Laberinto.getInstance(), new ModoExtraccion());
    }

    public ControladorArena(Laberinto arena, ModoExtraccion modoExtraccion) {
        this.arena = arena == null ? Laberinto.getInstance() : arena;
        this.modoExtraccion = modoExtraccion == null ? new ModoExtraccion() : modoExtraccion;
        this.ultimoMovimientoMs = 0L;
        this.activo = false;
    }

    public void iniciar(Jugador jugador) {
        this.jugador = jugador;
        this.ganador = null;
        this.ultimoMovimientoMs = 0L;
        this.arena.inicializarArena();
        this.activo = jugador != null && jugador.getPlayer() != null;
        if (activo) {
            // si no hay spawns uso uno por defecto
            Posicion spawn = arena.getSpawns().isEmpty()
                    ? new Posicion(12, 4) : arena.getSpawns().get(0);
            Player player = jugador.getPlayer();
            player.setSpawnPoint(spawn);
            player.setPosicion(spawn);
            player.setDireccion(Player.DIR_ABAJO);
        }
    }

    public void detener() {
        this.activo = false;
    }

    public void actualizar(long ahoraMs) {
        if (!activo || jugador == null || jugador.getPlayer() == null || ganador != null) {
            return;
        }
        Player player = jugador.getPlayer();
        arena.actualizarArena(Collections.singletonList(player), ahoraMs);
        arena.recogerObjetosEnCelda(player, ahoraMs);

        // si el jugador esta en su salida deposita los cristales
        for (Salidas salida : arena.getSalidas()) {
            if (salida.getDuenoId() == jugador.getId()
                    && salida.colisionar(player.getPosicion())) {
                salida.depositarCristales(player);
            }
        }

        // reviso si ya gano
        Jugador vencedor = modoExtraccion.evaluar(
                arena, Collections.singletonList(jugador), ahoraMs);
        if (vencedor != null) {
            ganador = vencedor;
        }
    }

    public boolean mover(String direccion, long ahoraMs) {
        if (!puedeJugar() || jugador.getPlayer() == null) {
            return false;
        }
        boolean movido = arena.moverJugador(jugador.getPlayer(), direccion, ahoraMs);
        if (movido) {
            ultimoMovimientoMs = ahoraMs;
        }
        return movido;
    }

    public void atacar(long ahoraMs) {
        if (!puedeJugar() || jugador.getPlayer() == null) {
            return;
        }
        Player player = jugador.getPlayer();
        if (player.puedeActuar(ahoraMs)) {
            player.ataque();
        }
    }

    public void usarHabilidad(long ahoraMs) {
        if (!puedeJugar() || jugador.getPlayer() == null) {
            return;
        }
        Player player = jugador.getPlayer();
        if (player.habilidadDisponible(ahoraMs)) {
            player.habilidad();
        }
    }

    public boolean estaCaminando(long ahoraMs) {
        return ultimoMovimientoMs > 0L && (ahoraMs - ultimoMovimientoMs) < VENTANA_CAMINATA_MS;
    }

    private boolean puedeJugar() {
        return activo && ganador == null;
    }

    public Laberinto getArena() {
        return arena;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public Player getPlayer() {
        return jugador == null ? null : jugador.getPlayer();
    }

    public Jugador getGanador() {
        return ganador;
    }

    public boolean isActivo() {
        return activo;
    }

    public boolean isPartidaTerminada() {
        return ganador != null;
    }

    public ModoExtraccion getModoExtraccion() {
        return modoExtraccion;
    }
}
