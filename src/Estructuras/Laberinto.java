/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.*;
import java.util.*;

/**
 * Arena del reloj de 25x25 con la logica del juego (singleton).
 *
 * @author jesvid
 */
public class Laberinto {

    public static final int SUELO_JUNGLA = 0;
    public static final int SUELO_ARENA = 1;
    public static final int SUELO_AGUA = 2;
    public static final int SUELO_BARRO = 3;

    private static Laberinto instancia;

    private int filas;
    private int columnas;
    private int[][] tipoSuelo;
    private Estructura[][] grid;
    private boolean[][] origenBloqueDoble;

    private NucleoEnergia cornucopia;
    private final List<Salidas> salidas;
    private final List<Cristal> cristales;
    private final List<PowerUps> powerUps;
    private final List<Guardia> guardias;
    private final List<Proyectil> proyectiles;
    private final List<Trampa> trampas;
    private final List<Posicion> spawns;

    private Laberinto() {
        this.filas = 25;
        this.columnas = 25;
        this.salidas = new ArrayList<>();
        this.cristales = new ArrayList<>();
        this.powerUps = new ArrayList<>();
        this.guardias = new ArrayList<>();
        this.proyectiles = new ArrayList<>();
        this.trampas = new ArrayList<>();
        this.spawns = new ArrayList<>();
        inicializarArena();
    }

    public static synchronized Laberinto getInstance() {
        if (instancia == null) {
            instancia = new Laberinto();
        }
        return instancia;
    }
    //Constantes y atributos necesarios para modo supervivencia
    
    public static final int MAX_GUARDIAS_HORDA_VIVOS = 10;

    private boolean modoSupervivencia = false;
    private int indiceSpawnHorda = 0;

    // +++++++++++++++++++++++++++++++++++
    // INICIALIZAR ARENA
    // +++++++++++++++++++++++++++++++++++

