package Ui.Pantallas;

import Ui.GestorPantallas;
import Ui.SesionPartida;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PantResultados extends Pantalla {

    private final JLabel lblResultado = new JLabel();
    private final JLabel lblGanador = new JLabel();
    private final JLabel lblModo = new JLabel();

    public PantResultados(GestorPantallas gestor, SesionPartida sesion) {
        super(gestor, sesion);
        setBackground(new Color(24, 28, 36));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 12, 10, 12);

        JLabel titulo = new JLabel("FIN DE LA PARTIDA");
        titulo.setForeground(new Color(100, 220, 255));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 30));
        gbc.gridy = 0;
        add(titulo, gbc);

        lblResultado.setForeground(new Color(255, 210, 100));
        lblResultado.setFont(new Font("SansSerif", Font.BOLD, 22));
        gbc.gridy = 1;
        add(lblResultado, gbc);

        lblGanador.setForeground(Color.WHITE);
        lblGanador.setFont(new Font("SansSerif", Font.PLAIN, 18));
        gbc.gridy = 2;
        add(lblGanador, gbc);

        lblModo.setForeground(Color.LIGHT_GRAY);
        lblModo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        gbc.gridy = 3;
        add(lblModo, gbc);

        JPanel botones = new JPanel();
        botones.setOpaque(false);

        JButton btnOtraVez = new JButton("Jugar otra vez");
        btnOtraVez.addActionListener(e -> {
            sesion.cerrarRed();
            gestor.irA("SELECCION");
        });

        JButton btnTitulo = new JButton("Menú Principal");
        btnTitulo.addActionListener(e -> {
            sesion.cerrarRed();
            gestor.irA("TITULO");
        });

        botones.add(btnOtraVez);
        botones.add(btnTitulo);
        gbc.gridy = 4;
        add(botones, gbc);
    }

    @Override
    public void onEnter() {
        String resultado = sesion.getResultadoFinal();
        String ganador = sesion.getNombreGanador();

        lblResultado.setText("Resultado: " + (resultado == null || resultado.isEmpty() ? "TERMINADA" : resultado));
        lblGanador.setText("Detalle / Ganador: " + (ganador == null || ganador.isEmpty() ? "Ninguno" : ganador));
        lblModo.setText("Modo jugado: " + sesion.getModoJuego());
    }

    @Override
    public void onExit() {
    }
}