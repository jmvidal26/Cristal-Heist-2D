# Diagrama de Clases — Cristal-Heist-2D (actualizado)

```mermaid
classDiagram
    direction TB

    namespace Interfaces {
        class Colision {
            <<interface>>
            +Colisionar(Posicion pos) boolean
        }
        class Controlable {
            <<interface>>
            +Teclado(Component pantalla) void
        }
        class Movimiento {
            <<interface>>
            +Mover(Posicion pos) void
        }
        class Personaje {
            <<interface>>
            +ataque() void
            +recibirDano(int dano) void
        }
        class Victoria {
            <<interface>>
            +evaluar(Laberinto arena, List~Jugador~ jugadores) Jugador
        }
        class Modificador {
            <<interface>>
        }
    }

    namespace Jugador_utils {
        class Posicion {
            -int x
            -int y
            +getX() int
            +getY() int
            +setPosicion(int x, int y) void
            +copia() Posicion
            +distanciaManhattan(Posicion otra) int
        }

        class Creator {
            <<abstract>>
            +crear()* Player
        }
        class FacTirador { +crear() Player }
        class FacTanque { +crear() Player }
        class FacSaboteador { +crear() Player }

        class Player {
            <<abstract>>
            #int velocidad_base
            #int velocidad_actual
            #Posicion posicion
            #Posicion respawn
            #int HP
            #int HP_MAX
            #int cristales
            #boolean invisible
            #boolean incapacitado
            #int brillo
            #long cooldown
            #String tipo
            #String direccion
            +habilidad()* void
            +ataque() void
            +dispara() Proyectil
            +recibirDano(int cantidad) void
            +Mover(Posicion pos) void
            +Colicionar(Posicion pos) boolean
            +Teclado() void
            +recolectarCristal(Cristal cristal) void
            +derramarCristales() List~Cristal~
            +respawn() void
        }

        class Tirador { +habilidad() void }
        class Tanque {
            -boolean escudoActivo
            -int absorcionEscudo
            -long finEscudoMs
            +habilidad() void
            +absorberDanoConEscudos(int) int
        }
        class Saboteador {
            -List~Trampa~ trampasColocadas
            -int maxTrampas
            +habilidad() void
            +getTrampasColocadas() List~Trampa~
        }

        class Proyectil {
            -Posicion posicion
            -String direccion
            -int velocidad
            -int alcance
            -int dano
            -boolean activo
            +avanzar() void
            +desactivar() void
        }
        class Trampa {
            -Posicion posicion
            -int hp
            -int dano
            -boolean activa
            -String tipo
            +activar(Personaje objetivo) void
        }
        class Cristal {
            -Posicion posicion
            -int valor
            +modificar(Player player) void
        }
        class Guardia {
            -Posicion posicion
            -int hp
            -String estado
            -boolean vivo
            +siguientePasoBFS() void
        }
    }

    namespace Decorator {
        class HabilidadDecorator {
            <<abstract>>
            #Player player
            +getPlayer() Player
            +habilidad() void
            +ataque() void
            +Mover(Posicion pos) void
            +Colicionar(Posicion pos) boolean
        }
        class ClonDecorator {
            -int cantidadClones
            -int duracionClon
            -int clonesActivos
            -List~Posicion~ posicionesClones
            +habilidad() void
            -invocarClones() void
        }
    }

    namespace Estructuras {
        class Laberinto {
            -int filas
            -int columnas
            -Estructura[][] mapa
            -List~Guardia~ guardias
            -List~Cristal~ cristales
            -List~Salidas~ salidas
            -NucleoEnergia cornucopia
            +getInstance()$ Laberinto
            +inicializarArena() void
            +actualizarArena(List~Player~, long) void
            +moverJugador(Player, String, long) boolean
            +recogerObjetosEnCelda(Player, long) void
        }
        class Estructura {
            <<abstract>>
            #Posicion posicion
            #boolean destructible
        }
        class Muro { }
        class MuroDesc { -int hp; -String tipo }
        class Salidas {
            -int duenoId
            -int cristalesDepositados
            -boolean enCuentaRegresiva
            +depositarCristales(Player, long) void
            +cancelarCuentaRegresiva() void
        }
        class NucleoEnergia {
            -int hp
            -int hpMax
            +getHp() int
        }
        class PowerUps {
            <<abstract>>
            #Posicion posicion
            #boolean recogido
        }
        class PocionSalud { }
        class PropulsorVelocidad { }
        class Supercargador { }
        class Camuflaje { }
        class ModoExtraccion { +reiniciar() void; +evaluar(...) Jugador }
        class ModoSupervivencia {
            +iniciar(long) void
            +evaluar(...) Jugador
            +getEstado() Estado
            +getTiempoRestanteSeg(long) int
        }
        class ControladorArena {
            -Victoria modoJuego
            -List~Jugador~ jugadores
            -boolean activo
            -boolean partidaTerminada
            +iniciar(Jugador) void
            +iniciarMultijugador(List~Jugador~, long) void
            +agregarJugador(Jugador) void
            +actualizar(long) void
            +moverJugador(int, String, long) boolean
            +atacarJugador(int, long) void
            +usarHabilidadJugador(int, long) void
            +desconectarJugador(int, long) void
            +isPartidaTerminada() boolean
            +getResultado() String
        }
    }

    namespace Seleccion {
        class Jugador {
            -int id
            -String nombre
            -String clase
            -Player player
            +elegirPersonaje(Creator, String) void
            +conectarPartida() void
            +salir() void
            +getId() int
            +getPlayer() Player
        }
        class ModoSeleccion {
            +obtenerFabrica(String) Creator
            +obtenerDistrito(String) String
            +validarPuerto(String) void
        }
    }

    namespace Red {
        class ServidorArena {
            -int puerto
            -String modo
            -boolean ejecutando
            -boolean partidaIniciada
            -ArrayList~ManejadorCliente~ clientes
            -ArrayList~Jugador~ jugadores
            -ControladorArena controlador
            +iniciar() void
            +registrarJugador(ManejadorCliente, String, String, String) void
            +procesarMovimiento(int, String) void
            +procesarAtaque(int) void
            +procesarHabilidad(int) void
            +enviarATodos(Object) void
            +detener() void
        }
        class ClienteArena {
            -Socket socket
            -boolean conectado
            -int miId
            -EstadoArena ultimoEstado
            +conectar(String, int, String, String, String) boolean
            +enviarMovimiento(String) void
            +enviarAtaque() void
            +enviarHabilidad() void
            +desconectar() void
            +getUltimoEstado() EstadoArena
        }
        class ManejadorCliente {
            -Socket socket
            -ServidorArena servidor
            -int jugadorId
            -boolean conectado
            +run() void
            +enviar(Object) void
            +cerrarConexion() void
        }
        class ProtocoloRed {
            <<final>>
            +PUERTO_DEFECTO$ int
            +HOST_DEFECTO$ String
            +limpiarTexto(String) String
            +dividirCampos(String) String[]
            +construirUnirse(...) String
            +construirMover(String) String
            +construirBienvenida(...) String
            +construirSala(...) String
            +construirInicio(String) String
            +construirFin(...) String
            +construirError(...) String
        }
        class EstadoArena {
            <<Serializable>>
            +EstadoArena(ControladorArena, long)
            +getJugadores() ArrayList~DatoJugador~
            +getGuardias() ArrayList~DatoGuardia~
            +getCristales() ArrayList~DatoObjeto~
            +getSalidas() ArrayList~DatoSalida~
        }
    }

    namespace Ui {
        class Ventana { }
        class GestorPantallas {
            +mostrarPantalla(String) void
        }
        class SesionPartida {
            -Jugador jugadorLocal
            -boolean esHost
            -String host
            -int puerto
            -String modoJuego
            -ClienteArena cliente
            -ServidorArena servidor
            +cerrarRed() void
        }
        class Pantalla { <<abstract>> }
        class PantTitulo { }
        class PantSeleccion { }
        class PantSalaEspera { }
        class PantArena { }
        class PantResultados { }
    }

    namespace Excepciones {
        class CrystalHeistException {
            <<exception>>
        }
        class ArenaLlenaException { }
        class DatosInvalidosException { }
        class MovimientoInvalidoException { }
        class MuroNoDestructibleException { }
        class AccionInvalidaException { }
    }

    namespace crystalheist2d {
        class CrystalHeist2D {
            +main(String[] args)$ void
        }
    }

    %% Realizacion de interfaces
    Movimiento <|.. Player
    Controlable <|.. Player
    Personaje <|.. Player
    Colision <|.. Player
    Movimiento <|.. Proyectil
    Colision <|.. Proyectil
    Colision <|.. Trampa
    Colision <|.. Cristal
    Victoria <|.. ModoExtraccion
    Victoria <|.. ModoSupervivencia

    %% Herencia
    Player <|-- Tirador
    Player <|-- Tanque
    Player <|-- Saboteador
    Creator <|-- FacTirador
    Creator <|-- FacTanque
    Creator <|-- FacSaboteador
    Player <|-- HabilidadDecorator
    HabilidadDecorator <|-- ClonDecorator
    Estructura <|-- Muro
    Estructura <|-- MuroDesc
    Estructura <|-- Salidas
    Estructura <|-- NucleoEnergia
    PowerUps <|-- PocionSalud
    PowerUps <|-- PropulsorVelocidad
    PowerUps <|-- Supercargador
    PowerUps <|-- Camuflaje
    Pantalla <|-- PantTitulo
    Pantalla <|-- PantSeleccion
    Pantalla <|-- PantSalaEspera
    Pantalla <|-- PantArena
    Pantalla <|-- PantResultados
    CrystalHeistException <|-- ArenaLlenaException
    CrystalHeistException <|-- DatosInvalidosException
    CrystalHeistException <|-- MovimientoInvalidoException
    CrystalHeistException <|-- MuroNoDestructibleException
    CrystalHeistException <|-- AccionInvalidaException

    %% Factory
    FacTirador ..> Tirador : «create»
    FacTanque ..> Tanque : «create»
    FacSaboteador ..> Saboteador : «create»

    %% Decorator
    HabilidadDecorator "1" o-- "1" Player : envuelve

    %% Asociaciones clave
    Player "1" *-- "1..2" Posicion : posicion
    Player "1" --> "0..*" Proyectil : dispara
    Saboteador "1" *-- "0..3" Trampa : coloca
    Laberinto "1" *-- "0..*" Guardia
    Laberinto "1" *-- "0..*" Cristal
    Laberinto "1" *-- "0..*" Salidas
    Laberinto "1" *-- "1" NucleoEnergia
    ControladorArena "1" o-- "1" Laberinto
    ControladorArena "1" o-- "1" Victoria
    ControladorArena "1" --> "0..3" Jugador
    ServidorArena "1" o-- "1" ControladorArena
    ServidorArena "1" --> "0..3" ManejadorCliente
    ServidorArena "1" --> "0..3" Jugador
    ClienteArena "1" --> "0..1" EstadoArena
    SesionPartida "1" o-- "0..1" ClienteArena
    SesionPartida "1" o-- "0..1" ServidorArena
    SesionPartida "1" o-- "0..1" Jugador
    GestorPantallas "1" --> "1..*" Pantalla
    Ventana "1" --> "1" GestorPantallas
    CrystalHeist2D ..> Ventana : «uses»
```

## Notas

- Inconsistencias de nombres documentadas (sin cambios de código):
  - `Interfaces/Colision` declara `Colisionar(Posicion)` (con s), mientras que `Player`, `Proyectil`, `Trampa`, `Cristal` y `HabilidadDecorator` usan `Colicionar(Posicion)` (con c).
  - `Interfaces/Controlable` declara `Teclado(Component pantalla)`, mientras que `Player` y `HabilidadDecorator` definen `Teclado()` sin parámetros.
- Patrones: Factory Method (`Creator`), Decorator (`HabilidadDecorator`), Singleton (`Laberinto.getInstance()`).
