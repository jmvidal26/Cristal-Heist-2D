# Diagrama de Clases — CRYSTAL HEIST 2D (Alineado a Requisitos + Decorator)

Este diagrama incorpora **todos los requisitos obligatorios del documento CRYSTAL HEIST 2D** (Cliente-Servidor, 3 jugadores, disparo primario y cooldown en todos los héroes, penalización de peso y resplandor por cristales, respawn de 5s, los 4 consumibles, Núcleo de Energía, Zonas de Escape, Guardias IA con Patrullaje/Persecución y Modo Extracción competitivo), además de los **`<<Singleton>>`** explícitos en `Servidor` y `Laberinto`, el **Factory Method**, el **Decorator** para habilidades personalizadas (`Player`) y el **Decorator** para combinar distintos tipos de trampas (`Trampa`).

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'background': '#ffffff', 'mainBkg': '#ffffff', 'primaryColor': '#f8fafc', 'primaryBorderColor': '#1e293b', 'primaryTextColor': '#0f172a', 'secondaryColor': '#f1f5f9', 'tertiaryColor': '#ffffff', 'lineColor': '#334155', 'classText': '#0f172a', 'edgeLabelBackground': '#ffffff'}}}%%
classDiagram
    direction TB

    %% =========================
    %% INTERFACES
    %% =========================
    class Personaje {
        <<interface>>
        +ataque() void
        +recibirDano(int cantidad) void
    }

    class Controlable {
        <<interface>>
        +teclado() void
    }

    class Movimiento {
        <<interface>>
        +mover(Posicion destino) void
    }

    class Colision {
        <<interface>>
        +colisionar(Posicion pos) boolean
    }

    class Modificador {
        <<interface>>
        +modificar(Player player) void
    }

    class Victoria {
        <<interface>>
        +evaluar(Laberinto laberinto) Jugador
    }

    %% =========================
    %% UTILIDAD / VALUE OBJECT
    %% =========================
    class Posicion {
        -int x
        -int y
        +getX() int
        +getY() int
        +setPosicion(int x, int y) void
    }

    %% =========================
    %% FACTORY METHOD (CREATOR)
    %% =========================
    class Creator {
        <<abstract>>
        +crear()* Player
    }

    class FacSaboteador {
        +crear() Player
    }

    class FacTanque {
        +crear() Player
    }

    class FacTirador {
        +crear() Player
    }

    Creator <|-- FacSaboteador
    Creator <|-- FacTanque
    Creator <|-- FacTirador

    FacSaboteador ..> Saboteador : «create»
    FacTanque ..> Tanque : «create»
    FacTirador ..> Tirador : «create»

    %% =========================
    %% PLAYER (HEROES) Y SUBCLASES
    %% =========================
    class Player {
        <<abstract>>
        #Posicion pos
        #Posicion spawnPoint
        #int hp
        #int velocidadBase
        #int velocidadActual
        #int cristales
        #int resplandor
        #int cooldown
        #int cooldownRestante
        #boolean invisible
        #boolean incapacitado
        +disparar() Proyectil
        +recolectarCristal(Cristales cristal) void
        +derramarCristales() List~Cristales~
        +respawn() void
        +habilidad()* void
    }

    class Tirador {
        +habilidad() void
    }

    class Tanque {
        -boolean escudoActivo
        -int absorcionEscudo
        +habilidad() void
        +embestir(MuroDesc bloque) void
    }

    class Saboteador {
        +habilidad() void
    }

    Personaje <|.. Player
    Controlable <|.. Player
    Movimiento <|.. Player
    Player <|-- Tirador
    Player <|-- Tanque
    Player <|-- Saboteador

    %% =========================
    %% DECORATOR (HABS PERSONALIZADAS)
    %% =========================
    class HabilidadDecorator {
        <<abstract>>
        +ataque() void
        +recibirDano(int cantidad) void
        +teclado() void
        +mover(Posicion destino) void
        +habilidad() void
    }

    class ClonDecorator {
        -int cantidadClones
        -int duracionClon
        +habilidad() void
        -invocarClones() void
    }

    class DisparoMultipleDecorator {
        -int proyectilesExtra
        +habilidad() void
        +ataque() void
    }

    class EscudoExtraDecorator {
        -int absorcionExtra
        +habilidad() void
        +recibirDano(int cantidad) void
    }

    Player <|-- HabilidadDecorator
    HabilidadDecorator "1" o-- "1" Player : envuelve
    HabilidadDecorator <|-- ClonDecorator
    HabilidadDecorator <|-- DisparoMultipleDecorator
    HabilidadDecorator <|-- EscudoExtraDecorator

    %% =========================
    %% GUARDIA IA
    %% =========================
    class Guardia {
        -String estado
        -int hp
        -int vista
        -int velocidadPatrulla
        -int velocidadPersecucion
        -int dano
        -Posicion pos
        +pensar(Laberinto laberinto) void
        +cazar(Player objetivo) void
        +detectarJugador(Player player) boolean
    }

    Personaje <|.. Guardia
    Movimiento <|.. Guardia

    %% =========================
    %% PROYECTILES Y TRAMPAS (DECORATOR)
    %% =========================
    class Proyectil {
        -Posicion pos
        -int velocidad
        -int alcance
        -int dano
        -boolean perforante
        +mover(Posicion destino) void
        +colisionar(Posicion pos) boolean
    }

    class Trampa {
        <<abstract>>
        #Posicion pos
        #int hp
        #int dano
        #boolean bloqueaPaso
        +colisionar(Posicion pos) boolean
        +activar(Personaje objetivo)* void
    }

    class TrampaBasica {
        +activar(Personaje objetivo) void
    }

    class TrampaDecorator {
        <<abstract>>
        +colisionar(Posicion pos) boolean
        +activar(Personaje objetivo) void
    }

    class TrampaExplosivaDecorator {
        -int radioExplosion
        -int danoExtra
        +activar(Personaje objetivo) void
    }

    class TrampaRalentizadoraDecorator {
        -int duracion
        -int reduccionVelocidad
        +activar(Personaje objetivo) void
    }

    class TrampaMuroDecorator {
        -int hpExtra
        -boolean bloqueaVision
        +activar(Personaje objetivo) void
    }

    class TrampaInmovilizadoraDecorator {
        -int duracionStun
        +activar(Personaje objetivo) void
    }

    Movimiento <|.. Proyectil
    Colision <|.. Proyectil
    Colision <|.. Trampa

    Trampa <|-- TrampaBasica
    Trampa <|-- TrampaDecorator
    TrampaDecorator "1" o-- "1" Trampa : envuelve
    TrampaDecorator <|-- TrampaExplosivaDecorator
    TrampaDecorator <|-- TrampaRalentizadoraDecorator
    TrampaDecorator <|-- TrampaMuroDecorator
    TrampaDecorator <|-- TrampaInmovilizadoraDecorator

    Player "1" *-- "0..*" Proyectil : dispara
    Saboteador "1" *-- "0..3" Trampa : coloca

    %% =========================
    %% CRISTALES Y 4 POWER-UPS
    %% =========================
    class Cristales {
        -Posicion pos
        -int valor
        +modificar(Player player) void
        +colisionar(Posicion pos) boolean
    }

    class PowerUps {
        <<abstract>>
        #Posicion pos
        #int duracion
        +modificar(Player player)* void
        +colisionar(Posicion pos) boolean
    }

    class PocionSalud {
        -int curacion
        +modificar(Player player) void
    }

    class PropulsorVelocidad {
        -int incremento
        +modificar(Player player) void
    }

    class Supercargador {
        +modificar(Player player) void
    }

    class Camuflaje {
        +modificar(Player player) void
    }

    Modificador <|.. Cristales
    Colision <|.. Cristales
    Modificador <|.. PowerUps
    Colision <|.. PowerUps
    PowerUps <|-- PocionSalud
    PowerUps <|-- PropulsorVelocidad
    PowerUps <|-- Supercargador
    PowerUps <|-- Camuflaje

    %% =========================
    %% ESTRUCTURAS DEL MAPA
    %% =========================
    class Estructura {
        <<abstract>>
        #Posicion pos
        +colisionar(Posicion pos) boolean
    }

    class Muro {
        -boolean bloqueaVision
        +colisionar(Posicion pos) boolean
    }

    class MuroDesc {
        -int hp
        +destruir() PowerUps
        +colisionar(Posicion pos) boolean
    }

    class NucleoEnergia {
        -int intervaloGeneracion
        +generarCristal() Cristales
    }

    class Salidas {
        -int cristalesDepositados
        -int cuentaRegresiva
        +depositarCristales(Player player) void
        +validarCristales(int meta) boolean
    }

    Colision <|.. Estructura
    Estructura <|-- Muro
    Estructura <|-- MuroDesc
    Estructura <|-- NucleoEnergia
    Estructura <|-- Salidas

    MuroDesc ..> PowerUps : «drops»
    NucleoEnergia ..> Cristales : «genera»

    %% =========================
    %% CONDICION DE VICTORIA
    %% =========================
    class ModoExtraccion {
        -int cristalesMeta
        -int cuentaRegresiva
        +evaluar(Laberinto laberinto) Jugador
    }

    Victoria <|.. ModoExtraccion

    %% =========================
    %% SINGLETONS: SERVIDOR Y LABERINTO
    %% =========================
    class Jugador {
        -String nombre
        +buscarPartida() void
        +elegirPersonaje(Creator factory) Player
        +conectarPartida(Servidor servidor) void
        +salir() void
    }

    class Laberinto {
        <<Singleton>>
        -Laberinto instancia$
        -int columnas
        -int filas
        -Laberinto()
        +getInstance()$ Laberinto
        +inicializarMapa() void
        +actualizarEstado() void
        +buscarCamino(Posicion origen, Posicion destino) List~Posicion~
    }

    class Servidor {
        <<Singleton>>
        -Servidor instancia$
        -String puerto
        -boolean partidaActiva
        -Servidor()
        +getInstance()$ Servidor
        +conectarJugador(Jugador jugador) boolean
        +desconectarJugador(Jugador jugador) void
        +validarAccion(Jugador jugador, String accion) boolean
        +evaluarVictoria() Jugador
        +enviarInformacion() void
        +recibirInformacion() void
        +guardarInformacion() void
    }

    Jugador "1" --> "0..1" Player : controla
    Jugador ..> Creator : «uses»
    Jugador ..> HabilidadDecorator : «equipa»
    Salidas "1" --> "1" Jugador : pertenece a

    Servidor "1" o-- "0..3" Jugador : gestiona
    Servidor "1" --> "1" Laberinto : coordina
    Servidor "1" --> "1" Victoria : evalua

    Laberinto "1" *-- "1..*" Estructura : contiene
    Laberinto "1" o-- "0..*" Cristales : ubica
    Laberinto "1" o-- "0..*" PowerUps : ubica
    Laberinto "1" o-- "0..*" Guardia : contiene
    Laberinto "1" o-- "1..3" Player : contiene

    Movimiento ..> Posicion : «uses»
    Colision ..> Posicion : «uses»
```