    public synchronized void inicializarArena() {
        filas = 25;
        columnas = 25;
        tipoSuelo = new int[columnas][filas];
        grid = new Estructura[columnas][filas];
        origenBloqueDoble = new boolean[columnas][filas];

        // limpio todo por si se reinicia la partida
        salidas.clear();
        cristales.clear();
        powerUps.clear();
        guardias.clear();
        proyectiles.clear();
        trampas.clear();
        spawns.clear();
        indiceSpawnHorda = 0;

        int cx = 12;
        int cy = 12;

        // 1. Suelo del reloj: centro de arena, anillo de agua con 4 puentes y el resto jungla
        for (int y = 0; y < filas; y++) {
            for (int x = 0; x < columnas; x++) {
                double dist = Math.hypot(x - cx, y - cy);
                if (dist <= 3.6) {
                    tipoSuelo[x][y] = SUELO_ARENA;
                } else if (dist > 3.6 && dist <= 5.5) {
                    // 4 puentes hacia la Cornucopia (de ancho 2 para poder pasar)
                    boolean puenteNorteSur = (x == 12 || x == 13);
                    boolean puenteEsteOeste = (y == 12 || y == 13);
                    tipoSuelo[x][y] = (puenteNorteSur || puenteEsteOeste) ? SUELO_ARENA : SUELO_AGUA;
                } else if (dist >= 11.4) {
                    tipoSuelo[x][y] = SUELO_BARRO;
                } else {
                    tipoSuelo[x][y] = SUELO_JUNGLA;
                }

                // domo del Capitolio por fuera
                if (dist >= 12.1 || x == 0 || y == 0 || x == columnas - 1 || y == filas - 1) {
                    colocarSimple(new Muro(new Posicion(x, y), true, true));
                }
            }
        }

        // el agua del anillo no se puede cruzar si no es por un puente
        for (int y = 1; y < filas - 1; y++) {
            for (int x = 1; x < columnas - 1; x++) {
                if (tipoSuelo[x][y] == SUELO_AGUA && grid[x][y] == null) {
                    colocarSimple(new Muro(new Posicion(x, y), false, false));
                }
            }
        }

        // 2. Muros dobles de 2 casillas que dividen el Reloj
        int[][] murosDobles = {
                {5, 6}, {17, 6},
                {5, 18}, {17, 18},
                {3, 12}, {20, 12},
                {9, 3}, {14, 3},
                {11, 21}
        };
        for (int[] m : murosDobles) {
            colocarDoble(new Muro(new Posicion(m[0], m[1]), true, false));
        }

        // 3. Setos destruibles dobles en la jungla, sueltan power ups
        int[][] setosDobles = {
                {8, 5}, {15, 5},
                {5, 9}, {18, 9},
                {5, 15}, {18, 15},
                {8, 19}, {15, 19}
        };
        for (int[] s : setosDobles) {
            colocarDoble(new MuroDesc(new Posicion(s[0], s[1]), 30));
        }

        // 4. Cornucopia en el medio
        cornucopia = new NucleoEnergia(new Posicion(cx, cy), 3800);
        colocarSimple(cornucopia);

        // 5. Salidas y spawns en 3 lados del reloj
        Salidas s1 = new Salidas(new Posicion(12, 2), 1);
        Salidas s2 = new Salidas(new Posicion(3, 17), 2);
        Salidas s3 = new Salidas(new Posicion(21, 17), 3);
        salidas.add(s1);
        salidas.add(s2);
        salidas.add(s3);
        colocarSimple(s1);
        colocarSimple(s2);
        colocarSimple(s3);

        spawns.add(new Posicion(12, 4));
        spawns.add(new Posicion(4, 16));
        spawns.add(new Posicion(20, 16));

        // 6. Cristales al inicio cerca de la Cornucopia
        cristales.add(new Cristal(new Posicion(12, 10), 1));
        cristales.add(new Cristal(new Posicion(10, 12), 1));
        cristales.add(new Cristal(new Posicion(14, 12), 1));
        cristales.add(new Cristal(new Posicion(12, 14), 1));

        // 7. Los 3 Agentes de la Paz con sus rutas
        Guardia g1 = new Guardia(new Posicion(8, 7), false);
        g1.agregarPuntoPatrulla(new Posicion(8, 7));
        g1.agregarPuntoPatrulla(new Posicion(16, 7));
        g1.agregarPuntoPatrulla(new Posicion(16, 8));
        g1.agregarPuntoPatrulla(new Posicion(8, 8));

        Guardia g2 = new Guardia(new Posicion(16, 17), true);
        g2.agregarPuntoPatrulla(new Posicion(16, 17));
        g2.agregarPuntoPatrulla(new Posicion(8, 17));
        g2.agregarPuntoPatrulla(new Posicion(8, 16));
        g2.agregarPuntoPatrulla(new Posicion(16, 16));

        Guardia g3 = new Guardia(new Posicion(12, 19), false);
        g3.agregarPuntoPatrulla(new Posicion(12, 19));
        g3.agregarPuntoPatrulla(new Posicion(6, 16));
        g3.agregarPuntoPatrulla(new Posicion(6, 8));
        g3.agregarPuntoPatrulla(new Posicion(12, 5));

        guardias.add(g1);
        guardias.add(g2);
        guardias.add(g3);
    }

    private void colocarSimple(Estructura e) {
        if (e == null || e.getPosicion() == null) {
            return;
        }
        int x = e.getPosicion().getX();
        int y = e.getPosicion().getY();
        if (dentroDeLimites(x, y)) {
            grid[x][y] = e;
            origenBloqueDoble[x][y] = false;
        }
    }

    private void colocarDoble(Estructura e) {
        if (e == null || e.getPosicion() == null) {
            return;
        }
        int x = e.getPosicion().getX();
        int y = e.getPosicion().getY();
        if (dentroDeLimites(x, y) && dentroDeLimites(x + 1, y)) {
            grid[x][y] = e;
            grid[x + 1][y] = e;
            origenBloqueDoble[x][y] = true;
            origenBloqueDoble[x + 1][y] = false;
        }
    }

    public boolean dentroDeLimites(int x, int y) {
        return x >= 0 && x < columnas && y >= 0 && y < filas;
    }

    public synchronized boolean esTransitable(int x, int y) {
        if (!dentroDeLimites(x, y)) {
            return false;
        }
        if (tipoSuelo[x][y] == SUELO_AGUA) {
            return false;
        }
        Estructura e = grid[x][y];
        if (e != null && e.isBloqueaPaso()) {
            return false;
        }
        for (Trampa t : trampas) {
            if (t.isActiva() && t.getPosicion().getX() == x && t.getPosicion().getY() == y
                    && "TrampaMuro".equalsIgnoreCase(t.getTipo())) {
                return false;
            }
        }
        return true;
    }

