/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Ui.Pantallas;


/**
 * Clase padre para los distintos menus o pantallas del juego. Incluye su estructura general y elementos compartidos.
 *
 * @author cmrpuntos
 */

import Ui.GestorPantallas;
import Ui.SesionPartida;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public abstract class Pantalla extends JPanel {

    protected static Font determination;
    protected final GestorPantallas gestor;
    protected final SesionPartida sesion;

    public Pantalla(GestorPantallas gestor, SesionPartida sesion) {
        this.gestor = gestor;
        this.sesion = sesion;

        if (determination == null) {
            try (InputStream is = getClass().getResourceAsStream("/Ui/Graficos/Fuente/determination.ttf")) {
                if (is == null) {
                    throw new IOException("No se encontró la fuente.");
                }
                determination = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(determination);
            } catch (FontFormatException | IOException e) {
                e.printStackTrace();
                determination = new Font("SansSerif", Font.BOLD, 18);
            }
        }
    }

    // Crea botones con efectos dinamicos (hover/press) y texto
    protected JButton crearBoton(String texto, String nombreImg) {
        String ruta = "src/Ui/Graficos/Gui/" + nombreImg;

        JButton btn = new JButton(texto, new ImageIcon(ruta + ".png"));
        btn.setRolloverEnabled(true);
        btn.setRolloverIcon(new ImageIcon(ruta + "Hover.png"));
        btn.setPressedIcon(new ImageIcon(ruta + "Press.png"));

        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        btn.setVerticalTextPosition(SwingConstants.CENTER);
        btn.setIconTextGap(0);
        btn.setFont(determination.deriveFont(Font.BOLD, 18f));
        btn.setForeground(Color.WHITE);

        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public abstract void onEnter();
    public abstract void onExit();
}