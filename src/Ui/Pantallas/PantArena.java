package Ui.Pantallas;

import Estructuras.Estructura;
import Estructuras.Laberinto;
import Estructuras.Muro;
import Jugador_utils.Player;
import Red.ClienteArena;
import Red.EstadoArena;
import Red.ProtocoloRed;
import Ui.GestorPantallas;
import Ui.SesionPartida;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.Timer;

public class PantArena extends Pantalla {

    private static final int TILE = 22;
    private static final int OFFSET_X = 10;
    private static final int OFFSET_Y = 13;
    private static final int HUD_X = OFFSET_X + (25 * TILE) + 10; // 570

    private final Laberinto mapaBase = Laberinto.getInstance();
    private final Timer timerRender;
    private EstadoArena estadoActual;

    public PantArena(GestorPantallas gestor, SesionPartida sesion) {
        super(gestor, sesion);
        setBackground(new Color(18, 22, 28));
        setFocusable(true);
        configurarControles();

        // Refresca la pantalla ~25 veces por segundo
        timerRender = new Timer(40, e -> actualizarDesdeRed());
    }

    private void configurarControles() {
        InputMap im = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        vincularTecla(im, am, KeyEvent.VK_W, "MOV_ARRIBA", () -> enviarMovimiento(Player.DIR_ARRIBA));
        vincularTecla(im, am, KeyEvent.VK_UP, "MOV_ARRIBA", () -> enviarMovimiento(Player.DIR_ARRIBA));

        vincularTecla(im, am, KeyEvent.VK_S, "MOV_ABAJO", () -> enviarMovimiento(Player.DIR_ABAJO));
        vincularTecla(im, am, KeyEvent.VK_DOWN, "MOV_ABAJO", () -> enviarMovimiento(Player.DIR_ABAJO));

        vincularTecla(im, am, KeyEvent.VK_A, "MOV_IZQ", () -> enviarMovimiento(Player.DIR_IZQUIERDA));
        vincularTecla(im, am, KeyEvent.VK_LEFT, "MOV_IZQ", () -> enviarMovimiento(Player.DIR_IZQUIERDA));

        vincularTecla(im, am, KeyEvent.VK_D, "MOV_DER", () -> enviarMovimiento(Player.DIR_DERECHA));
        vincularTecla(im, am, KeyEvent.VK_RIGHT, "MOV_DER", () -> enviarMovimiento(Player.DIR_DERECHA));

        vincularTecla(im, am, KeyEvent.VK_SPACE, "ATACAR", () -> {
            ClienteArena c = sesion.getCliente();
            if (c != null) c.enviarAtaque();
        });

        vincularTecla(im, am, KeyEvent.VK_E, "HABILIDAD", () -> {
            ClienteArena c = sesion.getCliente();
            if (c != null) c.enviarHabilidad();
        });

        vincularTecla(im, am, KeyEvent.VK_ESCAPE, "SALIR", () -> {
            sesion.cerrarRed();
            gestor.irA("TITULO");
        });
    }

