/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Excepciones;

/**
 * Excepcion para acciones que no se pueden hacer.
 *
 * @author jesvid
 */
public class AccionInvalidaException extends CrystalHeistException {

    private static final long serialVersionUID = 1L;

    public AccionInvalidaException(String mensaje) {
        super("ACCION_INVALIDA", mensaje);
    }
}
