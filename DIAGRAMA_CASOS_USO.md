# Diagrama de Casos de Uso — Cristal-Heist-2D

```mermaid
flowchart LR
    %% Actores
    J((Jugador local))
    H((Host))
    C((Cliente remoto))
    S((Servidor))

    %% Casos de uso
    UC1([Iniciar aplicación])
    UC2([Elegir personaje])
    UC3([Elegir clase Tirador/Tanque/Saboteador])
    UC4([Elegir decorador Clon])
    UC5([Crear sala / Hostear])
    UC6([Conectar a sala])
    UC7([Esperar en sala])
    UC8([Iniciar partida])
    UC9([Mover personaje])
    UC10([Atacar])
    UC11([Usar habilidad])
    UC12([Recoger cristal])
    UC13([Recoger power-up])
    UC14([Depositar cristales en salida])
    UC15([Destruir muro])
    UC16([Recibir daño / respawn])
    UC17([Evaluar victoria/derrota])
    UC18([Desconectar])
    UC19([Mostrar resultados])

    %% Relaciones jugador
    J --> UC1
    J --> UC2
    J --> UC9
    J --> UC10
    J --> UC11
    J --> UC12
    J --> UC13
    J --> UC14
    J --> UC15
    J --> UC16
    J --> UC18

    %% Seleccion
    UC2 --> UC3
    UC2 --> UC4

    %% Host
    H --> UC5
    H --> UC8
    H --> UC19

    %% Cliente
    C --> UC6
    C --> UC7
    C --> UC9
    C --> UC10
    C --> UC11
    C --> UC12
    C --> UC13
    C --> UC14
    C --> UC15
    C --> UC18

    %% Servidor
    S --> UC8
    S --> UC17
    S --> UC19

    %% Inclusiones
    UC5 -. "<<include>>" .-> UC1
    UC6 -. "<<include>>" .-> UC1
    UC8 -. "<<include>>" .-> UC7
    UC17 -. "<<include>>" .-> UC19
```

## Notas
- Actores: Jugador local (cualquier cliente), Host (jugador que crea sala), Cliente remoto (se une), Servidor (ControladorArena).
- Flujos: título → selección → sala → arena → resultados.