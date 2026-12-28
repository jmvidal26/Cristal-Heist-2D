/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Excepciones;

/**
 * Excepcion cuando un tributo intenta hacer un movimiento invalido.
 *
 * @author jesvid
 */
public class MovimientoInvalidoException extends CrystalHeistException {

    private static final long serialVersionUID = 1L;

    public MovimientoInvalidoException(String mensaje) {
        super("MOVIMIENTO_INVALIDO", mensaje);
    }
}
