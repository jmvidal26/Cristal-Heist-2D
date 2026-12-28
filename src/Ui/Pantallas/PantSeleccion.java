package Ui.Pantallas;

import Excepciones.ArenaLlenaException;
import Excepciones.DatosInvalidosException;
import Red.ClienteArena;
import Red.ProtocoloRed;
import Red.ServidorArena;
import Seleccion.Jugador;
import Seleccion.ModoSeleccion;
import Ui.GestorPantallas;
import Ui.SesionPartida;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class PantSeleccion extends Pantalla {

    private final JTextField txtNombre = new JTextField("Tributo", 14);
    private final JComboBox<String> cmbClase = new JComboBox<>(new String[]{
        ModoSeleccion.CLASE_TIRADOR,
        ModoSeleccion.CLASE_TANQUE,
        ModoSeleccion.CLASE_SABOTEADOR
    });
    private final JComboBox<String> cmbDecorador = new JComboBox<>(new String[]{
        ModoSeleccion.DEC_NINGUNO,
        ModoSeleccion.DEC_CLON
    });
    private final JComboBox<String> cmbModo = new JComboBox<>(new String[]{
        ProtocoloRed.MODO_EXTRACCION,
        ProtocoloRed.MODO_SUPERVIVENCIA
    });
    private final JTextField txtHost = new JTextField(ProtocoloRed.HOST_DEFECTO, 14);
    private final JTextField txtPuerto = new JTextField(String.valueOf(ProtocoloRed.PUERTO_DEFECTO), 14);

    private final JLabel lblEstado = new JLabel(" ");
    private final JButton btnCrear = new JButton("Crear Sala (Host)");
    private final JButton btnUnirse = new JButton("Unirse a Sala");
    private final JButton btnVolver = new JButton("Volver");

    public PantSeleccion(GestorPantallas gestor, SesionPartida sesion) {
        super(gestor, sesion);
        setBackground(new Color(24, 28, 36));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel("CONFIGURAR TRIBUTO Y SALA");
        titulo.setForeground(new Color(100, 220, 255));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titulo, gbc);

        gbc.gridwidth = 1;
        agregarFila("Nombre:", txtNombre, 1, gbc);
        agregarFila("Clase:", cmbClase, 2, gbc);
        agregarFila("Decorador:", cmbDecorador, 3, gbc);
        agregarFila("Modo (solo Host):", cmbModo, 4, gbc);
        agregarFila("IP del Servidor:", txtHost, 5, gbc);
        agregarFila("Puerto:", txtPuerto, 6, gbc);

        lblEstado.setForeground(new Color(255, 210, 100));
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        add(lblEstado, gbc);

        JPanel panelBotones = new JPanel();
        panelBotones.setOpaque(false);
        panelBotones.add(btnCrear);
        panelBotones.add(btnUnirse);
        panelBotones.add(btnVolver);
        gbc.gridy = 8;
        add(panelBotones, gbc);

        btnCrear.addActionListener(e -> iniciarConexion(true));
        btnUnirse.addActionListener(e -> iniciarConexion(false));
        btnVolver.addActionListener(e -> gestor.irA("TITULO"));
    }

    private void agregarFila(String etiqueta, javax.swing.JComponent campo, int fila, GridBagConstraints gbc) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
        gbc.gridx = 0;
        gbc.gridy = fila;
        add(lbl, gbc);

        gbc.gridx = 1;
        add(campo, gbc);
    }

    private void iniciarConexion(boolean crearServidor) {
        ModoSeleccion validador = new ModoSeleccion();
        String nombre = txtNombre.getText().trim();
        String clase = (String) cmbClase.getSelectedItem();
        String decorador = (String) cmbDecorador.getSelectedItem();
        String modo = (String) cmbModo.getSelectedItem();
        String host = crearServidor ? ProtocoloRed.HOST_DEFECTO : txtHost.getText().trim();
        String textoPuerto = txtPuerto.getText().trim();

        if (!crearServidor && host.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes indicar la IP del servidor.", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Jugador jugador;
        int puerto;
        try {
            validador.validarPuerto(textoPuerto);
            puerto = Integer.parseInt(textoPuerto);
            jugador = validador.registrarJugador(nombre, clase, decorador);
        } catch (DatosInvalidosException | ArenaLlenaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Datos inválidos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        sesion.cerrarRed();
        sesion.setJugadorLocal(jugador);
        sesion.setModoJuego(modo);
        sesion.setHost(host);
        sesion.setPuerto(puerto);
        sesion.setEsHost(crearServidor);

        bloquearBotones(true);
        lblEstado.setText(crearServidor ? "Iniciando servidor local..." : "Conectando a " + host + ":" + puerto + "...");

        new Thread(() -> {
            if (crearServidor) {
                ServidorArena servidor = new ServidorArena(puerto, modo);
                sesion.setServidor(servidor);
                Thread hiloSrv = new Thread(servidor::iniciar, "Hilo-ServidorArena");
                hiloSrv.setDaemon(true);
                hiloSrv.start();
                try {
                    Thread.sleep(250);
                } catch (InterruptedException ignored) {
                }
            }

            ClienteArena cliente = new ClienteArena();
            boolean conectado = cliente.conectar(host, puerto, jugador.getNombre(), jugador.getClase(), jugador.getDecorador());

            SwingUtilities.invokeLater(() -> {
                bloquearBotones(false);
                if (conectado) {
                    sesion.setCliente(cliente);
                    lblEstado.setText(" ");
                    gestor.irA("SALA_ESPERA");
                } else {
                    sesion.cerrarRed();
                    lblEstado.setText("Error: " + cliente.getUltimoError());
                    JOptionPane.showMessageDialog(this, cliente.getUltimoError(), "Error de conexión", JOptionPane.ERROR_MESSAGE);
                }
            });
        }, "Hilo-Conexion").start();
    }

    private void bloquearBotones(boolean bloqueado) {
        btnCrear.setEnabled(!bloqueado);
        btnUnirse.setEnabled(!bloqueado);
        btnVolver.setEnabled(!bloqueado);
    }

    @Override
    public void onEnter() {
        sesion.cerrarRed();
        bloquearBotones(false);
        lblEstado.setText(" ");
    }

    @Override
    public void onExit() {
    }
}