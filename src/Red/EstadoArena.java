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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Instantanea (snapshot) del estado global de la arena que el servidor serializa
 * a texto y envia periodicamente a los clientes conectados.
 *
 * @author emmjruiz
 */
public class EstadoArena {


    // DTOs LIGEROS PARA EL CLIENTE / VISTA


    public static class DatoJugador {
        public final int id;
        public final String nombre;
        public final String clase;
        public final int x;
        public final int y;
        public final String direccion;
        public final int hp;
        public final int hpMax;
        public final int cristales;
        public final int brillo;
        public final boolean invisible;
        public final boolean incapacitado;
        public final boolean escudoActivo;
        public final long respawnMs;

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

    public static class DatoGuardia {
        public final int x;
        public final int y;
        public final String direccion;
        public final String estado;
        public final int hp;
        public final boolean vivo;

        public DatoGuardia(int x, int y, String direccion, String estado, int hp, boolean vivo) {
            this.x = x;
            this.y = y;
            this.direccion = direccion;
            this.estado = estado;
            this.hp = hp;
            this.vivo = vivo;
        }
    }

    public static class DatoObjeto {
        public final int x;
        public final int y;
        public final String tipo;
        public final int extra;

        public DatoObjeto(int x, int y, String tipo, int extra) {
            this.x = x;
            this.y = y;
            this.tipo = tipo;
            this.extra = extra;
        }
    }

    public static class DatoSalida {
        public final int duenoId;
        public final int x;
        public final int y;
        public final int cristalesDepositados;
        public final int cuentaRegresiva;
        public final boolean enCuentaRegresiva;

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


    // ESTADO GLOBAL DEL TICK


    private String modo = ProtocoloRed.MODO_EXTRACCION;
    private String resultado = "EN_CURSO";
    private int tiempoRestanteSeg = -1;
    private int cristalesEquipo = 0;
    private int metaEquipo = 0;
    private int nucleoHp = NucleoEnergia.DEFAULT_HP_MAX;
    private int nucleoHpMax = NucleoEnergia.DEFAULT_HP_MAX;

    private final List<DatoJugador> jugadores = new ArrayList<>();
    private final List<DatoGuardia> guardias = new ArrayList<>();
    private final List<DatoObjeto> cristales = new ArrayList<>();
    private final List<DatoObjeto> powerUps = new ArrayList<>();
    private final List<DatoObjeto> proyectiles = new ArrayList<>();
    private final List<DatoObjeto> trampas = new ArrayList<>();
    private final List<DatoSalida> salidas = new ArrayList<>();
    private final List<DatoObjeto> setos = new ArrayList<>();
    private final List<DatoObjeto> clones = new ArrayList<>();


    // SERIALIZAR (SERVIDOR -> TEXTO)


    public static String serializar(ControladorArena controlador, long ahoraMs) {
        if (controlador == null) {
            return ProtocoloRed.MSG_ESTADO;
        }
        Laberinto arena = controlador.getArena();
        ModoSupervivencia sup = controlador.getModoSupervivencia();

        String modo = (sup != null)
                ? ProtocoloRed.MODO_SUPERVIVENCIA : ProtocoloRed.MODO_EXTRACCION;
        String resultado = ProtocoloRed.limpiarTexto(controlador.getResultado());
        int tiempoRestanteSeg = (sup != null) ? sup.getTiempoRestanteSeg(ahoraMs) : -1;
        int cristalesEquipo = (sup != null) ? sup.getCristalesExtraidos() : 0;
        int metaEquipo = (sup != null) ? sup.getMetaCristales() : 0;

        NucleoEnergia nucleo = arena.getCornucopia();
        int nHp = (nucleo != null) ? nucleo.getHp() : 0;
        int nHpMax = (nucleo != null) ? nucleo.getHpMax() : 0;

        return String.join(ProtocoloRed.SEP_CAMPO,
                ProtocoloRed.MSG_ESTADO,
                modo,
                resultado,
                String.valueOf(tiempoRestanteSeg),
                String.valueOf(cristalesEquipo),
                String.valueOf(metaEquipo),
                String.valueOf(nHp),
                String.valueOf(nHpMax),
                serializarJugadores(controlador.getJugadores(), ahoraMs),
                serializarGuardias(arena.getGuardias()),
                serializarCristales(arena.getCristales()),
                serializarPowerUps(arena.getPowerUps()),
                serializarProyectiles(arena.getProyectiles()),
                serializarTrampas(arena.getTrampas()),
                serializarSalidas(arena.getSalidas()),
                serializarSetos(arena),
                serializarClones(controlador.getJugadores())
        );
    }

