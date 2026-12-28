package Estructuras;

import Excepciones.ArenaLlenaException;
import Interfaces.Victoria;
import Jugador_utils.Player;
import Jugador_utils.Posicion;
import Seleccion.Jugador;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controla la partida en la arena para hasta 3 jugadores simultaneos,
 * soportando de forma polimorfica ModoExtraccion y ModoSupervivencia.
 *
 * @author jesvid
 * @author emmjruiz
 */
public class ControladorArena {

    public static final int MAX_JUGADORES = 3;
    private static final long VENTANA_CAMINATA_MS = 220L;

    private final Laberinto arena;
    private Victoria modoJuego;
    private final List<Jugador> jugadores;
    private final List<Jugador> ganadores;
    private final Map<Integer, Long> ultimoMovimientoPorJugador;

    private Jugador ganador;
    private boolean activo;
    private boolean partidaTerminada;
    private boolean arenaPreparada;
    private String resultado;

    public ControladorArena() {
        this(Laberinto.getInstance(), new ModoExtraccion());
    }

    public ControladorArena(Laberinto arena, Victoria modoJuego) {
        this.arena = arena == null ? Laberinto.getInstance() : arena;
        this.modoJuego = modoJuego == null ? new ModoExtraccion() : modoJuego;
        this.jugadores = new ArrayList<>();
        this.ganadores = new ArrayList<>();
        this.ultimoMovimientoPorJugador = new HashMap<>();
        this.activo = false;
        this.partidaTerminada = false;
        this.arenaPreparada = false;
        this.resultado = "EN_CURSO";
    }

    public synchronized void setModoJuego(Victoria modoJuego) {
        this.modoJuego = modoJuego == null ? new ModoExtraccion() : modoJuego;
    }

    /**
     * Inicio compatible con 1 solo jugador.
     */
    public synchronized void iniciar(Jugador jugador) {
        if (jugador == null) {
            configurarPartida(Collections.emptyList(), System.currentTimeMillis());
            return;
        }
        configurarPartida(Collections.singletonList(jugador), System.currentTimeMillis());
    }

    /**
     * Inicio multijugador (hasta 3 jugadores conectados).
     */
    public synchronized void iniciarMultijugador(List<Jugador> listaJugadores)
            throws ArenaLlenaException {
        iniciarMultijugador(listaJugadores, System.currentTimeMillis());
    }

    public synchronized void iniciarMultijugador(List<Jugador> listaJugadores, long ahoraMs)
            throws ArenaLlenaException {
        if (listaJugadores != null && listaJugadores.size() > MAX_JUGADORES) {
            throw new ArenaLlenaException(
                    "Solo se permiten hasta " + MAX_JUGADORES + " jugadores simultaneos.");
        }
        configurarPartida(listaJugadores, ahoraMs);
    }

    /**
     * Permite agregar jugadores uno por uno desde la sala de espera (Red).
     */
    public synchronized void agregarJugador(Jugador jugador) throws ArenaLlenaException {
        if (jugador == null || jugador.getPlayer() == null) {
            return;
        }
        long ahoraMs = System.currentTimeMillis();
        if (!arenaPreparada || partidaTerminada) {
            prepararPartida(ahoraMs);
        }
        if (buscarJugadorPorId(jugador.getId()) != null) {
            return;
        }
        if (jugadores.size() >= MAX_JUGADORES) {
            throw new ArenaLlenaException(
                    "La arena ya tiene el maximo de " + MAX_JUGADORES + " jugadores.");
        }
        int indice = jugadores.size();
        posicionarJugador(jugador, indice, ahoraMs);
        jugadores.add(jugador);
        activo = true;
    }

    private void prepararPartida(long ahoraMs) {
        jugadores.clear();
        ganadores.clear();
        ultimoMovimientoPorJugador.clear();
        ganador = null;
        partidaTerminada = false;
        resultado = "EN_CURSO";

        arena.inicializarArena();
        boolean esSupervivencia = (modoJuego instanceof ModoSupervivencia);
        arena.setModoSupervivencia(esSupervivencia);

        for (int i = 0; i < arena.getSalidas().size(); i++) {
            arena.getSalidas().get(i).setDuenoId(Integer.MIN_VALUE + i);
        }
        if (arena.getCornucopia() != null) {
            arena.getCornucopia().sincronizarGeneracion(ahoraMs);
        }

        if (modoJuego instanceof ModoSupervivencia) {
            ModoSupervivencia supervivencia = (ModoSupervivencia) modoJuego;
            supervivencia.iniciar(ahoraMs);
        } else if (modoJuego instanceof ModoExtraccion) {
            ((ModoExtraccion) modoJuego).reiniciar();
        }
        arenaPreparada = true;
    }

