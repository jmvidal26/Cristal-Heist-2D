/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Ui;

/**
 *
 * Crea la ventana "base" para todo lo que se muestra en pantalla. Se debe instanciar en Main.
 * 
 * @author cmrpuntos
 */

import Ui.Pantallas.PantTitulo;
import Ui.Pantallas.PantSeleccion;
import Ui.Pantallas.PantSalaEspera;
import Ui.Pantallas.PantArena;
import Ui.Pantallas.PantResultados;

import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;


public class Ventana extends JFrame {
    private static final long serialVersionUID = 1L;

    public Ventana() {
        this.setTitle("Crystal Heist 2D");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);
        this.setSize(720,576);

        SesionPartida sesion = new SesionPartida();
        GestorPantallas gestor = new GestorPantallas();
        gestor.getContenedor().setPreferredSize(new Dimension(720, 576));

        gestor.registrar("TITULO", new PantTitulo(gestor, sesion));
        gestor.registrar("SELECCION", new PantSeleccion(gestor, sesion));
        gestor.registrar("SALA_ESPERA", new PantSalaEspera(gestor, sesion));
        gestor.registrar("ARENA", new PantArena(gestor, sesion));
        gestor.registrar("RESULTADOS", new PantResultados(gestor, sesion));

        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sesion.cerrarRed();
            }
        });

        this.setContentPane(gestor.getContenedor());
        gestor.irA("TITULO");
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }
}