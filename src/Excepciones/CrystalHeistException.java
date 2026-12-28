/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Excepciones;

/**
 * Excepcion base del juego.
 *
 * @author jesvid
 */
public class CrystalHeistException extends Exception {

    private static final long serialVersionUID = 1L;
    private final String codigo;

    public CrystalHeistException(String codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo == null ? "ERROR_GENERAL" : codigo;
    }

    public CrystalHeistException(String codigo, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.codigo = codigo == null ? "ERROR_GENERAL" : codigo;
    }

    public String getCodigo() {
        return codigo;
    }
}