    private void configurarPartida(List<Jugador> listaJugadores, long ahoraMs) {
        prepararPartida(ahoraMs);

        if (listaJugadores != null) {
            int indice = 0;
            for (Jugador j : listaJugadores) {
                if (j == null || j.getPlayer() == null || indice >= MAX_JUGADORES
                        || buscarJugadorPorId(j.getId()) != null) {
                    continue;
                }
                posicionarJugador(j, indice, ahoraMs);
                jugadores.add(j);
                indice++;
            }
        }

        activo = !jugadores.isEmpty();
    }

    private void posicionarJugador(Jugador jugador, int indice, long ahoraMs) {
        List<Posicion> spawns = arena.getSpawns();
        Posicion spawn = spawns.isEmpty()
                ? new Posicion(12, 4)
                : spawns.get(indice % spawns.size());

        Player player = jugador.getPlayer();
        player.reiniciarEstado(ahoraMs);
        player.setDuenoId(jugador.getId());
        player.setSpawnPoint(spawn);
        player.setPosicion(spawn);
        player.setDireccion(Player.DIR_ABAJO);

        // Sincroniza el dueno de la salida con el ID real del jugador
        List<Salidas> salidas = arena.getSalidas();
        if (indice < salidas.size()) {
            salidas.get(indice).setDuenoId(jugador.getId());
        }
    }

    public synchronized void detener() {
        this.activo = false;
    }

    public synchronized void actualizar(long ahoraMs) {
        if (!activo || jugadores.isEmpty() || partidaTerminada) {
            return;
        }

        List<Player> playersActivos = new ArrayList<>();
        for (Jugador j : jugadores) {
            if (j != null && j.getPlayer() != null) {
                playersActivos.add(j.getPlayer());
            }
        }

        arena.actualizarArena(playersActivos, ahoraMs);

        for (Jugador j : jugadores) {
            Player player = j.getPlayer();
            if (player == null) {
                continue;
            }
            arena.recogerObjetosEnCelda(player, ahoraMs);

            for (Salidas salida : arena.getSalidas()) {
                if (salida.getDuenoId() == j.getId()
                        && salida.colisionar(player.getPosicion())) {
                    salida.depositarCristales(player, ahoraMs);
                }
            }
        }

        evaluarCondicionFin(ahoraMs);
    }

    private void evaluarCondicionFin(long ahoraMs) {
        if (modoJuego instanceof ModoSupervivencia) {
            ModoSupervivencia supervivencia = (ModoSupervivencia) modoJuego;
            Jugador representante = supervivencia.evaluar(arena, jugadores, ahoraMs);
            ModoSupervivencia.Estado st = supervivencia.getEstado();
            if (st == ModoSupervivencia.Estado.VICTORIA) {
                ganador = representante;
                ganadores.addAll(jugadores);
                partidaTerminada = true;
                resultado = "VICTORIA_SUPERVIVENCIA";
            } else if (st == ModoSupervivencia.Estado.DERROTA_TIEMPO) {
                partidaTerminada = true;
                resultado = "DERROTA_TIEMPO";
            } else if (st == ModoSupervivencia.Estado.DERROTA_NUCLEO) {
                partidaTerminada = true;
                resultado = "DERROTA_NUCLEO";
            }
            return;
        }

        if (modoJuego instanceof ModoExtraccion) {
            ModoExtraccion extraccion = (ModoExtraccion) modoJuego;
            Jugador vencedor = extraccion.evaluar(arena, jugadores, ahoraMs);
            if (vencedor != null) {
                ganador = vencedor;
                ganadores.add(vencedor);
                partidaTerminada = true;
                resultado = "VICTORIA_EXTRACCION";
            }
            return;
        }

        Jugador vencedor = modoJuego.evaluar(arena, jugadores);
        if (vencedor != null) {
            ganador = vencedor;
            ganadores.add(vencedor);
            partidaTerminada = true;
            resultado = "VICTORIA";
        }
    }

    // Acciones multijugador dirigidas por ID
    public synchronized boolean moverJugador(int jugadorId, String direccion, long ahoraMs) {
        if (!puedeJugar()) {
            return false;
        }
        Jugador j = buscarJugadorPorId(jugadorId);
        if (j == null || j.getPlayer() == null) {
            return false;
        }
        boolean movido = arena.moverJugador(j.getPlayer(), direccion, ahoraMs);
        if (movido) {
            ultimoMovimientoPorJugador.put(jugadorId, ahoraMs);
        }
        return movido;
    }

