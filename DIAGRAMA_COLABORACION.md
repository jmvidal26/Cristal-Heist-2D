# Diagrama de Colaboración (Comunicación) — Cristal-Heist-2D

Representa un turno típico de movimiento multijugador: el cliente envía MOVER, el servidor procesa y difunde el nuevo estado.

```mermaid
flowchart TD
    A["1: ClienteArena.enviarMovimiento(dir)"]
    B["2: ManejadorCliente.run() lee MOVER"]
    C["3: ServidorArena.procesarMovimiento(id, dir)"]
    D["4: ControladorArena.moverJugador(id, dir, now)"]
    E["5: Laberinto.moverJugador(player, dir, now)"]
    F["6: Player.setPosicion(pos)"]
    G["7: Laberinto.recogerObjetosEnCelda(player, now)"]
    H["8: Salidas.depositarCristales(player, now)"]
    I["9: ControladorArena.evaluarCondicionFin(now)"]
    J["10: Victoria.evaluar(arena, jugadores)"]
    K["11: new EstadoArena(controlador, now)"]
    L["12: ServidorArena.enviarATodos(estado)"]
    M["13: ManejadorCliente.enviar(estado)"]
    N["14: ClienteArena.getUltimoEstado()"]
    O["15: PantArena.render(estado)"]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    D --> G
    G --> H
    D --> I
    I --> J
    D --> K
    K --> L
    L --> M
    M --> N
    N --> O
```

## Notas
- Numeración indica el orden de mensajes de un turno de movimiento.
- El bucle de juego del servidor (`ejecutarBucleJuego`) repite pasos 9-14 cada TICK_MS (100 ms) aun sin entrada del jugador (actualización de arena, guardias, power-ups).