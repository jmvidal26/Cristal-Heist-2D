# Diagrama de Clases — Cristal-Heist-2D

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
            +equals(Object obj) boolean
            +hashCode() int
            +toString() String
        }

        class Creator {
            <<abstract>>
            +crear()* Player
        }
        class FacTirador {
            +crear() Player
        }
        class FacTanque {
            +crear() Player
        }
        class FacSaboteador {
            +crear() Player
        }

        class Player {
            <<abstract>>
            +String DIR_ARRIBA$
            +String DIR_ABAJO$
            +String DIR_IZQUIERDA$
            +String DIR_DERECHA$
            +long TIEMPO_RESPAWN_MS$
            +long DURACION_ESCUDO_MS$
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
            #long cooldownAux
            #long tiempoMuerte
            #String tipo
            #String direccion
            +habilidad()* void
            +ataque() void
            +dispara() Proyectil
            +recibirDano(int cantidad) void
            +absorberDanoConEscudos(int cantidad) int
            +limpiarEscudosAlMorir() void
            +Mover(Posicion pos) void
            +Colicionar(Posicion pos) boolean
            +Teclado() void
            +recolectarCristal(Cristal cristal) void
            +derramarCristales() List~Cristal~
            +recalcularVelocidad() void
            +respawn() void
            +celdaSiguiente() Posicion
        }

        class Tirador {
            +habilidad() void
        }
        class Tanque {
            -boolean escudoActivo
            -int absorcionEscudo
            -long finEscudoMs
            -int absorcionMaxima
            +habilidad() void
            -actualizarEscudo() void
            +absorberDanoConEscudos(int cantidad) int
            +limpiarEscudosAlMorir() void
            +isEscudoActivo() boolean
            +getAbsorcionEscudo() int
        }
        class Saboteador {
            -List~Trampa~ trampasColocadas
            -int maxTrampas
            +habilidad() void
            +getTrampasColocadas() List~Trampa~
            +getMaxTrampas() int
        }

        class Proyectil {
            -Posicion posicion
            -String direccion
            -int velocidad
            -int alcance
            -int dano
            -boolean perforante
            -int recorrido
            -boolean activo
            +Mover(Posicion destino) void
            +Colicionar(Posicion pos) boolean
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
            +Colicionar(Posicion pos) boolean
        }

        class Cristal {
            -Posicion posicion
            -int valor
            +modificar(Player player) void
            +Colicionar(Posicion pos) boolean
        }
    }

    namespace Decorator {
        class HabilidadDecorator {
            <<abstract>>
            #Player player
            +getPlayer() Player
            +habilidad() void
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

        class ClonDecorator {
            -int cantidadClones
            -int duracionClon
            -int clonesActivos
            -List~Posicion~ posicionesClones
            +habilidad() void
            -invocarClones() void
            +getCantidadClones() int
            +getDuracionClon() int
            +getClonesActivos() int
            +getPosicionesClones() List~Posicion~
        }
    }

    namespace crystalheist2d {
        class CrystalHeist2D {
            +main(String[] args)$ void
        }
    }

    %% Realización de interfaces
    Movimiento <|.. Player
    Controlable <|.. Player
    Personaje <|.. Player
    Colision <|.. Player
    Movimiento <|.. Proyectil
    Colision <|.. Proyectil
    Colision <|.. Trampa
    Colision <|.. Cristal

    %% Herencia de héroes
    Player <|-- Tirador
    Player <|-- Tanque
    Player <|-- Saboteador

    %% Factory Method
    Creator <|-- FacTirador
    Creator <|-- FacTanque
    Creator <|-- FacSaboteador
    FacTirador ..> Tirador : «create»
    FacTanque ..> Tanque : «create»
    FacSaboteador ..> Saboteador : «create»
    Creator ..> Player : «uses»

    %% Decorator
    Player <|-- HabilidadDecorator
    HabilidadDecorator "1" o-- "1" Player : envuelve
    HabilidadDecorator <|-- ClonDecorator

    %% Asociaciones y dependencias
    Player "1" *-- "1..2" Posicion : posicion
    Player "1" --> "0..*" Proyectil : dispara
    Saboteador "1" *-- "0..3" Trampa : coloca
    Tirador ..> Proyectil : «create»
    Cristal ..> Player : «uses»
    Trampa ..> Personaje : «uses»
```

## Patrones presentes

- **Factory Method:** `Creator` → `FacTirador`, `FacTanque`, `FacSaboteador`.
- **Decorator:** `HabilidadDecorator` (envuelve a `Player`) → `ClonDecorator`.

## Notas rápidas detectadas al inspeccionar el código

- En `Interfaces/Colision.java` el método se llama `Colisionar(Posicion)` (con **s**), mientras que en `Player`, `Proyectil`, `Trampa`, `Cristal` y `HabilidadDecorator` está escrito `Colicionar(Posicion)` (con **c**). Conviene unificarlo para que compile sin error.
- En `Interfaces/Controlable.java` la firma es `Teclado(Component pantalla)`, mientras que en `Player` y `HabilidadDecorator` se define `Teclado()` sin parámetros.