    public synchronized void atacarJugador(int jugadorId, long ahoraMs) {
        if (!puedeJugar()) {
            return;
        }
        Jugador j = buscarJugadorPorId(jugadorId);
        if (j == null || j.getPlayer() == null) {
            return;
        }
        Player player = j.getPlayer();
        if (player.puedeActuar(ahoraMs)) {
            player.ataque(ahoraMs);
        }
    }

    public synchronized void usarHabilidadJugador(int jugadorId, long ahoraMs) {
        if (!puedeJugar()) {
            return;
        }
        Jugador j = buscarJugadorPorId(jugadorId);
        if (j == null || j.getPlayer() == null) {
            return;
        }
        Player player = j.getPlayer();
        if (player.habilidadDisponible(ahoraMs)) {
            player.habilidad(ahoraMs);
        }
    }

    public synchronized boolean estaCaminando(int jugadorId, long ahoraMs) {
        Long ultimo = ultimoMovimientoPorJugador.get(jugadorId);
        return ultimo != null && ahoraMs >= ultimo
                && (ahoraMs - ultimo) < VENTANA_CAMINATA_MS;
    }

    // Wrappers compatibles con llamadas anteriores de 1 solo jugador
    public synchronized boolean mover(String direccion, long ahoraMs) {
        return !jugadores.isEmpty() && moverJugador(jugadores.get(0).getId(), direccion, ahoraMs);
    }

    public synchronized void atacar(long ahoraMs) {
        if (!jugadores.isEmpty()) {
            atacarJugador(jugadores.get(0).getId(), ahoraMs);
        }
    }

    public synchronized void usarHabilidad(long ahoraMs) {
        if (!jugadores.isEmpty()) {
            usarHabilidadJugador(jugadores.get(0).getId(), ahoraMs);
        }
    }

    public synchronized boolean estaCaminando(long ahoraMs) {
        return !jugadores.isEmpty() && estaCaminando(jugadores.get(0).getId(), ahoraMs);
    }

    public synchronized Jugador buscarJugadorPorId(int jugadorId) {
        for (Jugador j : jugadores) {
            if (j != null && j.getId() == jugadorId) {
                return j;
            }
        }
        return null;
    }

    public synchronized void desconectarJugador(int jugadorId, long ahoraMs) {
        Jugador j = buscarJugadorPorId(jugadorId);
        if (j == null) {
            return;
        }
        Player p = j.getPlayer();
        if (p != null) {
            arena.colocarCristalesDerramados(p.derramarCristales(ahoraMs), p.getPosicion());
        }
        for (Salidas salida : arena.getSalidas()) {
            if (salida.getDuenoId() == jugadorId) {
                salida.cancelarCuentaRegresiva();
            }
        }
        j.salir();
        jugadores.remove(j);
        ultimoMovimientoPorJugador.remove(jugadorId);
        if (jugadores.isEmpty()) {
            activo = false;
        }
    }

    private boolean puedeJugar() {
        return activo && !partidaTerminada;
    }

    public Laberinto getArena() {
        return arena;
    }

    public synchronized List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public synchronized Jugador getJugador() {
        return jugadores.isEmpty() ? null : jugadores.get(0);
    }

    public synchronized Player getPlayer() {
        return jugadores.isEmpty() ? null : jugadores.get(0).getPlayer();
    }

    public synchronized Jugador getGanador() {
        return ganador;
    }

    public synchronized List<Jugador> getGanadores() {
        return new ArrayList<>(ganadores);
    }

    public synchronized boolean isActivo() {
        return activo;
    }

    public synchronized boolean isPartidaTerminada() {
        return partidaTerminada;
    }

    public synchronized boolean isVictoria() {
        return partidaTerminada && !ganadores.isEmpty();
    }

    public synchronized String getResultado() {
        return resultado;
    }

    public Victoria getModoJuego() {
        return modoJuego;
    }

    public ModoExtraccion getModoExtraccion() {
        return (modoJuego instanceof ModoExtraccion) ? (ModoExtraccion) modoJuego : null;
    }

    public ModoSupervivencia getModoSupervivencia() {
        return (modoJuego instanceof ModoSupervivencia) ? (ModoSupervivencia) modoJuego : null;
    }
}