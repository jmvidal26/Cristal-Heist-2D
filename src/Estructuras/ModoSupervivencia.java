package Estructuras;

import Interfaces.Victoria;
import Seleccion.Jugador;
import java.util.List;

/**
 * Modo de juego cooperativo (valor agregado): los tres jugadores deben extraer
 * 25 cristales combinados antes de que se agote el tiempo global o la horda de
 * guardias destruya el Nucleo de Energia.
 *
 * @author emmjruiz
 */
public class ModoSupervivencia implements Victoria {

    public static final int META_CRISTALES_COMBINADOS = 25;
    public static final long DURACION_PARTIDA_MS = 180_000L; // 3 minutos
    public static final long INTERVALO_OLEADA_MS = 15_000L;  // 1 guardia extra cada 15 s

    public enum Estado {
        EN_CURSO,
        VICTORIA,
        DERROTA_TIEMPO,
        DERROTA_NUCLEO
    }

    private final int metaCristales;
    private final long duracionPartidaMs;
    private final long intervaloOleadaMs;

    private long inicioPartidaMs;
    private long ultimaOleadaMs;
    private int cristalesExtraidos;
    private int oleadasGeneradas;
    private boolean iniciada;
    private Estado estado;

    public ModoSupervivencia() {
        this(META_CRISTALES_COMBINADOS, DURACION_PARTIDA_MS, INTERVALO_OLEADA_MS);
    }

    public ModoSupervivencia(int metaCristales, long duracionPartidaMs, long intervaloOleadaMs) {
        this.metaCristales = Math.max(1, metaCristales);
        this.duracionPartidaMs = Math.max(10_000L, duracionPartidaMs);
        this.intervaloOleadaMs = Math.max(2_000L, intervaloOleadaMs);
        this.inicioPartidaMs = 0L;
        this.ultimaOleadaMs = 0L;
        this.cristalesExtraidos = 0;
        this.oleadasGeneradas = 0;
        this.iniciada = false;
        this.estado = Estado.EN_CURSO;
    }

    public void iniciar(long ahoraMs) {
        this.inicioPartidaMs = ahoraMs;
        this.ultimaOleadaMs = ahoraMs;
        this.cristalesExtraidos = 0;
        this.oleadasGeneradas = 0;
        this.iniciada = true;
        this.estado = Estado.EN_CURSO;
    }

    public void reiniciar() {
        this.inicioPartidaMs = 0L;
        this.ultimaOleadaMs = 0L;
        this.cristalesExtraidos = 0;
        this.oleadasGeneradas = 0;
        this.iniciada = false;
        this.estado = Estado.EN_CURSO;
    }

    @Override
    public Jugador evaluar(Laberinto laberinto, List<Jugador> jugadores) {
        return evaluar(laberinto, jugadores, System.currentTimeMillis());
    }

    public Jugador evaluar(Laberinto laberinto, List<Jugador> jugadores, long ahoraMs) {
        if (laberinto == null) {
            return null;
        }
        if (!iniciada) {
            iniciar(ahoraMs);
        }
        if (estado != Estado.EN_CURSO) {
            return (estado == Estado.VICTORIA) ? obtenerRepresentanteEquipo(jugadores) : null;
        }

        cristalesExtraidos = calcularCristalesCombinados(laberinto);

        // 1. Condicion de victoria cooperativa
        if (cristalesExtraidos >= metaCristales) {
            estado = Estado.VICTORIA;
            return obtenerRepresentanteEquipo(jugadores);
        }

        // 2. Condicion de derrota: Nucleo de Energia destruido por la horda
        NucleoEnergia nucleo = laberinto.getCornucopia();
        if (nucleo != null && nucleo.isDestruido()) {
            estado = Estado.DERROTA_NUCLEO;
            return null;
        }

        // 3. Condicion de derrota: tiempo global agotado
        if (getTiempoRestanteMs(ahoraMs) <= 0L) {
            estado = Estado.DERROTA_TIEMPO;
            return null;
        }

        // 4. Generar refuerzos de la horda periodicamente
        if ((ahoraMs - ultimaOleadaMs) >= intervaloOleadaMs) {
            ultimaOleadaMs = ahoraMs;
            if (laberinto.generarGuardiaHorda()) {
                oleadasGeneradas++;
            }
        }

        return null;
    }

    public int calcularCristalesCombinados(Laberinto laberinto) {
        if (laberinto == null) {
            return 0;
        }
        int total = 0;
        for (Salidas salida : laberinto.getSalidas()) {
            total += salida.getCristalesDepositados();
        }
        return total;
    }

    private Jugador obtenerRepresentanteEquipo(List<Jugador> jugadores) {
        if (jugadores == null) {
            return null;
        }
        Jugador mejor = null;
        int mejorCristales = -1;
        for (Jugador j : jugadores) {
            if (j == null || j.getPlayer() == null) {
                continue;
            }
            int cristales = j.getPlayer().getCristales();
            if (cristales > mejorCristales) {
                mejorCristales = cristales;
                mejor = j;
            }
        }
        // respaldo: si nadie tiene cristales, se devuelve el primer jugador válido
        if (mejor == null) {
            for (Jugador j : jugadores) {
                if (j != null && j.getPlayer() != null) {
                    return j;
                }
            }
        }
        return mejor;
    }

    public long getTiempoRestanteMs(long ahoraMs) {
        if (!iniciada) {
            return duracionPartidaMs;
        }
        long transcurrido = Math.max(0L, ahoraMs - inicioPartidaMs);
        return Math.max(0L, duracionPartidaMs - transcurrido);
    }

    public int getTiempoRestanteSeg(long ahoraMs) {
        return (int) Math.ceil(getTiempoRestanteMs(ahoraMs) / 1000.0);
    }

    public int getMetaCristales() {
        return metaCristales;
    }

    public int getCristalesExtraidos() {
        return cristalesExtraidos;
    }

    public int getOleadasGeneradas() {
        return oleadasGeneradas;
    }

    public long getDuracionPartidaMs() {
        return duracionPartidaMs;
    }

    public long getIntervaloOleadaMs() {
        return intervaloOleadaMs;
    }

    public Estado getEstado() {
        return estado;
    }

    public boolean isIniciada() {
        return iniciada;
    }

    public boolean isTerminada() {
        return estado != Estado.EN_CURSO;
    }
}