    private void vincularTecla(InputMap im, ActionMap am, int keyCode, String accion, Runnable tarea) {
        im.put(KeyStroke.getKeyStroke(keyCode, 0), accion);
        am.put(accion, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isShowing()) {
                    tarea.run();
                }
            }
        });
    }

    private void enviarMovimiento(String direccion) {
        ClienteArena c = sesion.getCliente();
        if (c != null) {
            c.enviarMovimiento(direccion);
        }
    }

    private void actualizarDesdeRed() {
        ClienteArena cliente = sesion.getCliente();
        if (cliente == null) {
            timerRender.stop();
            return;
        }

        estadoActual = cliente.getUltimoEstado();

        if (cliente.isPartidaTerminada()) {
            timerRender.stop();
            sesion.setResultadoFinal(cliente.getResultadoFinal());
            sesion.setNombreGanador(cliente.getGanadorFinal());
            gestor.irA("RESULTADOS");
            return;
        }

        if (!cliente.isConectado()) {
            timerRender.stop();
            sesion.setResultadoFinal("DESCONECTADO");
            sesion.setNombreGanador(cliente.getUltimoError());
            gestor.irA("RESULTADOS");
            return;
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        dibujarMapaBase(g2);

        if (estadoActual == null) {
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            g2.drawString("Esperando primer estado del servidor...", OFFSET_X + 120, OFFSET_Y + 270);
            return;
        }

        dibujarSetos(g2, estadoActual);
        dibujarNucleo(g2, estadoActual);
        dibujarSalidas(g2, estadoActual);
        dibujarTrampas(g2, estadoActual);
        dibujarPowerUps(g2, estadoActual);
        dibujarCristales(g2, estadoActual);
        dibujarClones(g2, estadoActual);
        dibujarGuardias(g2, estadoActual);
        dibujarJugadores(g2, estadoActual);
        dibujarProyectiles(g2, estadoActual);
        dibujarHud(g2, estadoActual);
    }

    private void dibujarMapaBase(Graphics2D g2) {
        int cols = mapaBase.getColumnas();
        int filas = mapaBase.getFilas();

        for (int y = 0; y < filas; y++) {
            for (int x = 0; x < cols; x++) {
                int px = OFFSET_X + x * TILE;
                int py = OFFSET_Y + y * TILE;

                int suelo = mapaBase.getTipoSuelo(x, y);
                switch (suelo) {
                    case Laberinto.SUELO_ARENA:
                        g2.setColor(new Color(208, 186, 134));
                        break;
                    case Laberinto.SUELO_AGUA:
                        g2.setColor(new Color(45, 115, 175));
                        break;
                    case Laberinto.SUELO_BARRO:
                        g2.setColor(new Color(115, 86, 60));
                        break;
                    default: // SUELO_JUNGLA
                        g2.setColor(new Color(46, 92, 54));
                        break;
                }
                g2.fillRect(px, py, TILE, TILE);

                // Dibuja muros estáticos (los setos destructibles vienen en EstadoArena)
                Estructura est = mapaBase.getEstructura(x, y);
                if (est instanceof Muro) {
                    Muro muro = (Muro) est;
                    if (muro.isCampoEnergia()) {
                        g2.setColor(new Color(30, 60, 120));
                        g2.fillRect(px, py, TILE, TILE);
                        g2.setColor(new Color(90, 210, 255));
                        g2.drawRect(px + 1, py + 1, TILE - 3, TILE - 3);
                    } else if (suelo != Laberinto.SUELO_AGUA) {
                        g2.setColor(new Color(75, 78, 86));
                        g2.fillRect(px, py, TILE, TILE);
                        g2.setColor(new Color(50, 52, 58));
                        g2.drawRect(px, py, TILE - 1, TILE - 1);
                    }
                }
            }
        }
    }

    private void dibujarSetos(Graphics2D g2, EstadoArena estado) {
        for (EstadoArena.DatoObjeto seto : estado.getSetos()) {
            if ("SUELO".equals(seto.tipo) || seto.extra <= 0) {
                continue;
            }
            int px = OFFSET_X + seto.x * TILE;
            int py = OFFSET_Y + seto.y * TILE;
            int ancho = mapaBase.esOrigenBloqueDoble(seto.x, seto.y) ? TILE * 2 : TILE;

            boolean danado = "SETO_DANADO".equals(seto.tipo);
            g2.setColor(danado ? new Color(110, 135, 55) : new Color(28, 125, 45));
            g2.fillRoundRect(px + 1, py + 1, ancho - 2, TILE - 2, 6, 6);
            g2.setColor(new Color(15, 70, 25));
            g2.drawRoundRect(px + 1, py + 1, ancho - 2, TILE - 2, 6, 6);
        }
    }

    private void dibujarNucleo(Graphics2D g2, EstadoArena estado) {
        int px = OFFSET_X + 12 * TILE;
        int py = OFFSET_Y + 12 * TILE;
        boolean vivo = estado.getNucleoHp() > 0;
        g2.setColor(vivo ? new Color(245, 200, 60) : new Color(90, 90, 90));
        g2.fillRect(px + 1, py + 1, TILE - 2, TILE - 2);
        g2.setColor(Color.WHITE);
        g2.drawRect(px + 1, py + 1, TILE - 2, TILE - 2);
    }

    private void dibujarSalidas(Graphics2D g2, EstadoArena estado) {
        for (EstadoArena.DatoSalida s : estado.getSalidas()) {
            int px = OFFSET_X + s.x * TILE;
            int py = OFFSET_Y + s.y * TILE;
            g2.setColor(s.enCuentaRegresiva ? new Color(255, 190, 40) : new Color(70, 220, 140));
            g2.drawRect(px + 1, py + 1, TILE - 2, TILE - 2);
            g2.drawRect(px + 3, py + 3, TILE - 6, TILE - 6);

            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.setColor(Color.WHITE);
            String texto = s.enCuentaRegresiva ? (s.cuentaRegresiva + "s") : String.valueOf(s.cristalesDepositados);
            g2.drawString(texto, px + 4, py + 15);
        }
    }

    private void dibujarTrampas(Graphics2D g2, EstadoArena estado) {
        for (EstadoArena.DatoObjeto t : estado.getTrampas()) {
            int px = OFFSET_X + t.x * TILE;
            int py = OFFSET_Y + t.y * TILE;
            g2.setColor(new Color(220, 110, 40));
            g2.drawLine(px + 4, py + 4, px + TILE - 4, py + TILE - 4);
            g2.drawLine(px + TILE - 4, py + 4, px + 4, py + TILE - 4);
        }
    }

    private void dibujarPowerUps(Graphics2D g2, EstadoArena estado) {
        for (EstadoArena.DatoObjeto pu : estado.getPowerUps()) {
            int px = OFFSET_X + pu.x * TILE;
            int py = OFFSET_Y + pu.y * TILE;
            g2.setColor(new Color(210, 90, 255));
            g2.fillOval(px + 5, py + 5, TILE - 10, TILE - 10);
            g2.setColor(Color.WHITE);
            g2.drawOval(px + 5, py + 5, TILE - 10, TILE - 10);
        }
    }

    private void dibujarCristales(Graphics2D g2, EstadoArena estado) {
        for (EstadoArena.DatoObjeto c : estado.getCristales()) {
            int cx = OFFSET_X + c.x * TILE + TILE / 2;
            int cy = OFFSET_Y + c.y * TILE + TILE / 2;
            int[] xs = {cx, cx + 6, cx, cx - 6};
            int[] ys = {cy - 7, cy, cy + 7, cy};
            g2.setColor(new Color(80, 240, 255));
            g2.fillPolygon(xs, ys, 4);
            g2.setColor(Color.WHITE);
            g2.drawPolygon(xs, ys, 4);
        }
    }

    private void dibujarClones(Graphics2D g2, EstadoArena estado) {
        for (EstadoArena.DatoObjeto cl : estado.getClones()) {
            int px = OFFSET_X + cl.x * TILE;
            int py = OFFSET_Y + cl.y * TILE;
            g2.setColor(new Color(180, 220, 255, 140));
            g2.fillOval(px + 3, py + 3, TILE - 6, TILE - 6);
            g2.setColor(Color.CYAN);
            g2.drawOval(px + 3, py + 3, TILE - 6, TILE - 6);
        }
    }

    private void dibujarGuardias(Graphics2D g2, EstadoArena estado) {
        for (EstadoArena.DatoGuardia gu : estado.getGuardias()) {
            if (!gu.vivo) continue;
            int px = OFFSET_X + gu.x * TILE;
            int py = OFFSET_Y + gu.y * TILE;
            g2.setColor(new Color(220, 50, 50));
            g2.fillRect(px + 3, py + 3, TILE - 6, TILE - 6);
            g2.setColor(Color.BLACK);
            g2.drawRect(px + 3, py + 3, TILE - 6, TILE - 6);
        }
    }

    private void dibujarJugadores(Graphics2D g2, EstadoArena estado) {
        ClienteArena cliente = sesion.getCliente();
        int miId = cliente != null ? cliente.getMiId() : -1;

        for (EstadoArena.DatoJugador j : estado.getJugadores()) {
            if (j.incapacitado) continue;
            if (j.invisible && j.id != miId) continue;

            int px = OFFSET_X + j.x * TILE;
            int py = OFFSET_Y + j.y * TILE;

            Color colorBase;
            if (j.id == miId) {
                colorBase = new Color(60, 235, 120); // Tu jugador en verde brillante
            } else if ("Tanque".equalsIgnoreCase(j.clase)) {
                colorBase = new Color(70, 150, 255);
            } else if ("Saboteador".equalsIgnoreCase(j.clase)) {
                colorBase = new Color(255, 165, 50);
            } else {
                colorBase = new Color(255, 240, 90);
            }

            if (j.invisible) {
                colorBase = new Color(colorBase.getRed(), colorBase.getGreen(), colorBase.getBlue(), 110);
            }

            g2.setColor(colorBase);
            g2.fillOval(px + 2, py + 2, TILE - 4, TILE - 4);

            // Indicador de escudo o borde
            g2.setColor(j.escudoActivo ? Color.CYAN : Color.WHITE);
            g2.drawOval(px + 2, py + 2, TILE - 4, TILE - 4);

            // Indicador de dirección hacia donde mira
            dibujarDireccion(g2, px, py, j.direccion);

            // Mini barra de vida sobre el jugador
            if (j.hpMax > 0) {
                int anchoVida = (int) ((TILE - 2) * (Math.max(0, j.hp) / (double) j.hpMax));
                g2.setColor(Color.RED);
                g2.fillRect(px + 1, py - 4, TILE - 2, 3);
                g2.setColor(Color.GREEN);
                g2.fillRect(px + 1, py - 4, anchoVida, 3);
            }
        }
    }

    private void dibujarDireccion(Graphics2D g2, int px, int py, String dir) {
        int cx = px + TILE / 2;
        int cy = py + TILE / 2;
        int dx = 0, dy = 0;
        if (Player.DIR_ARRIBA.equals(dir)) dy = -7;
        else if (Player.DIR_ABAJO.equals(dir)) dy = 7;
        else if (Player.DIR_IZQUIERDA.equals(dir)) dx = -7;
        else if (Player.DIR_DERECHA.equals(dir)) dx = 7;

        g2.setColor(Color.BLACK);
        g2.fillOval(cx + dx - 2, cy + dy - 2, 4, 4);
    }

    private void dibujarProyectiles(Graphics2D g2, EstadoArena estado) {
        for (EstadoArena.DatoObjeto p : estado.getProyectiles()) {
            int px = OFFSET_X + p.x * TILE;
            int py = OFFSET_Y + p.y * TILE;
            g2.setColor(p.extra == 1 ? new Color(255, 80, 255) : Color.YELLOW);
            g2.fillOval(px + 7, py + 7, TILE - 14, TILE - 14);
        }
    }

    private void dibujarHud(Graphics2D g2, EstadoArena estado) {
        g2.setColor(new Color(28, 34, 44));
        g2.fillRoundRect(HUD_X, OFFSET_Y, 140, 550, 10, 10);
        g2.setColor(new Color(70, 85, 105));
        g2.drawRoundRect(HUD_X, OFFSET_Y, 140, 550, 10, 10);

        int x = HUD_X + 10;
        int y = OFFSET_Y + 24;

        g2.setColor(new Color(100, 220, 255));
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2.drawString("MODO: " + estado.getModo(), x, y);
        y += 22;

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(Color.WHITE);

        if (ProtocoloRed.MODO_SUPERVIVENCIA.equals(estado.getModo())) {
            g2.drawString("Tiempo: " + estado.getTiempoRestanteSeg() + "s", x, y);
            y += 18;
            g2.drawString("Equipo: " + estado.getCristalesEquipo() + "/" + estado.getMetaEquipo(), x, y);
            y += 18;
            g2.drawString("Núcleo: " + estado.getNucleoHp() + "/" + estado.getNucleoHpMax(), x, y);
            y += 24;
        } else {
            g2.drawString("Meta: 10 cristales", x, y);
            y += 18;
            g2.drawString("en tu salida", x, y);
            y += 24;
        }

        // Lista de jugadores y stats
        ClienteArena cliente = sesion.getCliente();
        int miId = cliente != null ? cliente.getMiId() : -1;

        g2.setColor(new Color(255, 210, 100));
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("TRIBUTOS", x, y);
        y += 18;

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        for (EstadoArena.DatoJugador j : estado.getJugadores()) {
            g2.setColor(j.id == miId ? new Color(100, 255, 140) : Color.WHITE);
            String marca = j.id == miId ? "> " : "  ";
            g2.drawString(marca + j.nombre + " (" + j.clase.substring(0, 3) + ")", x, y);
            y += 15;

            if (j.incapacitado) {
                g2.setColor(new Color(255, 120, 120));
                g2.drawString("   Respawn: " + ((j.respawnMs + 999) / 1000) + "s", x, y);
            } else {
                g2.setColor(Color.LIGHT_GRAY);
                g2.drawString("   HP:" + j.hp + "/" + j.hpMax + "  C:" + j.cristales, x, y);
            }
            y += 22;
        }

        // Leyenda de controles abajo
        y = OFFSET_Y + 455;
        g2.setColor(new Color(100, 220, 255));
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString("CONTROLES", x, y);
        y += 16;
        g2.setColor(Color.LIGHT_GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.drawString("WASD / Flechas: Mover", x, y); y += 15;
        g2.drawString("Espacio: Atacar", x, y); y += 15;
        g2.drawString("E: Habilidad", x, y); y += 15;
        g2.drawString("ESC: Salir", x, y);
    }

    @Override
    public void onEnter() {
        estadoActual = null;
        requestFocusInWindow();
        timerRender.start();
    }

    @Override
    public void onExit() {
        timerRender.stop();
    }
}