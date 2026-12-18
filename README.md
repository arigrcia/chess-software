# chess-software

Sistema de salas para jugar al ajedrez, de Ingeniería del Software II (ULPGC). Dos jugadores entran con su nombre, uno abre una sala, el otro se une con el id de la sala y juegan una partida de ajedrez, cada uno desde su propia ventana. Las partidas se guardan y se pueden volver a ver jugada a jugada.

El sistema está formado por tres servicios backend independientes y un cliente de escritorio, todos escritos en Java con arquitectura hexagonal.

## Módulos

| Módulo | Carpeta | Puerto | Responsabilidad |
|---|---|---|---|
| user-service | `applications/user-service` | 8081 | Registra a los usuarios y sabe quién está conectado |
| room-service | `applications/room-service` | 8082 | Abre salas y deja que se una un segundo jugador |
| game-service | `applications/game-service` | 8083 | Crea partidas, valida las jugadas con las reglas del ajedrez y las guarda |
| chess-client | `applications/chess-client` | — | Cliente de escritorio Swing que usan los jugadores |

Cada módulo es un proyecto Maven independiente con la misma estructura (chess-client no tiene `domain` ni `operations`, porque las reglas y las acciones están en los servicios):

```
software.ulpgc.chess
├── architecture
│   ├── model        datos inmutables (records y enums)
│   ├── domain       lógica de negocio (reglas, errores)
│   ├── ports        interfaces hacia el exterior
│   └── operations   una clase por acción (patrón Command)
└── infrastructure
    ├── adapters     implementaciones de los puertos (HTTP, ficheros, memoria, Gson, FEN)
    ├── swing        interfaz gráfica (solo chess-client)
    └── Main         conexión de puertos y adaptadores
```

## Arquitectura

Diagrama UML de componentes: los cuatro componentes, los puertos que usan y las conexiones HTTP entre ellos.

```mermaid
classDiagram
    direction LR
    class ChessClient {
        <<component>>
        cliente de escritorio Swing
    }
    class UserService {
        <<component>>
        puerto 8081
        data/users
    }
    class RoomService {
        <<component>>
        puerto 8082
        data/rooms
    }
    class GameService {
        <<component>>
        puerto 8083
        data/games
    }
    class UserGateway {
        <<interface>>
        connect(name)
        disconnect(name)
    }
    class RoomGateway {
        <<interface>>
        open(player) String
        join(room, player) List
    }
    class GameGateway {
        <<interface>>
        create(id, white, black) String
        load(id) GameState
        play(id, player, move)
        destinations(id, from) List
        positions(id) List
    }
    class UserDirectory {
        <<interface>>
        isConnected(name) boolean
    }
    ChessClient ..> UserGateway : usa
    ChessClient ..> RoomGateway : usa
    ChessClient ..> GameGateway : usa
    UserGateway ..> UserService : HTTP /users
    RoomGateway ..> RoomService : HTTP /rooms
    GameGateway ..> GameService : HTTP /games
    RoomService ..> UserDirectory : usa
    UserDirectory ..> UserService : HTTP /users/name
```

Una sala y su partida comparten el mismo id. Cuando el segundo jugador se une a la sala, su cliente crea la partida en game-service con el id de la sala, y el cliente que abrió la sala la ve aparecer. Así room-service y game-service nunca necesitan llamarse entre sí.

## Cómo ejecutarlo

### Con los scripts de automatización

Requisitos: Docker y Java 26. Los scripts compilan con la imagen `mirror.gcr.io/library/maven:3.9-eclipse-temurin-26` (la imagen oficial de Maven servida desde el mirror de Google, para no depender del límite de descargas de Docker Hub), así que no hace falta tener Maven instalado.

Dependencias (las descarga Maven):

| Dependencia | Versión | Uso |
|---|---|---|
| JDK | 26 | Lenguaje y Swing para el cliente |
| Javalin | 7.2.4 | Servidor HTTP de los tres servicios |
| Gson | 2.15.0 | JSON en ficheros y respuestas |
| JUnit Jupiter | 6.1.3 | Tests |
| AssertJ | 3.27.7 | Aserciones de los tests |

```bash
bash automation/test.sh              # pasa los tests de los cuatro módulos
bash automation/start.sh             # compila y arranca los tres servicios
bash automation/run-chess-client.sh  # abre una ventana del cliente (una por jugador)
bash automation/stop.sh              # para los servicios
```