    private static String unirOpcional(List<String> items) {
        return items.isEmpty()
                ? ProtocoloRed.VACIO
                : String.join(ProtocoloRed.SEP_LISTA, items);
    }

    private static String serializarJugadores(List<Jugador> lista, long ahoraMs) {
        List<String> items = new ArrayList<>();
        if (lista != null) {
            for (Jugador j : lista) {
                if (j == null || j.getPlayer() == null) {
                    continue;
                }
                Player p = j.getPlayer();
                Posicion pos = p.getPosicion();
                items.add(String.format(Locale.ROOT, "%d,%s,%s,%d,%d,%s,%d,%d,%d,%d,%d,%d,%d,%d",
                        j.getId(),
                        ProtocoloRed.limpiarTexto(j.getNombre()),
                        ProtocoloRed.limpiarTexto(j.getClase()),
                        pos.getX(), pos.getY(), p.getDireccion(),
                        p.getHp(), p.getHpMax(), p.getCristales(), p.getBrillo(),
                        p.isInvisible() ? 1 : 0,
                        p.isIncapacitado() ? 1 : 0,
                        p.isEscudoActivo(ahoraMs) ? 1 : 0,
                        p.getTiempoRestanteRespawnMs(ahoraMs)));
            }
        }
        return unirOpcional(items);
    }

    private static String serializarGuardias(List<Guardia> lista) {
        List<String> items = new ArrayList<>();
        if (lista != null) {
            for (Guardia g : lista) {
                if (g == null || !g.isVivo()) {
                    continue;
                }
                Posicion pos = g.getPosicion();
                items.add(String.format(Locale.ROOT, "%d,%d,%s,%s,%d,%d",
                        pos.getX(), pos.getY(), g.getDireccion(),
                        g.getEstado(), g.getHp(), g.isVivo() ? 1 : 0));
            }
        }
        return unirOpcional(items);
    }

    private static String serializarCristales(List<Cristal> lista) {
        List<String> items = new ArrayList<>();
        if (lista != null) {
            for (Cristal c : lista) {
                if (c == null || c.getPosicion() == null) {
                    continue;
                }
                items.add(String.format(Locale.ROOT, "%d,%d,%d",
                        c.getPosicion().getX(), c.getPosicion().getY(), c.getValor()));
            }
        }
        return unirOpcional(items);
    }

    private static String serializarPowerUps(List<PowerUps> lista) {
        List<String> items = new ArrayList<>();
        if (lista != null) {
            for (PowerUps pu : lista) {
                if (pu == null || pu.isRecogido() || pu.getPosicion() == null) {
                    continue;
                }
                items.add(String.format(Locale.ROOT, "%d,%d,%s",
                        pu.getPosicion().getX(), pu.getPosicion().getY(),
                        ProtocoloRed.limpiarTexto(pu.getNombreSprite())));
            }
        }
        return unirOpcional(items);
    }

    private static String serializarProyectiles(List<Proyectil> lista) {
        List<String> items = new ArrayList<>();
        if (lista != null) {
            for (Proyectil pr : lista) {
                if (pr == null || !pr.isActivo() || pr.getPosicion() == null) {
                    continue;
                }
                items.add(String.format(Locale.ROOT, "%d,%d,%s,%d",
                        pr.getPosicion().getX(), pr.getPosicion().getY(),
                        pr.getDireccion(), pr.isPerforante() ? 1 : 0));
            }
        }
        return unirOpcional(items);
    }

