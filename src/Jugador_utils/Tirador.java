/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Jugador_utils;

/**
 * Personaje tirador, dispara mas fuerte con su habilidad.
 *
 * @author jesvid
 */
public class Tirador extends Player {

    public Tirador() {
        super(8, 100, new Posicion(1, 1));
        this.tipo = "Tirador";
        this.cooldownBaseMs = 3000L;
    }

    @Override
    public void habilidad(long ahoraMs) {
        if (!habilidadDisponible(ahoraMs)) {
            return;
        }
        // disparo especial mas rapido y que atraviesa
        Proyectil perforante = new Proyectil(
                celdaSiguiente(),
                direccion,
                velocidadBase * 3,
                16,
                25,
                true,
                duenoId
        );
        registrarProyectilPendiente(perforante);
        iniciarCooldownHabilidad(ahoraMs);
    }
}
