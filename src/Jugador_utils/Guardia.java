package Jugador_utils;

import Estructuras.Laberinto;
import Interfaces.Colision;
import Interfaces.Movimiento;
import Interfaces.Personaje;

import java.util.ArrayList;
import java.util.List;

/**
 * Agente de la Paz (Guardia IA). Patrulla la arena usando busqueda de caminos,
 * detecta tributos por campo de vision y por resplandor de cristales, pasa a
 * persecucion aumentando su velocidad, paraliza y dana al contacto.
 *
 * @author jesvid
 */
public class Guardia implements Personaje, Movimiento, Colision {

    public static final String ESTADO_PATRULLAJE = "PATRULLAJE";
    public static final String ESTADO_PERSECUCION = "PERSECUCION";

    private static final long INTERVALO_PATRULLA_MS = 430L;
    private static final long INTERVALO_PERSECUCION_MS = 240L;
    private static final long INTERVALO_GOLPE_MS = 950L;

    private final boolean femenino;
    private String estado;
    private int hp;
    private final int vista;
    private final int velocidadPatrulla;
    private final int velocidadPersecucion;
    private final int dano;
    private Posicion posicion;
    private String direccion;
    private boolean vivo;

    private final List<Posicion> rutaPatrulla;
    private int indicePatrulla;
    private long ultimoPasoMs;
    private long ultimoGolpeMs;
    private boolean enMovimiento;

    public Guardia(Posicion posicion, boolean femenino) {
        this.posicion = posicion == null ? new Posicion(1, 1) : posicion.copia();
        this.femenino = femenino;
        this.estado = ESTADO_PATRULLAJE;
        this.hp = 100;
        this.vista = 5;
        this.velocidadPatrulla = 3;
        this.velocidadPersecucion = 6;
        this.dano = 28;
        this.direccion = Player.DIR_ABAJO;
        this.vivo = true;
        this.rutaPatrulla = new ArrayList<>();
        this.indicePatrulla = 0;
        this.ultimoPasoMs = -10000L;
        this.ultimoGolpeMs = -10000L;
        this.enMovimiento = false;
    }

    public void agregarPuntoPatrulla(Posicion p) {
        if (p != null) {
            rutaPatrulla.add(p.copia());
        }
    }

    public boolean pensar(Laberinto laberinto, List<Player> objetivos, long ahoraMs) {
        enMovimiento = false;
        if (!vivo || laberinto == null) {
            return false;
        }

        Player presa = buscarObjetivoVisible(laberinto, objetivos);
        if (presa != null) {
            estado = ESTADO_PERSECUCION;
        } else {
            estado = ESTADO_PATRULLAJE;
        }

        long intervaloMs = ESTADO_PERSECUCION.equals(estado)
                ? INTERVALO_PERSECUCION_MS
                : INTERVALO_PATRULLA_MS;
        if (ahoraMs - ultimoPasoMs < intervaloMs) {
            return false;
        }
        ultimoPasoMs = ahoraMs;

        if (presa != null) {
            cazar(laberinto, presa, ahoraMs);
            return true;
        }

        if (!rutaPatrulla.isEmpty()) {
            Posicion meta = rutaPatrulla.get(indicePatrulla % rutaPatrulla.size());
            if (posicion.equals(meta)) {
                indicePatrulla = (indicePatrulla + 1) % rutaPatrulla.size();
                meta = rutaPatrulla.get(indicePatrulla);
            }
            Posicion siguiente = laberinto.siguientePasoBFS(posicion, meta);
            if (siguiente != null && !siguiente.equals(posicion)) {
                mover(siguiente);
                return true;
            }
        }
        return false;
    }

    public Player buscarObjetivoVisible(Laberinto laberinto, List<Player> objetivos) {
        if (laberinto == null || objetivos == null) {
            return null;
        }
        Player mejor = null;
        int menorDist = Integer.MAX_VALUE;
        for (Player p : objetivos) {
            if (p == null || p.isIncapacitado() || p.isInvisible()) {
                continue;
            }
            int radioDeteccion = vista + Math.min(7, p.getBrillo());
            int dist = posicion.distanciaManhattan(p.getPosicion());
            if (dist <= radioDeteccion && dist < menorDist) {
                if (laberinto.tieneLineaDeVision(posicion, p.getPosicion())
                        || dist <= 3 + p.getBrillo() / 2) {
                    menorDist = dist;
                    mejor = p;
                }
            }
        }
        return mejor;
    }

    public void cazar(Laberinto laberinto, Player objetivo, long ahoraMs) {
        if (objetivo == null || objetivo.isIncapacitado()) {
            return;
        }
        int dist = posicion.distanciaManhattan(objetivo.getPosicion());
        if (dist <= 1) {
            golpearYParalizar(objetivo, ahoraMs);
            return;
        }
        Posicion siguiente = laberinto.siguientePasoBFS(posicion, objetivo.getPosicion());
        if (siguiente != null && !siguiente.equals(posicion)) {
            mover(siguiente);
            if (posicion.distanciaManhattan(objetivo.getPosicion()) <= 1) {
                golpearYParalizar(objetivo, ahoraMs);
            }
        }
    }

    private void golpearYParalizar(Player objetivo, long ahoraMs) {
        if (ahoraMs - ultimoGolpeMs < INTERVALO_GOLPE_MS) {
            return;
        }
        ultimoGolpeMs = ahoraMs;
        objetivo.recibirDano(dano, ahoraMs);
        if (!objetivo.isIncapacitado()) {
            objetivo.aplicarParalisis(1300L, ahoraMs);
        }
    }

    @Override
    public void mover(Posicion destino) {
        if (destino == null) {
            return;
        }
        int dx = destino.getX() - posicion.getX();
        int dy = destino.getY() - posicion.getY();
        if (Math.abs(dx) >= Math.abs(dy)) {
            if (dx > 0) {
                direccion = Player.DIR_DERECHA;
            } else if (dx < 0) {
                direccion = Player.DIR_IZQUIERDA;
            }
        } else {
            if (dy > 0) {
                direccion = Player.DIR_ABAJO;
            } else if (dy < 0) {
                direccion = Player.DIR_ARRIBA;
            }
        }
        this.posicion = destino.copia();
        this.enMovimiento = true;
    }

    @Override
    public void ataque() {
        // El ataque principal se ejecuta al colisionar en cazar().
    }

    @Override
    public void recibirDano(int cantidad) {
        if (!vivo || cantidad <= 0) {
            return;
        }
        hp = Math.max(0, hp - cantidad);
        if (hp == 0) {
            vivo = false;
            enMovimiento = false;
        }
    }

    @Override
    public boolean colisionar(Posicion pos) {
        return vivo && posicion != null && posicion.equals(pos);
    }

    public boolean isFemenino() {
        return femenino;
    }

    public String getEstado() {
        return estado;
    }

    public int getHp() {
        return hp;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public String getDireccion() {
        return direccion;
    }

    public boolean isVivo() {
        return vivo;
    }

    public boolean isEnMovimiento() {
        return enMovimiento;
    }

    public int getVelocidadPatrulla() {
        return velocidadPatrulla;
    }

    public int getVelocidadPersecucion() {
        return velocidadPersecucion;
    }
}
