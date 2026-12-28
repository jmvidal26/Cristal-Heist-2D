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

public class PantTitulo extends Pantalla {

    public PantTitulo(GestorPantallas gestor, SesionPartida sesion) {
        super(gestor, sesion);
        setBackground(new Color(24, 28, 36));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(12, 0, 12, 0);

        JLabel titulo = new JLabel("CRYSTAL HEIST 2D");
        titulo.setForeground(new Color(100, 220, 255));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 36));
        gbc.gridy = 0;
        add(titulo, gbc);

        JButton btnJugar = new JButton("Jugar");
        btnJugar.setFont(new Font("SansSerif", Font.BOLD, 18));
        btnJugar.addActionListener(e -> System.out.println("Listo para ir a SELECCION"));
        gbc.gridy = 1;
        add(btnJugar, gbc);

        JButton btnSalir = new JButton("Salir");
        btnSalir.setFont(new Font("SansSerif", Font.PLAIN, 16));
        btnSalir.addActionListener(e -> {
            sesion.cerrarRed();
            System.exit(0);
        });
        gbc.gridy = 2;
        add(btnSalir, gbc);
    }

    @Override
    public void onEnter() {
        sesion.cerrarRed();
    }

    @Override
    public void onExit() {
    }
}