Los servicios escriben sus logs en `data/logs` y sus datos en `data/users`, `data/rooms` y `data/games`.

### Desde IntelliJ IDEA

1. Abrir la carpeta `chess-software` y añadir los cuatro `pom.xml` de `applications` como proyectos Maven.
2. Ejecutar `software.ulpgc.chess.infrastructure.Main` de user-service, room-service y game-service.
3. Ejecutar `software.ulpgc.chess.infrastructure.Main` de chess-client dos veces (permitiendo varias instancias en la configuración de ejecución).

### Configuración

Cada módulo lee sus puertos y direcciones de `src/main/resources/configuration.json`, sin valores fijos en el código:

| Módulo | Configuración |
|---|---|
| user-service | `port` 8081, `folder` `data/users` |
| room-service | `port` 8082, `folder` `data/rooms`, `users` (dirección de user-service) |
| game-service | `port` 8083, `folder` `data/games` |
| chess-client | `users`, `rooms` y `games` (direcciones de los tres servicios) |

No hace falta instalar ninguna base de datos: cada servicio guarda ficheros JSON en su carpeta, que se crea sola. Los puertos 8081, 8082 y 8083 tienen que estar libres.

### Cómo se juega

1. Cada jugador escribe su nombre (solo letras, números, `-` y `_`).
2. El primero elige **Create room** y comparte el id de sala que aparece.
3. El segundo elige **Join room** y escribe ese id. El tablero se abre para los dos: quien creó la sala juega con blancas y quien se unió, con negras. Cada jugador ve sus piezas en la parte de abajo.
4. Al pulsar una pieza se selecciona y sus destinos legales se pintan en verde. Al pulsar un destino se mueve. Las jugadas ilegales, y las que se intentan fuera de turno, se rechazan indicando el motivo.
5. **Replay game** pide el id de una partida y la enseña jugada a jugada con ◀ ▶.

### Mecanismo de conexión

Diagrama UML de secuencia de dos jugadores empezando una partida. El cliente que abrió la sala pregunta a game-service cada segundo hasta que la partida existe, y durante la partida los dos clientes la consultan cada segundo para ver las jugadas del rival.

```mermaid
sequenceDiagram
    actor Alice
    participant ClientA as chess-client (Alice)
    participant Users as user-service
    participant Rooms as room-service
    participant Games as game-service
    participant ClientB as chess-client (Bob)
    actor Bob

    Alice->>ClientA: nombre y Create room
    ClientA->>Users: POST /users?name=alice
    ClientA->>Users: POST /users/alice/connect
    ClientA->>Rooms: POST /rooms?player=alice
    Rooms->>Users: GET /users/alice
    Rooms-->>ClientA: 201 room-1
    loop cada segundo
        ClientA->>Games: GET /games/room-1
        Games-->>ClientA: 404 GameNotFound
    end
    Bob->>ClientB: nombre, Join room y room-1
    ClientB->>Users: POST /users?name=bob
    ClientB->>Users: POST /users/bob/connect
    ClientB->>Rooms: POST /rooms/room-1/players?player=bob
    Rooms-->>ClientB: 200 alice bob
    ClientB->>Games: POST /games?id=room-1&white=alice&black=bob
    Games-->>ClientB: 201 room-1
    ClientA->>Games: GET /games/room-1
    Games-->>ClientA: 200 partida
    Alice->>ClientA: pulsa e2 y e4
    ClientA->>Games: POST /games/room-1/moves?move=e2e4&player=alice
    ClientB->>Games: GET /games/room-1
    Games-->>ClientB: 200 tablero tras e2e4
```

## Capturas

**Sala.** Quien crea la sala ve su id y espera a que se una el rival.

![Ventana de espera con el id de la sala](docs/screenshots/room.png)

**Tablero.** Partida en curso: la pieza seleccionada en amarillo y sus destinos legales en verde.

![Tablero con un alfil seleccionado y sus destinos en verde](docs/screenshots/board.png)

**Historial.** Repetición de una partida guardada, jugada a jugada.

![Repetición de una partida con los botones para avanzar y retroceder](docs/screenshots/replay.png)

## Contrato HTTP

Todos los errores responden con su código de estado y un mensaje en texto plano. Los datos mal escritos (una casilla `z9`, una jugada `e2`) responden 400.

### user-service (8081)