    // +++++++++++++++++++++++++++++++++++
    // BUSQUEDA DE CAMINO (BFS)
    // +++++++++++++++++++++++++++++++++++

    // busca el camino mas corto esquivando muros, agua y trampas
    public Posicion siguientePasoBFS(Posicion origen, Posicion destino) {
        if (origen == null || destino == null || origen.equals(destino)) {
            return origen;
        }
        boolean[][] visitado = new boolean[columnas][filas];
        Posicion[][] padre = new Posicion[columnas][filas];
        Queue<Posicion> cola = new ArrayDeque<>();

        int ox = origen.getX();
        int oy = origen.getY();
        if (!dentroDeLimites(ox, oy)) {
            return origen;
        }
        visitado[ox][oy] = true;
        cola.add(origen.copia());

        int[][] dirs = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
        boolean encontrado = false;

        while (!cola.isEmpty()) {
            Posicion actual = cola.poll();
            if (actual.equals(destino)) {
                encontrado = true;
                break;
            }
            for (int[] d : dirs) {
                int nx = actual.getX() + d[0];
                int ny = actual.getY() + d[1];
                if (!dentroDeLimites(nx, ny) || visitado[nx][ny]) {
                    continue;
                }
                Posicion cand = new Posicion(nx, ny);
                if (!esTransitable(nx, ny) && !cand.equals(destino)) {
                    continue;
                }
                visitado[nx][ny] = true;
                padre[nx][ny] = actual;
                cola.add(cand);
            }
        }

        if (!encontrado) {
            return origen;
        }
        Posicion paso = destino.copia();
        while (padre[paso.getX()][paso.getY()] != null
                && !padre[paso.getX()][paso.getY()].equals(origen)) {
            paso = padre[paso.getX()][paso.getY()];
        }
        if (paso == null || !esTransitable(paso.getX(), paso.getY())) {
            return origen;
        }
        return paso;
    }

    // revisa si hay algun muro en el medio de los dos puntos
    public boolean tieneLineaDeVision(Posicion a, Posicion b) {
        if (a == null || b == null) {
            return false;
        }
        int x0 = a.getX();
        int y0 = a.getY();
        int x1 = b.getX();
        int y1 = b.getY();
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        if (steps == 0) {
            return true;
        }
        for (int i = 1; i < steps; i++) {
            int cx = (int) Math.round(x0 + (x1 - x0) * (i / (double) steps));
            int cy = (int) Math.round(y0 + (y1 - y0) * (i / (double) steps));
            Estructura e = getEstructura(cx, cy);
            if (e != null && e.isBloqueaVision()) {
                return false;
            }
        }
        return true;
    }

    // +++++++++++++++++++++++++++++++++++
    // CICLO DE LA ARENA
    // +++++++++++++++++++++++++++++++++++

