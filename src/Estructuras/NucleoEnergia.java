package Estructuras;

import Jugador_utils.Cristal;
import Jugador_utils.Posicion;

/**
 * Cornucopia del centro, genera cristales cada cierto tiempo.
 *
 * @author jesvid
 * @author emmjruiz
 */
public class NucleoEnergia extends Estructura {

    private final int intervaloGeneracionMs;
    private long ultimaGeneracionMs;
    private boolean activo;

    public NucleoEnergia(Posicion posicion) {
        this(posicion, 4000);
    }

    public NucleoEnergia(Posicion posicion, int intervaloGeneracionMs) {
        super(posicion);
        this.intervaloGeneracionMs = Math.max(500, intervaloGeneracionMs);
        this.ultimaGeneracionMs = System.currentTimeMillis();
        this.activo = true;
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

    public boolean listoParaGenerar(long ahoraMs) {
        return activo && (ahoraMs - ultimaGeneracionMs) >= intervaloGeneracionMs;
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
        return activo ? "CORNUCOPIA_ABIERTA" : "CORNUCOPIA_CERRADA";
    }
}