| Método | Ruta | Respuesta | Errores |
|---|---|---|---|
| POST | `/users?name=alice` | 201, el nombre | 400 MissingData, 400 InvalidName, 409 UserExists |
| GET | `/users/{name}` | 200, `true` o `false` (conectado) | 404 UserNotFound |
| POST | `/users/{name}/connect` | 200 | 404 UserNotFound |
| POST | `/users/{name}/disconnect` | 200 | 404 UserNotFound |

### room-service (8082)

| Método | Ruta | Respuesta | Errores |
|---|---|---|---|
| POST | `/rooms?player=alice` | 201, el id de la sala | 400 MissingData, 403 UserDisconnected |
| POST | `/rooms/{id}/players?player=bob` | 200, los jugadores: `alice bob` | 400 MissingData, 403 UserDisconnected, 404 RoomNotFound, 409 AlreadyInRoom, 409 RoomFull |

### game-service (8083)

| Método | Ruta | Respuesta | Errores |
|---|---|---|---|
| POST | `/games?id=room-1&white=alice&black=bob` | 201, el id de la partida (`id` es opcional) | 400 MissingData, 409 GameExists |
| GET | `/games/{id}` | 200, JSON con id, jugadores, jugadas, tablero (FEN), turno, estado y fecha | 404 GameNotFound |
| POST | `/games/{id}/moves?move=e2e4&player=alice` | 200, todas las jugadas hechas | 400 MissingData, 400 InvalidMove, 403 NotYourTurn, 404 GameNotFound |
| GET | `/games/{id}/moves?from=e2` | 200, destinos legales: `e3 e4` | 404 GameNotFound |
| GET | `/games/{id}/positions` | 200, lista JSON con el tablero (FEN) tras cada jugada | 404 GameNotFound |

## Modelo de datos

Diagrama UML de clases de los registros que guardan los servicios.

```mermaid
classDiagram
    class User {
        String name
        boolean connected
    }
    class Room {
        String id
        List~String~ players
    }
    class GameRecord {
        String id
        String white
        String black
        List~String~ moves
        String created
        GameStatus status
    }
    class GameStatus {
        <<enumeration>>
        InProgress
        Checkmate
        Stalemate
    }
    GameRecord --> GameStatus
    Room ..> User : los jugadores son nombres de usuario
    GameRecord ..> Room : mismo id
```

Cada servicio guarda sus registros como ficheros JSON, uno por usuario, sala o partida. Una partida solo guarda su lista de jugadas: el tablero se reconstruye volviendo a jugarlas desde la posición inicial.

## Diseño de game-service

Diagrama UML de clases de la estructura hexagonal de game-service: las operaciones usan el dominio y los puertos, y los adaptadores implementan los puertos.

```mermaid
classDiagram
    direction LR
    class Operation {
        <<interface>>
        execute(Input) Output
    }
    class GameStore {
        <<interface>>
        save(GameRecord)
        load(String) Optional~GameRecord~
    }
    class Rule {
        <<interface>>
        check(Move) boolean
    }
    Operation <|.. NewGameOperation
    Operation <|.. MoveOperation
    Operation <|.. GameQueryOperation
    Operation <|.. LegalMovesOperation
    Operation <|.. GamePositionsOperation
    MoveOperation --> MoveValidator
    MoveValidator --> "*" Rule
    Rule <|.. PieceMovementRule
    Rule <|.. KingSafetyRule
    Rule <|.. OnlyMoveOwnPiecesRule
    GameStore <|.. MemoryGameStore
    GameStore <|.. FileGameStore
    GameStore <|.. LoggingGameStore
    LoggingGameStore --> GameStore : decora
    Game ..|> Iterable
```

| Patrón | Dónde |
|---|---|
| Command | Una `Operation` por acción en los tres servicios |
| Puertos y adaptadores | Interfaces de `ports` con adaptadores HTTP, de ficheros, de memoria, FEN y Gson |
| Strategy / abierto-cerrado | `MoveValidator` comprueba una lista de `Rule`, una clase por regla |
| Template method | `PieceMovementRule` y `SlidingPieceMovementRule` |
| Iterator | `Game` es `Iterable<Position>` y se usa para responder todas las posiciones de una partida |
| Decorator | `LoggingGameStore` añade logs a cualquier `GameStore` |
| Observer | `GameMonitor` en el cliente pide la partida cada segundo y avisa al tablero y al título de la ventana |

Todo el modelo es inmutable: records, copias defensivas y operaciones que devuelven objetos nuevos.

