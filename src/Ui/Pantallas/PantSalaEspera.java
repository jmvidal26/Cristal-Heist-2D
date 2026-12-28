package Ui.Pantallas;

import Red.ClienteArena;
import Seleccion.Jugador;
import Ui.GestorPantallas;
import Ui.SesionPartida;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.Timer;

public class PantSalaEspera extends Pantalla {

    private final JLabel lblInfoSala = new JLabel();
    private final JLabel lblTuTributo = new JLabel();
    private final JLabel lblContador = new JLabel();
    private final JLabel lblJugadores = new JLabel();
    private final JLabel lblEstado = new JLabel();
    private final Timer timerActualizacion;

    public PantSalaEspera(GestorPantallas gestor, SesionPartida sesion) {
        super(gestor, sesion);
        setBackground(new Color(24, 28, 36));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 12, 8, 12);

        JLabel titulo = new JLabel("SALA DE ESPERA");
        titulo.setForeground(new Color(100, 220, 255));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        gbc.gridy = 0;
        add(titulo, gbc);

        configurarLabel(lblInfoSala, Color.LIGHT_GRAY, 15, 1, gbc);
        configurarLabel(lblTuTributo, Color.WHITE, 16, 2, gbc);
        configurarLabel(lblContador, new Color(120, 255, 160), 22, 3, gbc);
        configurarLabel(lblJugadores, Color.WHITE, 16, 4, gbc);
        configurarLabel(lblEstado, new Color(255, 210, 100), 14, 5, gbc);

        JButton btnSalirSala = new JButton("Salir de la Sala");
        btnSalirSala.addActionListener(e -> {
            sesion.cerrarRed();
            gestor.irA("SELECCION");
        });
        gbc.gridy = 6;
        add(btnSalirSala, gbc);

        timerActualizacion = new Timer(200, e -> actualizarDesdeRed());
    }

    private void configurarLabel(JLabel lbl, Color color, int tamano, int fila, GridBagConstraints gbc) {
        lbl.setForeground(color);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, tamano));
        gbc.gridy = fila;
        add(lbl, gbc);
    }

    private void actualizarDesdeRed() {
        ClienteArena cliente = sesion.getCliente();
        if (cliente == null) {
            timerActualizacion.stop();
            return;
        }

        if (cliente.getModoJuego() != null && !cliente.getModoJuego().isEmpty()) {
            sesion.setModoJuego(cliente.getModoJuego());
        }

        String rol = sesion.getEsHost() ? "HOST" : "CLIENTE";
        lblInfoSala.setText("Rol: " + rol + " | Servidor: " + sesion.getHost() + ":" + sesion.getPuerto()
                + " | Modo: " + sesion.getModoJuego());

        lblContador.setText("Jugadores: " + cliente.getJugadoresEnSala() + " / " + cliente.getMaxJugadores());
        String nombres = cliente.getNombresSala();
        lblJugadores.setText("En sala: " + (nombres == null || nombres.isEmpty() ? "Esperando..." : nombres));

        if (cliente.getUltimoError() != null && !cliente.getUltimoError().isEmpty()) {
            lblEstado.setText(cliente.getUltimoError());
        }

        if (!cliente.isConectado()) {
            timerActualizacion.stop();
            lblEstado.setText("Conexión cerrada con el servidor.");
            return;
        }

        if (cliente.isPartidaIniciada()) {
            timerActualizacion.stop();
            gestor.irA("ARENA");
        }
    }

    @Override
    public void onEnter() {
        Jugador j = sesion.getJugadorLocal();
        if (j != null) {
            lblTuTributo.setText("Tu tributo: " + j.getNombre() + " — " + j.getClase()
                    + " (" + j.getDistrito() + ") | Decorador: " + j.getDecorador());
        }
        lblEstado.setText("Esperando a que se conecten 3 jugadores...");
        actualizarDesdeRed();
        timerActualizacion.start();
    }

    @Override
    public void onExit() {
        timerActualizacion.stop();
    }
}