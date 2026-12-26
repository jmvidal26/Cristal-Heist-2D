package Red;

import Decorator.ClonDecorator;
import Estructuras.ControladorArena;
import Estructuras.Estructura;
import Estructuras.Laberinto;
import Estructuras.ModoSupervivencia;
import Estructuras.MuroDesc;
import Estructuras.NucleoEnergia;
import Estructuras.PowerUps;
import Estructuras.Salidas;
import Jugador_utils.Cristal;
import Jugador_utils.Guardia;
import Jugador_utils.Player;
import Jugador_utils.Posicion;
import Jugador_utils.Proyectil;
import Jugador_utils.Trampa;
import Seleccion.Jugador;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda los datos actuales de la partida (posiciones, vidas, cristales, etc.)
 * para enviarlos por red desde el servidor hacia los clientes.
 *
 * @author emmjruiz
 */
public class EstadoArena implements Serializable {

    private static final long serialVersionUID = 1L;

    // Clases pequeñas para guardar solo los datos que necesita dibujar el cliente
    public static class DatoJugador implements Serializable {
        private static final long serialVersionUID = 1L;
        public int id;
        public String nombre;
        public String clase;
        public int x;
        public int y;
        public String direccion;
        public int hp;
        public int hpMax;
        public int cristales;
        public int brillo;
        public boolean invisible;
        public boolean incapacitado;
        public boolean escudoActivo;
        public long respawnMs;

        public DatoJugador(int id, String nombre, String clase, int x, int y, String direccion,
                           int hp, int hpMax, int cristales, int brillo, boolean invisible,
                           boolean incapacitado, boolean escudoActivo, long respawnMs) {
            this.id = id;
            this.nombre = nombre;
            this.clase = clase;
            this.x = x;
            this.y = y;
            this.direccion = direccion;
            this.hp = hp;
            this.hpMax = hpMax;
            this.cristales = cristales;
            this.brillo = brillo;
            this.invisible = invisible;
            this.incapacitado = incapacitado;
            this.escudoActivo = escudoActivo;
            this.respawnMs = respawnMs;
        }
    }

    public static class DatoGuardia implements Serializable {
        private static final long serialVersionUID = 1L;
        public int x;
        public int y;
        public String direccion;
        public String estado;
        public int hp;
        public boolean vivo;

        public DatoGuardia(int x, int y, String direccion, String estado, int hp, boolean vivo) {
            this.x = x;
            this.y = y;
            this.direccion = direccion;
            this.estado = estado;
            this.hp = hp;
            this.vivo = vivo;
        }
    }

    public static class DatoObjeto implements Serializable {
        private static final long serialVersionUID = 1L;
        public int x;
        public int y;
        public String tipo;
        public int extra;

        public DatoObjeto(int x, int y, String tipo, int extra) {
            this.x = x;
            this.y = y;
            this.tipo = tipo;
            this.extra = extra;
        }
    }

    public static class DatoSalida implements Serializable {
        private static final long serialVersionUID = 1L;
        public int duenoId;
        public int x;
        public int y;
        public int cristalesDepositados;
        public int cuentaRegresiva;
        public boolean enCuentaRegresiva;

        public DatoSalida(int duenoId, int x, int y, int cristalesDepositados,
                          int cuentaRegresiva, boolean enCuentaRegresiva) {
            this.duenoId = duenoId;
            this.x = x;
            this.y = y;
            this.cristalesDepositados = cristalesDepositados;
            this.cuentaRegresiva = cuentaRegresiva;
            this.enCuentaRegresiva = enCuentaRegresiva;
        }
    }

    // Datos generales de la partida
    private String modo;
    private String resultado;
    private int tiempoRestanteSeg;
    private int cristalesEquipo;
    private int metaEquipo;
    private int nucleoHp;
    private int nucleoHpMax;

