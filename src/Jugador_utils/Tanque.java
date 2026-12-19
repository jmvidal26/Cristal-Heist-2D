package Jugador_utils;

/**
 * Heroe resistente con mas vida y un escudo temporal que absorbe dano.
 *
 * @author jesvid
 */
public class Tanque extends Player {

    private boolean escudoActivo;
    private int absorcionEscudo;
    private long finEscudoMs;
    private final int absorcionMaxima = 40;

    public Tanque() {
        super(6, 150, new Posicion(1, 1));
        this.tipo = "Tanque";
        this.cooldown = 5000L;
        this.escudoActivo = false;
        this.absorcionEscudo = 0;
        this.finEscudoMs = 0L;
    }

    @Override
    public void habilidad() {
        if (!habilidadDisponible()) {
            return;
        }
        escudoActivo = true;
        absorcionEscudo = absorcionMaxima;
        finEscudoMs = System.currentTimeMillis() + DURACION_ESCUDO_MS;
        iniciarCooldownHabilidad();
    }

    private void actualizarEscudo() {
        if (escudoActivo && finEscudoMs > 0L && System.currentTimeMillis() >= finEscudoMs) {
            escudoActivo = false;
            absorcionEscudo = 0;
            finEscudoMs = 0L;
        }
    }

    @Override
    public int absorberDanoConEscudos(int cantidad) {
        actualizarEscudo();
        if (!escudoActivo || absorcionEscudo <= 0) {
            return cantidad;
        }
        int absorbido = Math.min(absorcionEscudo, Math.max(0, cantidad));
        absorcionEscudo -= absorbido;
        if (absorcionEscudo <= 0) {
            absorcionEscudo = 0;
            escudoActivo = false;
            finEscudoMs = 0L;
        }
        return Math.max(0, cantidad - absorbido);
    }

    @Override
    public void limpiarEscudosAlMorir() {
        escudoActivo = false;
        absorcionEscudo = 0;
        finEscudoMs = 0L;
    }

    @Override
    public boolean isEscudoActivo() {
        actualizarEscudo();
        return escudoActivo;
    }

    @Override
    public int getAbsorcionEscudo() {
        actualizarEscudo();
        return absorcionEscudo;
    }
}
