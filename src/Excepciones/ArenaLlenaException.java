/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Excepciones;

/**
 * Excepcion cuando ya hay 3 tributos en la arena.
 *
 * @author jesvid
 */
public class ArenaLlenaException extends CrystalHeistException {

    private static final long serialVersionUID = 1L;

    public ArenaLlenaException(String mensaje) {
        super("ARENA_LLENA", mensaje);
    }
}
