/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Ui.Pantallas;

/**
 * Clase padre para los distintos menus o pantallas del juego.
 *
 * @author cmrpuntos
 */
import javax.swing.JPanel;
import Ui.*;

public abstract class Pantalla extends JPanel {
  protected final GestorPantallas gestor;
  protected final SesionPartida sesion;

  public Pantalla(GestorPantallas gestor, SesionPartida sesion) {
    this.gestor = gestor;
    this.sesion = sesion;
  }

  public abstract void onEnter();

  public abstract void onExit();
}
