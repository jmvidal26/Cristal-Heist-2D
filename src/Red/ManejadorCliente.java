package Red;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Hilo encargado de atender a un solo cliente conectado al servidor.
 * Escucha los comandos que manda el jugador y le envia las actualizaciones del juego.
 *
 * @author emmjruiz
 */
public class ManejadorCliente extends Thread {

    private Socket socket;
    private ServidorArena servidor;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;

    private int jugadorId = -1;
    private String nombre = "";
    private boolean conectado = true;

    public ManejadorCliente(Socket socket, ServidorArena servidor) {
        this.socket = socket;
        this.servidor = servidor;
    }

    @Override
    public void run() {
        try {
            // Siempre se crea primero la salida y se hace flush() antes de abrir la entrada
            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());

            // Bucle principal: escucha todo lo que envia este cliente
            while (conectado) {
                Object recibido = entrada.readObject();
                if (recibido instanceof String) {
                    String mensaje = (String) recibido;
                    procesarMensaje(mensaje);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            // Si el cliente cierra la ventana de golpe, cae aqui y salimos del bucle
            if (conectado) {
                System.out.println("Se perdio la conexion con el cliente " + nombre);
            }
        } finally {
            cerrarConexion();
            servidor.desconectarCliente(this);
        }
    }

    private void procesarMensaje(String mensaje) {
        String[] partes = ProtocoloRed.dividirCampos(mensaje);
        if (partes.length == 0) {
            return;
        }

        String comando = partes[0];

        if (ProtocoloRed.CMD_UNIRSE.equals(comando)) {
            if (partes.length >= 4) {
                String nombreJugador = partes[1];
                String clase = partes[2];
                String decorador = partes[3];
                servidor.registrarJugador(this, nombreJugador, clase, decorador);
            } else {
                enviar(ProtocoloRed.construirError("FORMATO", "Faltan datos para unirse"));
            }
        } else if (ProtocoloRed.CMD_MOVER.equals(comando)) {
            if (jugadorId != -1 && partes.length >= 2) {
                servidor.procesarMovimiento(jugadorId, partes[1]);
            }
        } else if (ProtocoloRed.CMD_ATACAR.equals(comando)) {
            if (jugadorId != -1) {
                servidor.procesarAtaque(jugadorId);
            }
        } else if (ProtocoloRed.CMD_HABILIDAD.equals(comando)) {
            if (jugadorId != -1) {
                servidor.procesarHabilidad(jugadorId);
            }
        } else if (ProtocoloRed.CMD_SALIR.equals(comando)) {
            conectado = false;
        }
    }

    // synchronized evita que dos hilos escriban al mismo tiempo en el mismo socket
    public synchronized void enviar(Object dato) {
        if (!conectado || salida == null) {
            return;
        }
        try {
            // reset() obliga a Java a mandar los datos nuevos y no una copia vieja en memoria
            salida.reset();
            salida.writeObject(dato);
            salida.flush();
        } catch (IOException e) {
            conectado = false;
        }
    }

    public void cerrarConexion() {
        conectado = false;
        try {
            if (entrada != null) {
                entrada.close();
            }
        } catch (IOException e) {
            // ignoramos errores al cerrar
        }
        try {
            if (salida != null) {
                salida.close();
            }
        } catch (IOException e) {
            // ignoramos errores al cerrar
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            // ignoramos errores al cerrar
        }
    }

    public int getJugadorId() {
        return jugadorId;
    }

    public void setJugadorId(int jugadorId) {
        this.jugadorId = jugadorId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public boolean isConectado() {
        return conectado;
    }
}