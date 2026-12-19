package Jugador_utils;

/**
 * Heroe especializado en disparos. Su habilidad crea un proyectil perforante
 * mas rapido y danino que el disparo normal.
 *
 * @author jesvid
 */
public class Tirador extends Player {

    public Tirador() {
        super(8, 100, new Posicion(1, 1));
        this.tipo = "Tirador";
        this.cooldown = 3000L;
    }

    @Override
    public void habilidad() {
        if (!habilidadDisponible()) {
            return;
        }
        Proyectil perforante = new Proyectil(
                celdaSiguiente(),
                direccion,
                velocidad_base * 3,
                16,
                25,
                true
        );
        registrarProyectilPendiente(perforante);
        iniciarCooldownHabilidad();
    }
}
