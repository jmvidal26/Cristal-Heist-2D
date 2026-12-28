/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Ui;

import Seleccion.Jugador;
import Red.ProtocoloRed;
import Red.ClienteArena;
import Red.ServidorArena;

/**
 * Clase necesaria para llevar entre pantallas la información de la partida actual
 *
 * @author cmrpuntos
 */

public class SesionPartida {
    
    private Jugador jugadorLocal;
    private boolean esHost;
    private String host;
    private int puerto;
    private String modoJuego;
    private String resultadoFinal;
    private String nombreGanador;
    private ClienteArena cliente = null;
    private ServidorArena servidor = null;

    public SesionPartida(){
        this.jugadorLocal = null;
        this.esHost = false;
        this.host = ProtocoloRed.HOST_DEFECTO;
        this.puerto = ProtocoloRed.PUERTO_DEFECTO;
        this.modoJuego = ProtocoloRed.MODO_EXTRACCION;
        this.resultadoFinal = null;
        this.nombreGanador = null;
    }

    public void cerrarRed() {
    if (cliente != null) {
        cliente.desconectar();
        cliente = null;
    }
    if (servidor != null) {
        servidor.detener();
        servidor = null;
    }
    esHost = false;
    }

    //Getters

    public Jugador getJugadorLocal() {
        return jugadorLocal;
    }

    public boolean getEsHost() {
        return esHost;
    }

    public String getHost() {
        return host;
    }

    public int getPuerto() {
        return puerto;
    }

    public String getModoJuego() {
        return modoJuego;
    }

    public String getResultadoFinal() {
        return resultadoFinal;
    }

    public String getNombreGanador() {
        return nombreGanador;
    }

    public ClienteArena getCliente() {
        return cliente;
    }

    public ServidorArena getServidor() {
        return servidor;
    }

    //Setters

    public void setJugadorLocal(Jugador jugadorLocal) {
        this.jugadorLocal = jugadorLocal;
    }

    public void setEsHost(boolean esHost) {
        this.esHost = esHost;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public void setPuerto(int puerto) {
        this.puerto = puerto;
    }

    public void setModoJuego(String modoJuego) {
        this.modoJuego = modoJuego;
    }

    public void setResultadoFinal(String resultadoFinal) {
        this.resultadoFinal = resultadoFinal;
    }

    public void setNombreGanador(String nombreGanador) {
        this.nombreGanador = nombreGanador;
    }

    public void setCliente(ClienteArena cliente) {
        this.cliente = cliente;
    }

    public void setServidor(ServidorArena servidor) {
        this.servidor = servidor;
    }

}