## Diseño de chess-client

El cliente aplica una arquitectura hexagonal ligera: la ventana es el adaptador de entrada, la interacción está en un modelo sin Swing ni HTTP, y los servicios se alcanzan a través de puertos.

| Parte | Clases |
|---|---|
| Interfaz (adaptador de entrada) | `Lobby`, `ChessFrame`, `BoardPanel`, `BoardView`, `ReplayFrame`, `GameMonitor` |
| Interacción (modelo) | `MoveSelection` convierte dos clics en una jugada, `Replay` recorre una partida, `Orientation` gira el tablero, `BoardLayout` y `GameState` guardan lo que se ve |
| Puertos de servicio | `UserGateway`, `RoomGateway`, `GameGateway` |
| Adaptadores de comunicación | `HttpUserGateway`, `HttpRoomGateway`, `HttpGameGateway` |
| Doble de prueba | `MockGameGateway` sustituye a `HttpGameGateway` en los tests de `GameMonitor`, sin servidor y sin cambiar `GameMonitor` |

La interfaz nunca construye peticiones HTTP: solo llama a los puertos, y `Main` decide qué adaptador usar.

## Ideas propias

- **Destinos legales.** Al seleccionar una pieza, el cliente pregunta a game-service sus jugadas legales y pinta los destinos en verde. Ayuda a quien está aprendiendo y evita jugadas rechazadas, sin copiar las reglas en el cliente: siguen estando solo en el servidor.
- **Tablero girado.** El jugador de negras ve el tablero desde su lado. `Orientation` traduce cada posición de la pantalla a una casilla (igual para blancas, `7 - i` para negras), tanto al pintar como al hacer clic. Cada jugador ve la partida como en un tablero real, y encaja con un sistema en el que cada uno juega desde su propia ventana.
- **Repetición.** Cualquier partida guardada se puede volver a ver jugada a jugada desde el menú inicial. Aprovecha que el sistema ya guarda todas las jugadas y convierte el registro en algo útil para repasar una partida.

## Reglas validadas

- Movimiento de todas las piezas: peón (una o dos casillas, captura en diagonal), caballo, alfil, torre, dama y rey.
- Turnos: solo mueve el jugador al que le toca (game-service comprueba quién envía la jugada), y solo sus propias piezas.
- No se pueden capturar piezas propias ni saltar por encima de otras piezas.
- El rey no puede quedar en jaque: se rechazan las jugadas de piezas clavadas y las que no salen del jaque.
- El jaque mate y el ahogado terminan la partida.

## Límites conocidos

- No están implementados el enroque, la captura al paso ni la coronación.
- No hay contraseñas: cualquiera que escriba el nombre de un jugador puede jugar por él.
- El cliente pide la partida cada segundo en vez de recibir eventos del servidor.
- Los datos se guardan en ficheros, sin base de datos ni copias de seguridad.
- Dos peticiones simultáneas sobre la misma sala o partida no están sincronizadas: se guardaría la última.

## Verificación

- Tests unitarios con JUnit y AssertJ en todos los módulos (255 tests). Los adaptadores HTTP se prueban contra un servidor HTTP falso.
- GitHub Actions ejecuta `automation/test.sh` en cada push.
- El historial sigue Conventional Commits, y algunos errores se descubrieron primero con un test en rojo y se arreglaron en un commit posterior.

Además de los tests, se ha comprobado el sistema completo desde una copia limpia del repositorio, con los tres servicios en marcha:

| Comprobación | Resultado |
|---|---|
| Dos usuarios se conectan, uno abre una sala y el otro se une | 201 con el id de la sala y 200 `alice bob` |
| Un usuario sin conectar abre una sala | 403 `alice is not connected` |
| Un tercer jugador intenta unirse | 409, sala llena |
| Jugada ilegal `e2e5` | 400 `Illegal move e2 -> e5` |
| Jugada fuera de turno | 403 `It is not the turn of bob` |
| Jugada mal escrita `e2` | 400 `Invalid move: e2` |
| Partida que no existe | 404 `No game with id nope` |
| Reiniciar los servicios a mitad de partida | La partida se conserva y se puede seguir jugando |
| Mate del loco (`f2f3 e7e5 g2g4 d8h4`) | Estado `Checkmate` y no se admiten más jugadas |
| Consultar el histórico de la partida | 200 con el tablero después de cada jugada |