    // actualiza todo lo que pasa en la arena en cada tick
    public synchronized void actualizarArena(List<Player> jugadoresActivos, long ahoraMs) {
        // 1. la Cornucopia va soltando cristales sin apilarlos en la misma casilla
        if (cornucopia != null && cornucopia.listoParaGenerar(ahoraMs) && cristales.size() < 18) {
            int[][] slots = {{12, 10}, {14, 12}, {12, 14}, {10, 12}, {11, 11}, {13, 13}};
            int inicio = (int) ((ahoraMs / 1000L) % slots.length);
            for (int k = 0; k < slots.length; k++) {
                int[] s = slots[(inicio + k) % slots.length];
                Posicion candidato = new Posicion(s[0], s[1]);
                if (esTransitable(s[0], s[1]) && !hayCristalEn(candidato)) {
                    cristales.add(cornucopia.generarCristal(candidato, ahoraMs));
                    break;
                }
            }
        }

        // 2. efectos, cosas que genero cada jugador y respawn
        if (jugadoresActivos != null) {
            for (Player p : jugadoresActivos) {
                if (p == null) {
                    continue;
                }
                p.actualizarEfectos(ahoraMs);
                proyectiles.addAll(p.extraerProyectilesGenerados());
                for (Trampa t : p.extraerTrampasGeneradas()) {
                    if (t == null) {
                        continue;
                    }
                    if ("TrampaMuro".equalsIgnoreCase(t.getTipo())
                            || esTransitable(t.getPosicion().getX(), t.getPosicion().getY())) {
                        trampas.add(t);
                    } else {
                        t.setActiva(false);
                    }
                }
                colocarCristalesDerramados(p.extraerCristalesDerramados(), p.getPosicion());
                if (p.isIncapacitado()) {
                    p.respawnEn(ahoraMs);
                }
            }
        }

        // 3. mover proyectiles (respetando getPasosPorTick) y ver a que le dan
        Iterator<Proyectil> itPr = proyectiles.iterator();
        while (itPr.hasNext()) {
            Proyectil pr = itPr.next();
            if (!pr.isActivo()) {
                itPr.remove();
                continue;
            }
            int pasos = pr.isRecienCreado() ? 1 : pr.getPasosPorTick();
            for (int paso = 0; paso < pasos && pr.isActivo(); paso++) {
                if (pr.isRecienCreado()) {
                    pr.marcarIniciado();
                } else {
                    pr.avanzar();
                }
                if (!pr.isActivo()) {
                    break;
                }
                Posicion pos = pr.getPosicion();
                if (!dentroDeLimites(pos.getX(), pos.getY())) {
                    pr.desactivar();
                    break;
                }
                Estructura est = getEstructura(pos.getX(), pos.getY());
                if (est instanceof MuroDesc) {
                    MuroDesc md = (MuroDesc) est;
                    if (!md.isDestruido()) {
                        md.recibirDano(pr.getDano());
                        if (md.isDestruido()) {
                            soltarBonus(md.destruirYSoltarBonus(pos));
                        }
                        if (!pr.isPerforante()) {
                            pr.desactivar();
                            break;
                        }
                    }
                } else if ((est instanceof Muro && tipoSuelo[pos.getX()][pos.getY()] != SUELO_AGUA)
                        || est instanceof NucleoEnergia) {
                    pr.desactivar();
                    break;
                }

                // proyectiles pueden danar/romper muros artificiales del saboteador
                for (Trampa t : trampas) {
                    if (t.isActiva() && "TrampaMuro".equalsIgnoreCase(t.getTipo())
                            && t.colisionar(pos) && pr.registrarImpacto(t)) {
                        t.setHp(t.getHp() - pr.getDano());
                        if (t.getHp() <= 0) {
                            t.setActiva(false);
                        }
                        if (!pr.isPerforante()) {
                            pr.desactivar();
                            break;
                        }
                    }
                }

                if (pr.isActivo()) {
                    for (Guardia g : guardias) {
                        if (g.colisionar(pos) && pr.registrarImpacto(g)) {
                            g.recibirDano(pr.getDano());
                            if (!pr.isPerforante()) {
                                pr.desactivar();
                                break;
                            }
                        }
                    }
                }
                if (pr.isActivo() && jugadoresActivos != null) {
                    for (Player p : jugadoresActivos) {
                        if (p == null || p.isIncapacitado()) {
                            continue;
                        }
                        if (pr.getDuenoId() != 0 && pr.getDuenoId() == p.getDuenoId()) {
                            continue;
                        }
                        if (pr.colisionar(p.getPosicion()) && pr.registrarImpacto(p)) {
                            p.recibirDano(pr.getDano(), ahoraMs);
                            if (!pr.isPerforante()) {
                                pr.desactivar();
                                break;
                            }
                        }
                    }
                }
            }
            if (!pr.isActivo()) {
                itPr.remove();
            }
        }

        // 4. que piensen los guardias //Actualizacion de guardias para comportamiento de modo supervivencia
        for (Guardia g : guardias) {
        if (modoSupervivencia) {
            g.pensarSupervivencia(this, jugadoresActivos, ahoraMs);
        } else {
            g.pensar(this, jugadoresActivos, ahoraMs);
        }
}

        // 5. revisar si alguien piso una trampa
        Iterator<Trampa> itTr = trampas.iterator();
        while (itTr.hasNext()) {
            Trampa t = itTr.next();
            if (!t.isActiva()) {
                itTr.remove();
                continue;
            }
            if ("TrampaMuro".equalsIgnoreCase(t.getTipo())) {
                continue;
            }
            boolean activada = false;
            for (Guardia g : guardias) {
                if (g.isVivo() && t.colisionar(g.getPosicion())) {
                    t.activar(g, ahoraMs);
                    activada = true;
                    break;
                }
            }
            if (!activada && jugadoresActivos != null) {
                for (Player p : jugadoresActivos) {
                    if (p == null || p.isIncapacitado()) {
                        continue;
                    }
                    if (t.getDuenoId() != 0 && t.getDuenoId() == p.getDuenoId()) {
                        continue;
                    }
                    if (t.colisionar(p.getPosicion())) {
                        t.activar(p, ahoraMs);
                        activada = true;
                        break;
                    }
                }
            }
            if (activada || !t.isActiva()) {
                itTr.remove();
            }
        }

        // 6. recoger los cristales que se cayeron en este mismo ciclo
        if (jugadoresActivos != null) {
            for (Player p : jugadoresActivos) {
                if (p != null) {
                    colocarCristalesDerramados(p.extraerCristalesDerramados(), p.getPosicion());
                }
            }
        }
    }

