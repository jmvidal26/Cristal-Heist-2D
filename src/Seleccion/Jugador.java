/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Seleccion;

import Decorator.ClonDecorator;
import Excepciones.*;
import Jugador_utils.*;

/**
 * Jugador conectado a la partida, guarda su nombre, distrito, clase y su personaje.
 *
 * @author jesvid
 */
public class Jugador {

    private final int id;
    private String nombre;
    private String distrito;
    private String clase;
    private String decorador;
    private Player player;
    private boolean conectado;

    public Jugador(int id, String nombre) {
        this.id = id;
        // si no ponen nombre se queda con el nombre por defecto
        this.nombre = (nombre == null || nombre.trim().isEmpty()) ? "Tributo " + id : nombre.trim();
        this.distrito = "Distrito 12";
        this.clase = ModoSeleccion.CLASE_TIRADOR;
        this.decorador = ModoSeleccion.DEC_NINGUNO;
        this.conectado = false;
    }

    public Player elegirPersonaje(Creator factory, String nombreDecorador) throws DatosInvalidosException {
        if (factory == null) {
            throw new DatosInvalidosException("No se indico una fabrica valida para crear el tributo.");
        }
        Player creado = factory.crear();
        if (creado == null) {
            throw new DatosInvalidosException("La fabrica no pudo instanciar al personaje.");
        }
        this.clase = creado.getTipo();
        this.decorador = (nombreDecorador == null || nombreDecorador.trim().isEmpty())
                ? ModoSeleccion.DEC_NINGUNO : nombreDecorador.trim().toUpperCase(java.util.Locale.ROOT);

        // si pidieron el decorador de clon se envuelve el personaje
        if (ModoSeleccion.DEC_CLON.equals(this.decorador)) {
            this.player = new ClonDecorator(creado);
        } else if (ModoSeleccion.DEC_NINGUNO.equals(this.decorador)) {
            this.player = creado;
        } else {
            throw new DatosInvalidosException("Decorador no reconocido: " + this.decorador);
        }
        this.player.setDuenoId(this.id);
        return this.player;
    }

    public void buscarPartida() {
        this.conectado = false;
    }

    public void conectarPartida() {
        this.conectado = true;
    }

    public void salir() {
        this.conectado = false;
        this.player = null;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre != null && !nombre.trim().isEmpty()) {
            this.nombre = nombre.trim();
        }
    }

    public String getDistrito() {
        return distrito;
    }

    public void setDistrito(String distrito) {
        if (distrito != null && !distrito.trim().isEmpty()) {
            this.distrito = distrito.trim();
        }
    }

    public String getClase() {
        return clase;
    }

    public String getDecorador() {
        return decorador;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isConectado() {
        return conectado;
    }
}