    // Listas con los elementos que hay en el mapa en este momento
    private ArrayList<DatoJugador> jugadores = new ArrayList<>();
    private ArrayList<DatoGuardia> guardias = new ArrayList<>();
    private ArrayList<DatoObjeto> cristales = new ArrayList<>();
    private ArrayList<DatoObjeto> powerUps = new ArrayList<>();
    private ArrayList<DatoObjeto> proyectiles = new ArrayList<>();
    private ArrayList<DatoObjeto> trampas = new ArrayList<>();
    private ArrayList<DatoSalida> salidas = new ArrayList<>();
    private ArrayList<DatoObjeto> setos = new ArrayList<>();
    private ArrayList<DatoObjeto> clones = new ArrayList<>();

    // Toma los datos actuales del servidor para armar el paquete de red
    public EstadoArena(ControladorArena controlador, long ahoraMs) {
        if (controlador == null) {
            return;
        }

        Laberinto arena = controlador.getArena();
        ModoSupervivencia sup = controlador.getModoSupervivencia();

        if (sup != null) {
            this.modo = ProtocoloRed.MODO_SUPERVIVENCIA;
            this.tiempoRestanteSeg = sup.getTiempoRestanteSeg(ahoraMs);
            this.cristalesEquipo = sup.getCristalesExtraidos();
            this.metaEquipo = sup.getMetaCristales();
        } else {
            this.modo = ProtocoloRed.MODO_EXTRACCION;
            this.tiempoRestanteSeg = -1;
            this.cristalesEquipo = 0;
            this.metaEquipo = 0;
        }

        this.resultado = controlador.getResultado();

        NucleoEnergia nucleo = arena.getCornucopia();
        if (nucleo != null) {
            this.nucleoHp = nucleo.getHp();
            this.nucleoHpMax = nucleo.getHpMax();
        }

        cargarJugadores(controlador.getJugadores(), ahoraMs);
        cargarGuardias(arena.getGuardias());
        cargarCristales(arena.getCristales());
        cargarPowerUps(arena.getPowerUps());
        cargarProyectiles(arena.getProyectiles());
        cargarTrampas(arena.getTrampas());
        cargarSalidas(arena.getSalidas());
        cargarSetos(arena);
        cargarClones(controlador.getJugadores());
    }

    private void cargarJugadores(List<Jugador> lista, long ahoraMs) {
        if (lista == null) {
            return;
        }
        for (Jugador j : lista) {
            if (j != null && j.getPlayer() != null) {
                Player p = j.getPlayer();
                Posicion pos = p.getPosicion();
                DatoJugador dato = new DatoJugador(
                        j.getId(), j.getNombre(), j.getClase(),
                        pos.getX(), pos.getY(), p.getDireccion(),
                        p.getHp(), p.getHpMax(), p.getCristales(), p.getBrillo(),
                        p.isInvisible(), p.isIncapacitado(), p.isEscudoActivo(),
                        p.getTiempoRestanteRespawnMs(ahoraMs)
                );
                jugadores.add(dato);
            }
        }
    }

    private void cargarGuardias(List<Guardia> lista) {
        if (lista == null) {
            return;
        }
        for (Guardia g : lista) {
            if (g != null && g.isVivo()) {
                Posicion pos = g.getPosicion();
                DatoGuardia dato = new DatoGuardia(
                        pos.getX(), pos.getY(), g.getDireccion(),
                        g.getEstado(), g.getHp(), g.isVivo()
                );
                guardias.add(dato);
            }
        }
    }

    private void cargarCristales(List<Cristal> lista) {
        if (lista == null) {
            return;
        }
        for (Cristal c : lista) {
            if (c != null && c.getPosicion() != null) {
                Posicion pos = c.getPosicion();
                cristales.add(new DatoObjeto(pos.getX(), pos.getY(), "CRISTAL", c.getValor()));
            }
        }
    }

    private void cargarPowerUps(List<PowerUps> lista) {
        if (lista == null) {
            return;
        }
        for (PowerUps pu : lista) {
            if (pu != null && !pu.isRecogido() && pu.getPosicion() != null) {
                Posicion pos = pu.getPosicion();
                powerUps.add(new DatoObjeto(pos.getX(), pos.getY(), pu.getNombreSprite(), 0));
            }
        }
    }

