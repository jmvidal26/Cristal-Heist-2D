package Red;

import Estructuras.ControladorArena;
import Estructuras.ModoExtraccion;
import Estructuras.ModoSupervivencia;
import Seleccion.Jugador;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import Excepciones.ArenaLlenaException;
import Excepciones.DatosInvalidosException;
import Jugador_utils.Creator;
import Seleccion.ModoSeleccion;

/**
 * Servidor principal del juego. Espera la conexion de los 3 jugadores,
 * ejecuta la partida real en ControladorArena y envia el estado a todos.
 *
 * @author emmjruiz
 */
public class ServidorArena {

    public static final int MAX_JUGADORES = 3;
    private static final int TICK_MS = 100; // actualiza 10 veces por segundo

    private int puerto;
    private String modo;
    private ServerSocket serverSocket;
    private boolean ejecutando = false;
    private boolean partidaIniciada = false;
    private ModoSeleccion modoSeleccion = new ModoSeleccion();

    private ArrayList<ManejadorCliente> clientes = new ArrayList<>();
    private ArrayList<Jugador> jugadores = new ArrayList<>();
    private int siguienteId = 1;

    private ControladorArena controlador;
    private Thread hiloJuego;

    public ServidorArena(int puerto, String modo) {
        this.puerto = puerto;
        this.modo = modo;
    }

    // Abre el puerto y se queda esperando conexiones de jugadores
    public void iniciar() {
        try {
            serverSocket = new ServerSocket(puerto);
            ejecutando = true;
            System.out.println("Servidor iniciado en el puerto " + puerto + " (" + modo + ")");
            System.out.println("Esperando a " + MAX_JUGADORES + " jugadores...");

            while (ejecutando) {
                Socket socketCliente = serverSocket.accept();

                synchronized (this) {
                    if (partidaIniciada || clientes.size() >= MAX_JUGADORES) {
                        System.out.println("Sala llena, se rechazo una conexion.");
                        socketCliente.close();
                        continue;
                    }

                    ManejadorCliente manejador = new ManejadorCliente(socketCliente, this);
                    clientes.add(manejador);
                    manejador.start();
                    System.out.println("Cliente conectado desde: " + socketCliente.getInetAddress());
                }
            }
        } catch (IOException e) {
            // Si detenemos el servidor se cierra el serverSocket y salta aqui
            if (ejecutando) {
                System.out.println("Error en el servidor: " + e.getMessage());
            }
        } finally {
            detener();
        }
    }

    // Lo llama ManejadorCliente cuando llega el comando UNIRSE
    public synchronized void registrarJugador(ManejadorCliente cliente, String nombre, String clase, String decorador) {
        if (partidaIniciada || jugadores.size() >= MAX_JUGADORES) {
            cliente.enviar(ProtocoloRed.construirError("SALA_LLENA", "La sala ya esta llena o en curso"));
            return;
        }

        if (cliente.getJugadorId() != -1) {
            return;
        }

        int id = siguienteId;
        String nombreFinal = nombre;
        if (nombreFinal == null || nombreFinal.trim().isEmpty()) {
            nombreFinal = "Jugador" + id;
        }

        // Creamos el jugador y le asignamos su personaje usando ModoSeleccion
        Jugador nuevo = new Jugador(id, nombreFinal);
        try {
            Creator fabrica = modoSeleccion.obtenerFabrica(clase);
            nuevo.setDistrito(modoSeleccion.obtenerDistrito(clase));
            nuevo.elegirPersonaje(fabrica, decorador);
            nuevo.conectarPartida();
        } catch (DatosInvalidosException e) {
            cliente.enviar(ProtocoloRed.construirError("DATOS_INVALIDOS", e.getMessage()));
            return;
        }

        // Solo avanzamos el ID y lo guardamos si todo salio bien
        siguienteId++;
        cliente.setJugadorId(id);
        cliente.setNombre(nuevo.getNombre());
        jugadores.add(nuevo);

        System.out.println("Se unio: " + nuevo.getNombre() + " (" + nuevo.getClase() + ") - ID " + id);

        cliente.enviar(ProtocoloRed.construirBienvenida(id, modo, MAX_JUGADORES));
        enviarATodos(ProtocoloRed.construirSala(jugadores.size(), MAX_JUGADORES, obtenerNombresSala()));

        if (jugadores.size() == MAX_JUGADORES) {
            iniciarPartida();
        }
    }
    
    private void iniciarPartida() {
        long ahoraMs = System.currentTimeMillis();

        controlador = new ControladorArena();
        if (ProtocoloRed.MODO_SUPERVIVENCIA.equals(modo)) {
            controlador.setModoJuego(new ModoSupervivencia());
        } else {
            controlador.setModoJuego(new ModoExtraccion());
        }

        try {
            controlador.iniciarMultijugador(jugadores, ahoraMs);
        } catch (ArenaLlenaException e) {
            System.out.println("No se pudo iniciar la partida: " + e.getMessage());
            enviarATodos(ProtocoloRed.construirError("ARENA_LLENA", e.getMessage()));
            return;
        }
    

    partidaIniciada = true;
    System.out.println("Partida iniciada en modo " + modo);
    enviarATodos(ProtocoloRed.construirInicio(modo));

    hiloJuego = new Thread(() -> ejecutarBucleJuego());
    hiloJuego.start();
}
        
