/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Excepciones;

/**
 * Excepcion cuando los datos metidos por el usuario no sirven.
 *
 * @author jesvid
 */
public class DatosInvalidosException extends CrystalHeistException {

    private static final long serialVersionUID = 1L;

    public DatosInvalidosException(String mensaje) {
        super("DATOS_INVALIDOS", mensaje);
    }
}