    private static String serializarTrampas(List<Trampa> lista) {
        List<String> items = new ArrayList<>();
        if (lista != null) {
            for (Trampa t : lista) {
                if (t == null || !t.isActiva() || t.getPosicion() == null) {
                    continue;
                }
                items.add(String.format(Locale.ROOT, "%d,%d,%s,%d",
                        t.getPosicion().getX(), t.getPosicion().getY(),
                        ProtocoloRed.limpiarTexto(t.getTipo()), t.getDuenoId()));
            }
        }
        return unirOpcional(items);
    }

    private static String serializarSalidas(List<Salidas> lista) {
        List<String> items = new ArrayList<>();
        if (lista != null) {
            for (Salidas s : lista) {
                if (s == null || s.getPosicion() == null) {
                    continue;
                }
                items.add(String.format(Locale.ROOT, "%d,%d,%d,%d,%d,%d",
                        s.getDuenoId(), s.getPosicion().getX(), s.getPosicion().getY(),
                        s.getCristalesDepositados(), s.getCuentaRegresiva(),
                        s.isEnCuentaRegresiva() ? 1 : 0));
            }
        }
        return unirOpcional(items);
    }

    private static String serializarSetos(Laberinto arena) {
        List<String> items = new ArrayList<>();
        for (int y = 0; y < arena.getFilas(); y++) {
            for (int x = 0; x < arena.getColumnas(); x++) {
                Estructura est = arena.getEstructura(x, y);
                if (est instanceof MuroDesc) {
                    if (arena.esParteDeBloqueDoble(x, y) && !arena.esOrigenBloqueDoble(x, y)) {
                        continue;
                    }
                    MuroDesc md = (MuroDesc) est;
                    items.add(String.format(Locale.ROOT, "%d,%d,%s,%d", x, y, md.getTipo(), md.getHp()));
                }
            }
        }
        return unirOpcional(items);
    }

    private static String serializarClones(List<Jugador> lista) {
        List<String> items = new ArrayList<>();
        if (lista != null) {
            for (Jugador j : lista) {
                if (j == null || !(j.getPlayer() instanceof ClonDecorator)) {
                    continue;
                }
                ClonDecorator cd = (ClonDecorator) j.getPlayer();
                for (Posicion pos : cd.getPosicionesClones()) {
                    items.add(String.format(Locale.ROOT, "%d,%d,%s,%d",
                            pos.getX(), pos.getY(),
                            ProtocoloRed.limpiarTexto(j.getClase()), j.getId()));
                }
            }
        }
        return unirOpcional(items);
    }


    // DESERIALIZAR (TEXTO -> CLIENTE)


    public static EstadoArena deserializar(String linea) {
        EstadoArena estado = new EstadoArena();
        String[] partes = ProtocoloRed.dividirCampos(linea);
        if (partes.length < 17 || !ProtocoloRed.MSG_ESTADO.equals(partes[0])) {
            return estado;
        }

        estado.modo = partes[1];
        estado.resultado = partes[2];
        estado.tiempoRestanteSeg = parseInt(partes[3], -1);
        estado.cristalesEquipo = parseInt(partes[4], 0);
        estado.metaEquipo = parseInt(partes[5], 0);
        estado.nucleoHp = parseInt(partes[6], 0);
        estado.nucleoHpMax = parseInt(partes[7], 0);

        cargarJugadores(estado, partes[8]);
        cargarGuardias(estado, partes[9]);
        cargarObjetosSimple(estado.cristales, partes[10], "CRISTAL");
        cargarPowerUps(estado.powerUps, partes[11]);
        cargarObjetosConExtra(estado.proyectiles, partes[12]);
        cargarObjetosConExtra(estado.trampas, partes[13]);
        cargarSalidas(estado, partes[14]);
        cargarObjetosConExtra(estado.setos, partes[15]);
        cargarObjetosConExtra(estado.clones, partes[16]);

        return estado;
    }