    // Hilo que actualiza el mapa y manda la foto de la partida a todos
    private void ejecutarBucleJuego() {
        while (ejecutando && partidaIniciada) {
            long ahoraMs = System.currentTimeMillis();
            EstadoArena estado;
            boolean termino = false;
            String resultado = "";
            String nombreGanador = "";

            synchronized (this) {
                controlador.actualizar(ahoraMs);
                estado = new EstadoArena(controlador, ahoraMs);

                if (controlador.isPartidaTerminada()) {
                    termino = true;
                    resultado = controlador.getResultado();
                    Jugador ganador = controlador.getGanador();
                    if (ganador != null) {
                        nombreGanador = ganador.getNombre();
                    }
                    partidaIniciada = false;
                }
            }

            enviarATodos(estado);

            if (termino) {
                System.out.println("Partida terminada: " + resultado);
                enviarATodos(ProtocoloRed.construirFin(resultado, nombreGanador));
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                detener();
                break;
            }

            try {
                Thread.sleep(TICK_MS);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    // Acciones que llegan desde ManejadorCliente
    public synchronized void procesarMovimiento(int jugadorId, String direccion) {
        if (!partidaIniciada || controlador == null) {
            return;
        }
        controlador.moverJugador(jugadorId, direccion, System.currentTimeMillis());
    }

    public synchronized void procesarAtaque(int jugadorId) {
        if (!partidaIniciada || controlador == null) {
            return;
        }
        controlador.atacarJugador(jugadorId, System.currentTimeMillis());
    }

    public synchronized void procesarHabilidad(int jugadorId) {
        if (!partidaIniciada || controlador == null) {
            return;
        }
        controlador.usarHabilidadJugador(jugadorId, System.currentTimeMillis());
    }

    public synchronized void desconectarCliente(ManejadorCliente cliente) {
        clientes.remove(cliente);

        if (!partidaIniciada && cliente.getJugadorId() != -1) {
            for (int i = 0; i < jugadores.size(); i++) {
                if (jugadores.get(i).getId() == cliente.getJugadorId()) {
                    jugadores.remove(i);
                    break;
                }
            }
            enviarATodos(ProtocoloRed.construirSala(jugadores.size(), MAX_JUGADORES, obtenerNombresSala()));
        } else if (partidaIniciada) {
            if (cliente.getJugadorId() != -1) {
                for (int i = 0; i < jugadores.size(); i++) {
                    if (jugadores.get(i).getId() == cliente.getJugadorId()) {
                        jugadores.remove(i);
                        break;
                    }
                }
                if (controlador != null) {
                    controlador.desconectarJugador(cliente.getJugadorId(), System.currentTimeMillis());
                }
            }
            if (clientes.isEmpty()) {
                System.out.println("No quedan jugadores conectados. Cerrando servidor.");
                detener();
            }
        }
    }

    public void enviarATodos(Object dato) {
        ArrayList<ManejadorCliente> copia;
        synchronized (this) {
            copia = new ArrayList<>(clientes);
        }
        for (int i = 0; i < copia.size(); i++) {
            ManejadorCliente c = copia.get(i);
            if (c.isConectado() && c.getJugadorId() != -1) {
                c.enviar(dato);
            }
        }
    }

    private String obtenerNombresSala() {
        String nombres = "";
        for (int i = 0; i < jugadores.size(); i++) {
            if (i > 0) {
                nombres = nombres + " - ";
            }
            nombres = nombres + jugadores.get(i).getNombre();
        }
        return nombres;
    }

    public void detener() {
        ejecutando = false;
        partidaIniciada = false;

        ArrayList<ManejadorCliente> copia = new ArrayList<>();
        synchronized (this) {
            copia.addAll(clientes);
        }

        for (int i = 0; i < copia.size(); i++) {
            copia.get(i).cerrarConexion();
        }

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            // ignoramos errores al cerrar
        }
    }

    // Permite probar el servidor directo desde VS Code
    public static void main(String[] args) {
        int puerto = ProtocoloRed.PUERTO_DEFECTO;
        String modo = ProtocoloRed.MODO_EXTRACCION;

        if (args.length >= 1) {
            try {
                new ModoSeleccion().validarPuerto(args[0]);
                puerto = Integer.parseInt(args[0].trim());
            } catch (DatosInvalidosException e) {
                System.out.println("Puerto invalido: " + e.getMessage());
                return;
            }
        }
        if (args.length >= 2) {
            modo = args[1];
        }

        ServidorArena servidor = new ServidorArena(puerto, modo);
        servidor.iniciar();
    }
}