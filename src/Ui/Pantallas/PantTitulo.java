package Ui.Pantallas;

/**
 * La primera pantalla del juego.
 * 
 * @author cmrpuntos
 */

import Ui.GestorPantallas;
import Ui.SesionPartida;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;

public class PantTitulo extends Pantalla {

    public PantTitulo(GestorPantallas gestor, SesionPartida sesion) {
        super(gestor, sesion);
        setLayout(null);
        
        JButton btnJugar = crearBoton("JUGAR", "boton");
        btnJugar.setBounds(257, 243+40, 206, 90);
        btnJugar.addActionListener(e -> gestor.irA("SELECCION"));
        add(btnJugar);

        JButton btnConfig = crearBoton("AJUSTES", "boton");
        btnConfig.setBounds(257, 243+120, 206, 90);
        btnConfig.addActionListener(e -> gestor.irA(null));
        add(btnConfig);

        JButton btnSalir = crearBoton("SALIR", "boton");
        btnSalir.setBounds(257, 243+200, 206, 90);
        btnSalir.addActionListener(e -> { sesion.cerrarRed(); System.exit(0); });
        add(btnSalir);

        JLabel fondo = new JLabel(new ImageIcon("src/Ui/Graficos/Gui/fondoTitulo.png"));
        fondo.setBounds(0, 0, 720, 576);
        add(fondo);

    }

    @Override
    public void onEnter() {
        sesion.cerrarRed();
    }

    @Override
    public void onExit() {
    }
}