    private void cargarProyectiles(List<Proyectil> lista) {
        if (lista == null) {
            return;
        }
        for (Proyectil pr : lista) {
            if (pr != null && pr.isActivo() && pr.getPosicion() != null) {
                Posicion pos = pr.getPosicion();
                int perforante = 0;
                if (pr.isPerforante()) {
                    perforante = 1;
                }
                proyectiles.add(new DatoObjeto(pos.getX(), pos.getY(), pr.getDireccion(), perforante));
            }
        }
    }

    private void cargarTrampas(List<Trampa> lista) {
        if (lista == null) {
            return;
        }
        for (Trampa t : lista) {
            if (t != null && t.isActiva() && t.getPosicion() != null) {
                Posicion pos = t.getPosicion();
                trampas.add(new DatoObjeto(pos.getX(), pos.getY(), t.getTipo(), t.getDuenoId()));
            }
        }
    }

    private void cargarSalidas(List<Salidas> lista) {
        if (lista == null) {
            return;
        }
        for (Salidas s : lista) {
            if (s != null && s.getPosicion() != null) {
                Posicion pos = s.getPosicion();
                DatoSalida dato = new DatoSalida(
                        s.getDuenoId(), pos.getX(), pos.getY(),
                        s.getCristalesDepositados(), s.getCuentaRegresiva(),
                        s.isEnCuentaRegresiva()
                );
                salidas.add(dato);
            }
        }
    }

    private void cargarSetos(Laberinto arena) {
        for (int y = 0; y < arena.getFilas(); y++) {
            for (int x = 0; x < arena.getColumnas(); x++) {
                Estructura est = arena.getEstructura(x, y);
                if (est instanceof MuroDesc) {
                    // Si el muro es doble, lo guardamos solo una vez desde su casilla origen
                    if (arena.esParteDeBloqueDoble(x, y) && !arena.esOrigenBloqueDoble(x, y)) {
                        continue;
                    }
                    MuroDesc md = (MuroDesc) est;
                    setos.add(new DatoObjeto(x, y, md.getTipo(), md.getHp()));
                }
            }
        }
    }

    private void cargarClones(List<Jugador> lista) {
        if (lista == null) {
            return;
        }
        for (Jugador j : lista) {
            if (j != null && j.getPlayer() instanceof ClonDecorator) {
                ClonDecorator cd = (ClonDecorator) j.getPlayer();
                for (Posicion pos : cd.getPosicionesClones()) {
                    clones.add(new DatoObjeto(pos.getX(), pos.getY(), j.getClase(), j.getId()));
                }
            }
        }
    }

    // Getters
    public String getModo() {
        return modo;
    }

    public String getResultado() {
        return resultado;
    }

    public int getTiempoRestanteSeg() {
        return tiempoRestanteSeg;
    }

    public int getCristalesEquipo() {
        return cristalesEquipo;
    }

    public int getMetaEquipo() {
        return metaEquipo;
    }

    public int getNucleoHp() {
        return nucleoHp;
    }

    public int getNucleoHpMax() {
        return nucleoHpMax;
    }

    public ArrayList<DatoJugador> getJugadores() {
        return jugadores;
    }

    public ArrayList<DatoGuardia> getGuardias() {
        return guardias;
    }

    public ArrayList<DatoObjeto> getCristales() {
        return cristales;
    }

    public ArrayList<DatoObjeto> getPowerUps() {
        return powerUps;
    }

    public ArrayList<DatoObjeto> getProyectiles() {
        return proyectiles;
    }

    public ArrayList<DatoObjeto> getTrampas() {
        return trampas;
    }

    public ArrayList<DatoSalida> getSalidas() {
        return salidas;
    }

    public ArrayList<DatoObjeto> getSetos() {
        return setos;
    }

    public ArrayList<DatoObjeto> getClones() {
        return clones;
    }
}