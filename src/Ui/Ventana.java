/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Ui;

import javax.swing.*;
import java.awt.*;

/**
 *
 * Crea la ventana "base" para todo lo que se muestra en pantalla. Se debe instanciar en Main.
 * 
 * @author cmrpuntos
 */
public class Ventana extends JFrame {
    private static final long serialVersionUID = 1L;

  public Ventana(){
    this.setTitle("Crystal Heist 2D");
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    this.setResizable(false);
    this.setSize(720,576);

    //ImageIcon icono = new ImageIcon("ico.png"); //Cuando se incluya el icono de la ventana en /Graficos/
    //this.setIconImage(icono.getImage());

    //Inicializamos la sesion y el gestor únicos
    SesionPartida sesion = new SesionPartida();
    GestorPantallas gestor = new GestorPantallas();

    this.setVisible(true);
  }

}