    public synchronized void colocarCristalesDerramados(List<Cristal> derramados, Posicion origen) {
        if (derramados == null || derramados.isEmpty()) {
            return;
        }
        for (Cristal c : derramados) {
            if (c == null || c.getPosicion() == null) {
                continue;
            }
            Posicion pos = c.getPosicion();
            if (esTransitable(pos.getX(), pos.getY())) {
                cristales.add(c);
                continue;
            }
            Posicion valida = buscarCeldaTransitableCercana(origen != null ? origen : pos);
            if (valida != null) {
                c.setPosicion(valida);
                cristales.add(c);
            }
        }
    }

    private Posicion buscarCeldaTransitableCercana(Posicion centro) {
        if (centro == null) {
            return null;
        }
        int cx = centro.getX();
        int cy = centro.getY();
        if (esTransitable(cx, cy)) {
            return new Posicion(cx, cy);
        }
        for (int r = 1; r <= 3; r++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dx = -r; dx <= r; dx++) {
                    if (Math.abs(dx) != r && Math.abs(dy) != r) {
                        continue;
                    }
                    int nx = cx + dx;
                    int ny = cy + dy;
                    if (esTransitable(nx, ny)) {
                        return new Posicion(nx, ny);
                    }
                }
            }
        }
        return null;
    }

    private boolean hayCristalEn(Posicion pos) {
        for (Cristal c : cristales) {
            if (c != null && c.colisionar(pos)) {
                return true;
            }
        }
        return false;
    }

    private void soltarBonus(PowerUps bonus) {
        if (bonus != null) {
            powerUps.add(bonus);
        }
    }

    public synchronized boolean moverJugador(Player jugador, String direccion) {
        return moverJugador(jugador, direccion, System.currentTimeMillis());
    }

    public synchronized boolean moverJugador(Player jugador, String direccion, long ahoraMs) {
        if (jugador == null || !Player.esDireccionValida(direccion)) {
            return false;
        }
        jugador.setDireccion(direccion);
        if (!jugador.puedeActuar(ahoraMs) || !jugador.puedeMoverse(ahoraMs)) {
            return false;
        }
        Posicion actual = jugador.getPosicion();
        int nx = actual.getX();
        int ny = actual.getY();
        if (Player.DIR_ARRIBA.equals(direccion)) {
            ny--;
        } else if (Player.DIR_ABAJO.equals(direccion)) {
            ny++;
        } else if (Player.DIR_IZQUIERDA.equals(direccion)) {
            nx--;
        } else if (Player.DIR_DERECHA.equals(direccion)) {
            nx++;
        }
        romperSetoAlContacto(jugador, nx, ny, ahoraMs);
        if (!esTransitable(nx, ny)) {
            return false;
        }
        jugador.moverEnDireccion(direccion, ahoraMs);
        jugador.registrarPaso(ahoraMs);
        recogerObjetosEnCelda(jugador, ahoraMs);
        return true;
    }

    public void romperSetoAlContacto(Player player, int x, int y) {
        romperSetoAlContacto(player, x, y, System.currentTimeMillis());
    }

    public void romperSetoAlContacto(Player player, int x, int y, long ahoraMs) {
        if (player == null || !player.isEscudoActivo(ahoraMs)) {
            return;
        }
        Estructura est = getEstructura(x, y);
        if (est instanceof MuroDesc) {
            MuroDesc md = (MuroDesc) est;
            if (!md.isDestruido()) {
                soltarBonus(md.destruirYSoltarBonus(new Posicion(x, y)));
            }
        }
    }

    public synchronized void recogerObjetosEnCelda(Player p) {
        recogerObjetosEnCelda(p, System.currentTimeMillis());
    }

    public synchronized void recogerObjetosEnCelda(Player p, long ahoraMs) {
        if (p == null || p.isIncapacitado()) {
            return;
        }
        Iterator<Cristal> itC = cristales.iterator();
        while (itC.hasNext()) {
            Cristal c = itC.next();
            if (c.colisionar(p.getPosicion())) {
                c.modificar(p, ahoraMs);
                p.recalcularVelocidad(ahoraMs);
                itC.remove();
            }
        }
        Iterator<PowerUps> itP = powerUps.iterator();
        while (itP.hasNext()) {
            PowerUps pu = itP.next();
            if (pu.colisionar(p.getPosicion())) {
                pu.modificar(p, ahoraMs);
                itP.remove();
            }
        }
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public int getTipoSuelo(int x, int y) {
        return dentroDeLimites(x, y) ? tipoSuelo[x][y] : SUELO_JUNGLA;
    }

    public Estructura getEstructura(int x, int y) {
        return dentroDeLimites(x, y) ? grid[x][y] : null;
    }

    public boolean esOrigenBloqueDoble(int x, int y) {
        return dentroDeLimites(x, y) && origenBloqueDoble[x][y];
    }

    public boolean esParteDeBloqueDoble(int x, int y) {
        if (!dentroDeLimites(x, y) || grid[x][y] == null) {
            return false;
        }
        return origenBloqueDoble[x][y] || (x > 0 && origenBloqueDoble[x - 1][y] && grid[x - 1][y] == grid[x][y]);
    }

    public NucleoEnergia getCornucopia() {
        return cornucopia;
    }

    public List<Salidas> getSalidas() {
        return new ArrayList<>(salidas);
    }

    public List<Cristal> getCristales() {
        return new ArrayList<>(cristales);
    }

    public List<PowerUps> getPowerUps() {
        return new ArrayList<>(powerUps);
    }

    public List<Guardia> getGuardias() {
        return new ArrayList<>(guardias);
    }

    public List<Proyectil> getProyectiles() {
        return new ArrayList<>(proyectiles);
    }

    public List<Trampa> getTrampas() {
        return new ArrayList<>(trampas);
    }

    public List<Posicion> getSpawns() {
        return new ArrayList<>(spawns);
    }


//Métodos necesarios para modo supervivencia 
        public synchronized void setModoSupervivencia(boolean modoSupervivencia) {
            this.modoSupervivencia = modoSupervivencia;
    }

    public synchronized boolean isModoSupervivencia() {
        return modoSupervivencia;
    }

    public synchronized int contarGuardiasVivos() {
        int vivos = 0;
        for (Guardia g : guardias) {
            if (g != null && g.isVivo()) {
                vivos++;
            }
        }
        return vivos;
    }

    public synchronized boolean generarGuardiaHorda() {
        if (cornucopia == null || cornucopia.isDestruido()
                || contarGuardiasVivos() >= MAX_GUARDIAS_HORDA_VIVOS) {
            return false;
        }
        int[][] slots = {
            {12, 3}, {12, 20},
            {3, 10}, {21, 10},
            {3, 14}, {21, 14}
        };
        for (int i = 0; i < slots.length; i++) {
            int[] s = slots[(indiceSpawnHorda + i) % slots.length];
            Posicion candidato = new Posicion(s[0], s[1]);
            if (esTransitable(s[0], s[1]) && !hayGuardiaVivoEn(candidato)) {
                Guardia guardia = new Guardia(candidato, (indiceSpawnHorda % 2) == 1);
                guardia.setAsediaNucleo(true);
                guardias.add(guardia);
                indiceSpawnHorda = (indiceSpawnHorda + 1) % slots.length;
                return true;
            }
        }
            return false;
    }

    private boolean hayGuardiaVivoEn(Posicion pos) {
    for (Guardia g : guardias) {
        if (g != null && g.colisionar(pos)) {
            return true;
        }
    }
        return false;
    }
}