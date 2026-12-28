# Diagramas de Secuencia — Cristal-Heist-2D

## 1. Conexión y unión a sala

```mermaid
sequenceDiagram
    participant C as Cliente (PantSeleccion)
    participant CA as ClienteArena
    participant SA as ServidorArena
    participant MC as ManejadorCliente
    participant J as Jugador

    C->>CA: conectar(host, puerto, nombre, clase, decorador)
    CA->>SA: socket connect
    SA->>MC: new ManejadorCliente(socket, servidor)
    MC->>MC: start()
    MC->>SA: registrarJugador(MC, nombre, clase, decorador)
    SA->>J: new Jugador(id, nombre)
    SA->>J: elegirPersonaje(fabrica, decorador)
    SA->>MC: enviar(BIENVENIDA)
    SA->>SA: enviarATodos(SALA)
    alt sala llena (3 jugadores)
        SA->>SA: iniciarPartida()
        SA->>SA: new ControladorArena()
        SA->>SA: iniciarMultijugador(jugadores)
        SA->>MC: enviar(INICIO)
        SA->>SA: start ejecutarBucleJuego
    end
```

## 2. Turno de movimiento en partida

```mermaid
sequenceDiagram
    participant U as Ui PantArena
    participant CA as ClienteArena
    participant SA as ServidorArena
    participant MC as ManejadorCliente
    participant CArena as ControladorArena
    participant L as Laberinto
    participant P as Player

    U->>CA: enviarMovimiento(dir)
    CA->>SA: MOVER dir
    SA->>MC: run() lee comando
    MC->>SA: procesarMovimiento(id, dir)
    SA->>CArena: moverJugador(id, dir, now)
    CArena->>L: moverJugador(player, dir, now)
    L->>P: setPosicion(pos)
    L-->>CArena: true/false
    CArena->>L: recogerObjetosEnCelda(player, now)
    CArena->>CArena: evaluarCondicionFin(now)
    SA->>SA: new EstadoArena(controlador, now)
    SA->>MC: enviar(estado)
    MC->>CA: estado
    CA->>U: getUltimoEstado()
    U->>U: render(estado)
```

## 3. Desconexión de jugador

```mermaid
sequenceDiagram
    participant MC as ManejadorCliente
    participant SA as ServidorArena
    participant CArena as ControladorArena
    participant L as Laberinto
    participant P as Player

    MC->>SA: desconectarCliente(MC)
    alt partida no iniciada
        SA->>SA: jugadores.remove(id)
        SA->>SA: enviarATodos(SALA)
    else partida en curso
        SA->>CArena: desconectarJugador(id, now)
        CArena->>P: derramarCristales(now)
        CArena->>L: colocarCristalesDerramados(...)
        CArena->>L: cancelarCuentaRegresiva(salida)
        CArena->>CArena: jugadores.remove(j)
        alt sin jugadores
            CArena->>CArena: activo = false
            SA->>SA: detener()
        end
    end
```

## 4. Evaluación de victoria (Extracción)

```mermaid
sequenceDiagram
    participant SA as ServidorArena
    participant CArena as ControladorArena
    participant EX as ModoExtraccion
    participant L as Laberinto
    participant J as Jugador

    SA->>CArena: actualizar(now)
    CArena->>L: actualizarArena(players, now)
    CArena->>CArena: evaluarCondicionFin(now)
    CArena->>EX: evaluar(arena, jugadores, now)
    EX->>L: consulta cristales depositados
    EX-->>CArena: vencedor (o null)
    alt vencedor != null
        CArena->>CArena: partidaTerminada = true
        CArena->>CArena: resultado = VICTORIA_EXTRACCION
        SA->>SA: enviarATodos(FIN)
    end
```