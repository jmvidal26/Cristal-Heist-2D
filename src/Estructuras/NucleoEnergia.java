package Estructuras;

import Jugador_utils.Cristal;
import Jugador_utils.Posicion;

/**
 * Cornucopia / Nucleo de Energia del centro: genera cristales y puede ser
 * destruido por la horda en Modo Supervivencia.
 *
 * @author jesvid
 * @author emmjruiz
 */
public class NucleoEnergia extends Estructura {

    public static final int DEFAULT_HP_MAX = 300;

    private final int intervaloGeneracionMs;
    private long ultimaGeneracionMs;
    private boolean activo;
    private int hp;
    private final int hpMax;

    public NucleoEnergia(Posicion posicion) {
        this(posicion, 4000, DEFAULT_HP_MAX);
    }

    public NucleoEnergia(Posicion posicion, int intervaloGeneracionMs) {
        this(posicion, intervaloGeneracionMs, DEFAULT_HP_MAX);
    }

    public NucleoEnergia(Posicion posicion, int intervaloGeneracionMs, int hpMax) {
        super(posicion);
        this.intervaloGeneracionMs = Math.max(500, intervaloGeneracionMs);
        this.ultimaGeneracionMs = System.currentTimeMillis();
        this.activo = true;
        this.hpMax = Math.max(1, hpMax);
        this.hp = this.hpMax;
        this.bloqueaPaso = true;
        this.bloqueaVision = false;
    }

    public Cristal generarCristal(Posicion destino) {
        return generarCristal(destino, System.currentTimeMillis());
    }

    public Cristal generarCristal(Posicion destino, long ahoraMs) {
        ultimaGeneracionMs = ahoraMs;
        Posicion spawn = destino == null ? posicion.copia() : destino.copia();
        return new Cristal(spawn, 1);
    }

    public void sincronizarGeneracion(long ahoraMs) {
        this.ultimaGeneracionMs = ahoraMs;
    }

    public boolean listoParaGenerar(long ahoraMs) {
        if (ahoraMs < ultimaGeneracionMs) {
            ultimaGeneracionMs = ahoraMs;
        }
        return activo && !isDestruido() && (ahoraMs - ultimaGeneracionMs) >= intervaloGeneracionMs;
    }

    public void recibirDano(int cantidad) {
        if (!activo || cantidad <= 0 || isDestruido()) {
            return;
        }
        hp = Math.max(0, hp - cantidad);
        if (hp == 0) {
            activo = false;
        }
    }

    public void restaurar() {
        this.hp = this.hpMax;
        this.activo = true;
    }

    public boolean isDestruido() {
        return hp <= 0;
    }

    public int getHp() {
        return hp;
    }

    public int getHpMax() {
        return hpMax;
    }

    public int getIntervaloGeneracionMs() {
        return intervaloGeneracionMs;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    @Override
    public String getTipo() {
        if (isDestruido()) {
            return "CORNUCOPIA_DESTRUIDA";
        }
        return activo ? "CORNUCOPIA_ABIERTA" : "CORNUCOPIA_CERRADA";
    }
}