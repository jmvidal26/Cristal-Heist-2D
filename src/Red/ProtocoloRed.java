package Red;

/**
 * Define los comandos, separadores y utilidades del protocolo de texto
 * utilizado en la comunicacion Cliente-Servidor de Crystal Heist 2D.
 *
 * @author emmjruiz
 */
public final class ProtocoloRed {

    public static final int PUERTO_DEFECTO = 5000;
    public static final String HOST_DEFECTO = "127.0.0.1";

    // Separadores de mensajes
    public static final String SEP_CAMPO = "|";
    public static final String SEP_LISTA = ";";
    public static final String SEP_ITEM = ",";
    public static final String VACIO = "-";

    // Modos de juego configurables en el servidor
    public static final String MODO_EXTRACCION = "EXTRACCION";
    public static final String MODO_SUPERVIVENCIA = "SUPERVIVENCIA";

    // Comandos: Cliente -> Servidor
    public static final String CMD_UNIRSE = "UNIRSE";       // UNIRSE|nombre|clase|decorador
    public static final String CMD_MOVER = "MOVER";         
    public static final String CMD_ATACAR = "ATACAR";       
    public static final String CMD_HABILIDAD = "HABILIDAD"; 
    public static final String CMD_SALIR = "SALIR";         

    // Mensajes: Servidor -> Cliente
    public static final String MSG_BIENVENIDA = "BIENVENIDA"; // BIENVENIDA|jugadorId|modo|maxJugadores
    public static final String MSG_SALA = "SALA";             // SALA|conectados|maxJugadores|nombres...
    public static final String MSG_INICIO = "INICIO";         // INICIO|modo
    public static final String MSG_ESTADO = "ESTADO";         
    public static final String MSG_FIN = "FIN";               
    public static final String MSG_ERROR = "ERROR";           // ERROR|codigo|mensaje

    private ProtocoloRed() {
    }

    
     //Reemplaza caracteres reservados del protocolo para no corromper los paquetes.

    public static String limpiarTexto(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim()
                .replace(SEP_CAMPO, " ")
                .replace(SEP_LISTA, " ")
                .replace(SEP_ITEM, " ")
                .replace("\r", "")
                .replace("\n", "");
    }

    public static String[] dividirCampos(String linea) {
        if (linea == null) {
            return new String[0];
        }
        int fin = linea.length();
        while (fin > 0 && (linea.charAt(fin - 1) == '\r' || linea.charAt(fin - 1) == '\n')) {
            fin--;
        }
        String limpia = (fin == linea.length()) ? linea : linea.substring(0, fin);
        return limpia.split("\\|", -1);
    }

    public static String construirUnirse(String nombre, String clase, String decorador) {
        return CMD_UNIRSE + SEP_CAMPO + limpiarTexto(nombre)
                + SEP_CAMPO + limpiarTexto(clase)
                + SEP_CAMPO + limpiarTexto(decorador);
    }

    public static String construirMover(String direccion) {
        return CMD_MOVER + SEP_CAMPO + limpiarTexto(direccion);
    }

    public static String construirAtacar() {
        return CMD_ATACAR;
    }

    public static String construirHabilidad() {
        return CMD_HABILIDAD;
    }

    public static String construirSalir() {
        return CMD_SALIR;
    }

    public static String construirBienvenida(int jugadorId, String modo, int maxJugadores) {
        return MSG_BIENVENIDA + SEP_CAMPO + jugadorId
                + SEP_CAMPO + limpiarTexto(modo)
                + SEP_CAMPO + maxJugadores;
    }

    public static String construirSala(int conectados, int maxJugadores, String detalle) {
        return MSG_SALA + SEP_CAMPO + conectados
                + SEP_CAMPO + maxJugadores
                + SEP_CAMPO + limpiarTexto(detalle);
    }

    public static String construirInicio(String modo) {
        return MSG_INICIO + SEP_CAMPO + limpiarTexto(modo);
    }

    public static String construirFin(String resultado, String ganador) {
        return MSG_FIN + SEP_CAMPO + limpiarTexto(resultado)
                + SEP_CAMPO + limpiarTexto(ganador);
    }

    public static String construirError(String codigo, String mensaje) {
        return MSG_ERROR + SEP_CAMPO + limpiarTexto(codigo)
                + SEP_CAMPO + limpiarTexto(mensaje);
    }
}