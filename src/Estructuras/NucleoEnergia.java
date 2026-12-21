/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.Cristal;
import Jugador_utils.Posicion;

/**
 * Cornucopia del centro, genera cristales cada cierto tiempo.
 *
 * @author jesvid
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
        // genera un cristal en el destino o donde esta la cornucopia
        ultimaGeneracionMs = System.currentTimeMillis();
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
