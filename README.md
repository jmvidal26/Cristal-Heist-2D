# Cristal-Heist-2D

## semana 1

- Se inico el boceto//mvp
- Se crearon interfaces bases y el Player
- Faltan las facorys y trampa/proyectil
- Falta agua

  - Ya no falta ni trampa ni proyectil
  - Ya tomé agua
  - Factory terminado pero en revisión

- Se está haciendo el "boceto" para el coop + multijugador
- Investigaciones arduas sobre hacer conexión Red/Local

- Información importante: qué es un socket.
  - Qué es un Socket y cómo se conecta
      Un socket es un punto de conexión de red identificado por dos datos: una dirección IP (la computadora destino, como 127.0.0.1 / localhost si pruebas en tu propia PC, o 192.168.1.x en red local) y un puerto (un número del 1 al 65535, por ejemplo 5000, que identifica a tu aplicación dentro de esa PC). Una vez conectados dos sockets, funcionan como una tubería bidireccional: todo lo que uno escribe en su salida, el otro lo lee en su entrada.

## Bugs detectados y corregidos (22-12-2026)

- `Player.getSpawnPoint()` se llamaba a sí mismo (`StackOverflowError`).
- Cooldowns de Tirador, Tanque y Saboteador ignoraban `ahoraMs` y fallaban en `t=0`.
- Escudo del Tanque y rotura de seto usaban el reloj real en vez de `ahoraMs`.
- `estaCaminando()` no detectaba movimiento en `t=0`.
- Proyectiles recién creados saltaban la casilla adyacente; perforantes repetían impacto y no se detenían al agotar rango.
- La cornucopía no recibía `ahoraMs` al generar cristales.
- `agregarJugador()` no activaba la partida e `iniciarMultijugador()` permitía IDs duplicados.
- `MuroDesc.destruirYSoltarBonus()` podía soltar el bonus más de una vez.
- Guardias con waypoints en celdas bloqueadas se atascaban; ahora validan transitabilidad y BFS no devuelve celdas bloqueadas.
- Reusar un jugador en otra partida conservaba trampas, cooldown, escudo, efectos, parálisis y clones; `reiniciarEstado(ahoraMs)` limpia todo.
- Salidas sin jugador conservaban dueños previos y podían duplicarse; `prepararPartida()` asigna dueños únicos.
- La cornucopía no sincronizaba su reloj al inicio de una partida simulada ni se ajustaba si el reloj retrocedía.
- `EstadoArena` serializaba según el locale (dígitos no ASCII) y `ProtocoloRed.dividirCampos()` dejaba `\r\n`.
- La recogida de cristales y el brillo no respetaban la expiración del camuflaje según `ahoraMs`.
- Los getters de efectos y parálisis daban activo con tiempos negativos.
- `ModoExtraccion` descontaba solo 1 s por tick y no reiniciaba su estado entre partidas.
- `atacarJugador()`, `setHp()` y `setIncapacitado()` usaban el reloj real en vez de `ahoraMs`; se añadieron sobrecargas temporales.
- `Jugador.elegirPersonaje()` usaba `toUpperCase()` dependiente del locale.

## Bugs detectados y corregidos (26-12-2026)

- Se agregó la extensión `.java` a `ClienteArena`, `GestorPantallas`, `Ventana`, `Pantalla` y `PantTitulo` para que compilen con `javac`/NetBeans.
- `Pantalla` y `PantTitulo` declaraban paquetes incorrectos (`Pantalla` y `Pantallas`); se unificaron en `Ui.Pantallas`.
- `ClienteArena` concatenaba `UNIRSE` y `MOVER` sin sanitizar; ahora usa `ProtocoloRed.construirUnirse(...)` y `construirMover(...)`, y cierra el socket si falla `conectar(...)`.
- `ServidorArena.enviarATodos()` ahora copia la lista de clientes fuera del lock, filtra sockets sin `UNIRSE` (`jugadorId != -1`), espera brevemente tras enviar `MSG_FIN` antes de cerrar y valida el puerto en `main()`.
- `EstadoArena` y sus clases internas (`DatoJugador`, `DatoGuardia`, `DatoObjeto`, `DatoSalida`) ahora definen `serialVersionUID = 1L`.

## Autores

| [<img src="https://github.com/emmjruiz.png" width="100px;"/><br /><sub><b>@emmjruiz</b></sub>](https://github.com/emmjruiz) | [<img src="https://github.com/cmrpuntos.png" width="100px;"/><br /><sub><b>@cmrpuntos</b></sub>](https://github.com/cmrpuntos) | [<img src="https://github.com/jmvidal26.png" width="100px;"/><br /><sub><b>@jmvidal26</b></sub>](https://github.com/jmvidal26) |
| :---: | :---: | :---: |

