/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Estructuras;

import Jugador_utils.Player;
import Jugador_utils.Posicion;

/**
 * Zona de escape de un tributo, ahi deposita los cristales.
 *
 * @author jesvid
 */
public class Salidas extends Estructura {

    public static final int META_CRISTALES = 10;

    private int duenoId;
    private int cristalesDepositados;
    private int cuentaRegresiva;
    private boolean enCuentaRegresiva;

    public Salidas(Posicion posicion, int duenoId) {
        super(posicion);
        this.duenoId = duenoId;
        this.cristalesDepositados = 0;
        this.cuentaRegresiva = 0;
        this.enCuentaRegresiva = false;
        this.bloqueaPaso = false;
        this.bloqueaVision = false;
    }

    public int depositarCristales(Player player) {
        return depositarCristales(player, System.currentTimeMillis());
    }

    public int depositarCristales(Player player, long ahoraMs) {
        if (player == null || player.isIncapacitado()) {
            return 0;
        }
        // le quito todos los cristales que tenga y los sumo a la salida
        int cantidad = player.getCristales();
        if (cantidad > 0) {
            player.setCristales(0, ahoraMs);
            cristalesDepositados += cantidad;
        }
        return cantidad;
    }

    public boolean validarCristales() {
        return cristalesDepositados >= META_CRISTALES;
    }

    public void iniciarCuentaRegresiva(int segundos) {
        this.cuentaRegresiva = Math.max(1, segundos);
        this.enCuentaRegresiva = true;
    }

    public void cancelarCuentaRegresiva() {
        this.cuentaRegresiva = 0;
        this.enCuentaRegresiva = false;
    }

    public int getDuenoId() {
        return duenoId;
    }

    public void setDuenoId(int duenoId) {
        this.duenoId = duenoId;
    }

    public int getCristalesDepositados() {
        return cristalesDepositados;
    }

    public int getCuentaRegresiva() {
        return cuentaRegresiva;
    }

    public boolean isEnCuentaRegresiva() {
        return enCuentaRegresiva;
    }

    @Override
    public String getTipo() {
        return "SALIDA";
    }
}