    private static void cargarJugadores(EstadoArena estado, String bloque) {
        if (esVacio(bloque)) {
            return;
        }
        for (String item : bloque.split(ProtocoloRed.SEP_LISTA)) {
            String[] d = item.split(",", -1);
            if (d.length >= 14) {
                estado.jugadores.add(new DatoJugador(
                        parseInt(d[0], 0), d[1], d[2],
                        parseInt(d[3], 0), parseInt(d[4], 0), d[5],
                        parseInt(d[6], 0), parseInt(d[7], 100),
                        parseInt(d[8], 0), parseInt(d[9], 0),
                        "1".equals(d[10]), "1".equals(d[11]),
                        "1".equals(d[12]), parseLong(d[13], 0L)
                ));
            }
        }
    }

    private static void cargarGuardias(EstadoArena estado, String bloque) {
        if (esVacio(bloque)) {
            return;
        }
        for (String item : bloque.split(ProtocoloRed.SEP_LISTA)) {
            String[] d = item.split(",", -1);
            if (d.length >= 6) {
                estado.guardias.add(new DatoGuardia(
                        parseInt(d[0], 0), parseInt(d[1], 0),
                        d[2], d[3], parseInt(d[4], 0), "1".equals(d[5])
                ));
            }
        }
    }

    private static void cargarObjetosSimple(List<DatoObjeto> destino, String bloque, String tipo) {
        if (esVacio(bloque)) {
            return;
        }
        for (String item : bloque.split(ProtocoloRed.SEP_LISTA)) {
            String[] d = item.split(",", -1);
            if (d.length >= 3) {
                destino.add(new DatoObjeto(
                        parseInt(d[0], 0), parseInt(d[1], 0), tipo, parseInt(d[2], 1)
                ));
            }
        }
    }

    private static void cargarPowerUps(List<DatoObjeto> destino, String bloque) {
        if (esVacio(bloque)) {
            return;
        }
        for (String item : bloque.split(ProtocoloRed.SEP_LISTA)) {
            String[] d = item.split(",", -1);
            if (d.length >= 3) {
                destino.add(new DatoObjeto(parseInt(d[0], 0), parseInt(d[1], 0), d[2], 0));
            }
        }
    }

    private static void cargarObjetosConExtra(List<DatoObjeto> destino, String bloque) {
        if (esVacio(bloque)) {
            return;
        }
        for (String item : bloque.split(ProtocoloRed.SEP_LISTA)) {
            String[] d = item.split(",", -1);
            if (d.length >= 4) {
                destino.add(new DatoObjeto(
                        parseInt(d[0], 0), parseInt(d[1], 0), d[2], parseInt(d[3], 0)
                ));
            }
        }
    }

    private static void cargarSalidas(EstadoArena estado, String bloque) {
        if (esVacio(bloque)) {
            return;
        }
        for (String item : bloque.split(ProtocoloRed.SEP_LISTA)) {
            String[] d = item.split(",", -1);
            if (d.length >= 6) {
                estado.salidas.add(new DatoSalida(
                        parseInt(d[0], 0), parseInt(d[1], 0), parseInt(d[2], 0),
                        parseInt(d[3], 0), parseInt(d[4], 0), "1".equals(d[5])
                ));
            }
        }
    }

    private static boolean esVacio(String s) {
        return s == null || s.isEmpty() || ProtocoloRed.VACIO.equals(s);
    }

    private static int parseInt(String s, int defecto) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            return defecto;
        }
    }

    private static long parseLong(String s, long defecto) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException ex) {
            return defecto;
        }
    }


    // GETTERS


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

    public List<DatoJugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public List<DatoGuardia> getGuardias() {
        return new ArrayList<>(guardias);
    }

    public List<DatoObjeto> getCristales() {
        return new ArrayList<>(cristales);
    }

    public List<DatoObjeto> getPowerUps() {
        return new ArrayList<>(powerUps);
    }

    public List<DatoObjeto> getProyectiles() {
        return new ArrayList<>(proyectiles);
    }

    public List<DatoObjeto> getTrampas() {
        return new ArrayList<>(trampas);
    }

    public List<DatoSalida> getSalidas() {
        return new ArrayList<>(salidas);
    }

    public List<DatoObjeto> getSetos() {
        return new ArrayList<>(setos);
    }

    public List<DatoObjeto> getClones() {
        return new ArrayList<>(clones);
    }
}