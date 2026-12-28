/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Ui;

/**
 * Controla el cardLayout, alterna entre pantallas
 *
 * @author cmrpuntos
 */
import Ui.Pantallas.Pantalla;
import java.awt.CardLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class GestorPantallas {

    private final CardLayout layout = new CardLayout();
    private final JPanel contenedor = new JPanel(layout);
    private final Map<String, Pantalla> pantallas = new HashMap<>();
    private String pantallaActual;

    public JPanel getContenedor() {
        return contenedor;
    }

    public void registrar(String nombre, Pantalla pantalla) {
        pantallas.put(nombre, pantalla);
        contenedor.add(pantalla, nombre);
    }

    public void irA(String destino) {
        if (!pantallas.containsKey(destino)) {
            throw new IllegalArgumentException("Pantalla no registrada: " + destino);
        }

        if (pantallaActual != null) {
            pantallas.get(pantallaActual).onExit();
        }

        layout.show(contenedor, destino);
        pantallaActual = destino;

        Pantalla nueva = pantallas.get(destino);
        nueva.onEnter();
        nueva.requestFocusInWindow();

        contenedor.revalidate();
        contenedor.repaint();
    }

    public void irADesdeRed(String destino) {
        SwingUtilities.invokeLater(() -> irA(destino));
    }
}
