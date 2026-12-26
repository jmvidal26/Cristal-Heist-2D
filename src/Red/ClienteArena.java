package Red;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

/**
 * Cliente que se conecta al ServidorArena. Envia las acciones del jugador
 * y guarda en memoria el ultimo EstadoArena recibido para mostrarlo en pantalla.
 *
 * @author emmjruiz
 */
public class ClienteArena {

    private Socket socket;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;
    private Thread hiloEscucha;

    private boolean conectado = false;

    // Datos que el servidor le asigna o informa a este cliente
    private int miId = -1;
    private String modoJuego = "";
    private int jugadoresEnSala = 0;
    private int maxJugadores = 3;
    private String nombresSala = "";

    private boolean partidaIniciada = false;
    private boolean partidaTerminada = false;
    private String resultadoFinal = "";
    private String ganadorFinal = "";
    private String ultimoError = "";

    // Ultima foto del mapa que mando el servidor
    private EstadoArena ultimoEstado;

    // Abre la conexion con el servidor y manda los datos para entrar a la sala
    public boolean conectar(String ip, int puerto, String nombre, String clase, String decorador) {
        try {
            socket = new Socket(ip, puerto);

            // Igual que en ManejadorCliente: primero salida + flush(), despues entrada
            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());

            conectado = true;
            ultimoError = "";

            // Lanzamos el hilo que se queda escuchando al servidor
            hiloEscucha = new Thread(() -> escucharServidor());
            hiloEscucha.start();

            // Enviamos el comando UNIRSE con los datos elegidos
            String mensajeUnirse = ProtocoloRed.construirUnirse(nombre, clase, decorador);
            enviar(mensajeUnirse);

            return true;
        } catch (IOException e) {
            ultimoError = "No se pudo conectar al servidor: " + e.getMessage();
            System.out.println(ultimoError);
            cerrarSocket();
            return false;
        }
    }

    // Bucle que corre en segundo plano recibiendo todo lo que manda el servidor
    private void escucharServidor() {
        try {
            while (conectado) {
                Object recibido = entrada.readObject();

                if (recibido instanceof EstadoArena) {
                    EstadoArena nuevoEstado = (EstadoArena) recibido;
                    setUltimoEstado(nuevoEstado);
                } else if (recibido instanceof String) {
                    String mensaje = (String) recibido;
                    procesarMensaje(mensaje);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            if (conectado) {
                ultimoError = "Se perdio la conexion con el servidor.";
                System.out.println(ultimoError);
            }
        } finally {
            cerrarSocket();
        }
    }

    private void procesarMensaje(String mensaje) {
        String[] partes = ProtocoloRed.dividirCampos(mensaje);
        if (partes.length == 0) {
            return;
        }

        String tipo = partes[0];

        if (ProtocoloRed.MSG_BIENVENIDA.equals(tipo)) {
            if (partes.length >= 4) {
                try {
                    miId = Integer.parseInt(partes[1]);
                    modoJuego = partes[2];
                    maxJugadores = Integer.parseInt(partes[3]);
                } catch (NumberFormatException e) {
                    // ignoramos si viene un numero invalido
                }
                System.out.println("Conectado al servidor. Tu ID es " + miId + " | Modo: " + modoJuego);
            }
        } else if (ProtocoloRed.MSG_SALA.equals(tipo)) {
            if (partes.length >= 4) {
                try {
                    jugadoresEnSala = Integer.parseInt(partes[1]);
                    maxJugadores = Integer.parseInt(partes[2]);
                } catch (NumberFormatException e) {
                    // ignoramos si viene un numero invalido
                }
                nombresSala = partes[3];
                System.out.println("Sala (" + jugadoresEnSala + "/" + maxJugadores + "): " + nombresSala);
            }
        } else if (ProtocoloRed.MSG_INICIO.equals(tipo)) {
            if (partes.length >= 2) {
                modoJuego = partes[1];
            }
            partidaIniciada = true;
            System.out.println("La partida ha comenzado en modo " + modoJuego + "!");
        } else if (ProtocoloRed.MSG_FIN.equals(tipo)) {
            partidaTerminada = true;
            partidaIniciada = false;
            if (partes.length >= 2) {
                resultadoFinal = partes[1];
            }
            if (partes.length >= 3) {
                ganadorFinal = partes[2];
            }
            System.out.println("Partida terminada: " + resultadoFinal + " | Ganador: " + ganadorFinal);
        } else if (ProtocoloRed.MSG_ERROR.equals(tipo)) {
            if (partes.length >= 3) {
                ultimoError = partes[1] + ": " + partes[2];
            } else {
                ultimoError = mensaje;
            }
            System.out.println("Error del servidor -> " + ultimoError);
        }
    }

    // Metodos para que la ventana del juego (o la consola) mande acciones
    public void enviarMovimiento(String direccion) {
        if (!conectado || !partidaIniciada) {
            return;
        }
        enviar(ProtocoloRed.construirMover(direccion));
    }

    public void enviarAtaque() {
        if (!conectado || !partidaIniciada) {
            return;
        }
        enviar(ProtocoloRed.CMD_ATACAR);
    }

    public void enviarHabilidad() {
        if (!conectado || !partidaIniciada) {
            return;
        }
        enviar(ProtocoloRed.CMD_HABILIDAD);
    }

    public void desconectar() {
        if (conectado) {
            enviar(ProtocoloRed.CMD_SALIR);
        }
        cerrarSocket();
    }

    private synchronized void enviar(Object dato) {
        if (!conectado || salida == null) {
            return;
        }
        try {
            salida.reset();
            salida.writeObject(dato);
            salida.flush();
        } catch (IOException e) {
            conectado = false;
        }
    }

    private void cerrarSocket() {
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

    // Getters para que la interfaz grafica lea el estado actual
    public synchronized EstadoArena getUltimoEstado() {
        return ultimoEstado;
    }

    private synchronized void setUltimoEstado(EstadoArena ultimoEstado) {
        this.ultimoEstado = ultimoEstado;
    }

    public int getMiId() {
        return miId;
    }

    public String getModoJuego() {
        return modoJuego;
    }

    public int getJugadoresEnSala() {
        return jugadoresEnSala;
    }

    public int getMaxJugadores() {
        return maxJugadores;
    }

    public String getNombresSala() {
        return nombresSala;
    }

    public boolean isPartidaIniciada() {
        return partidaIniciada;
    }

    public boolean isPartidaTerminada() {
        return partidaTerminada;
    }

    public String getResultadoFinal() {
        return resultadoFinal;
    }

    public String getGanadorFinal() {
        return ganadorFinal;
    }

    public String getUltimoError() {
        return ultimoError;
    }

    public boolean isConectado() {
        return conectado;
    }

    // Main de prueba rapida por consola (antes de conectarlo a la interfaz grafica)
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Nombre del tributo: ");
        String nombre = sc.nextLine();
        System.out.print("Clase (Tirador / Tanque / Saboteador): ");
        String clase = sc.nextLine();
        System.out.print("Decorador (NINGUNO / CLON): ");
        String decorador = sc.nextLine();

        ClienteArena cliente = new ClienteArena();
        boolean ok = cliente.conectar("localhost", ProtocoloRed.PUERTO_DEFECTO, nombre, clase, decorador);

        if (!ok) {
            sc.close();
            return;
        }

        System.out.println("Controles: w/a/s/d mover | f atacar | e habilidad | p ver estado | q salir");
        while (cliente.isConectado()) {
            String tecla = sc.nextLine().trim().toLowerCase();

            if ("w".equals(tecla)) {
                cliente.enviarMovimiento("ARRIBA");
            } else if ("s".equals(tecla)) {
                cliente.enviarMovimiento("ABAJO");
            } else if ("a".equals(tecla)) {
                cliente.enviarMovimiento("IZQUIERDA");
            } else if ("d".equals(tecla)) {
                cliente.enviarMovimiento("DERECHA");
            } else if ("f".equals(tecla)) {
                cliente.enviarAtaque();
            } else if ("e".equals(tecla)) {
                cliente.enviarHabilidad();
            } else if ("p".equals(tecla)) {
                EstadoArena est = cliente.getUltimoEstado();
                if (est != null) {
                    System.out.println("--- Estado recibido (" + est.getResultado() + ") ---");
                    for (EstadoArena.DatoJugador j : est.getJugadores()) {
                        System.out.println("ID " + j.id + " " + j.nombre + " (" + j.x + "," + j.y + ") HP:" + j.hp + " Cristales:" + j.cristales);
                    }
                } else {
                    System.out.println("Aun no ha llegado ningun estado del servidor.");
                }
            } else if ("q".equals(tecla)) {
                cliente.desconectar();
                break;
            }
        }
        sc.close();
    }
}