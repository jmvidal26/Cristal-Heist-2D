package Jugador_utils;

import Interfaces.Colision;
import Interfaces.Movimiento;

/**
 * Proyectil basico disparado por los personajes.
 *
 * @author jesvid
 */
public class Proyectil implements Movimiento, Colision {
    private Posicion posicion;
    private final String direccion;
    private int velocidad;
    private int alcance;
    private int dano;
    private boolean perforante;
    private int recorrido;
    private boolean activo;

    public Proyectil(Posicion posicion, String direccion, int velocidad,
                     int alcance, int dano, boolean perforante) {
        this.posicion = posicion == null ? new Posicion(0, 0) : posicion.copia();
        this.direccion = direccion == null ? Player.DIR_DERECHA : direccion;
        this.velocidad = Math.max(1, velocidad);
        this.alcance = Math.max(1, alcance);
        this.dano = Math.max(0, dano);
        this.perforante = perforante;
        this.recorrido = 0;
        this.activo = true;
    }

    @Override
    public void Mover(Posicion destino) {
        if (destino != null) {
            posicion = destino.copia();
        }
    }

    @Override
    public boolean Colicionar(Posicion pos) {
        return activo && posicion != null && posicion.equals(pos);
    }

    public void avanzar() {
        if (!activo) {
            return;
        }
        int x = posicion.getX();
        int y = posicion.getY();
        if (Player.DIR_ARRIBA.equals(direccion)) {
            y--;
        } else if (Player.DIR_ABAJO.equals(direccion)) {
            y++;
        } else if (Player.DIR_IZQUIERDA.equals(direccion)) {
            x--;
        } else if (Player.DIR_DERECHA.equals(direccion)) {
            x++;
        }
        posicion.setPosicion(x, y);
        recorrido++;
        if (recorrido > alcance) {
            activo = false;
        }
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public Posicion getPos() {
        return posicion;
    }

    public String getDireccion() {
        return direccion;
    }

    public int getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(int velocidad) {
        this.velocidad = Math.max(1, velocidad);
    }

    public int getAlcance() {
        return alcance;
    }

    public void setAlcance(int alcance) {
        this.alcance = Math.max(1, alcance);
    }

    public int getDano() {
        return dano;
    }

    public void setDano(int dano) {
        this.dano = Math.max(0, dano);
    }

    public boolean isPerforante() {
        return perforante;
    }

    public void setPerforante(boolean perforante) {
        this.perforante = perforante;
    }

    public int getRecorrido() {
        return recorrido;
    }

    public boolean isActivo() {
        return activo;
    }

    public void desactivar() {
        activo = false;
    }
}
