/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Excepciones;

/**
 * Excepcion cuando se intenta romper un muro que no se puede.
 *
 * @author jesvid
 */
public class MuroNoDestructibleException extends CrystalHeistException {

    private static final long serialVersionUID = 1L;

    public MuroNoDestructibleException(String mensaje) {
        super("MURO_NO_DESTRUCTIBLE", mensaje);
    }
}
