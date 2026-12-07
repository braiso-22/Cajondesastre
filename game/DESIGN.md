# Cenital game — diseño del dominio

Dungeon crawler cenital por turnos. Cada nivel es un `Floor`: una rejilla de casillas (`Tile`) con crawlers encima.
Este documento solo trata el **dominio**: la UI queda fuera por ahora.

## Principios

Inspirados en *Rebuilding Pokémon with Object Oriented Programming* (Christopher Okhravi):

- **Top-down**: diseñar cada abstracción desde cómo se consume antes de decidir cómo se construye.
- **OOP inmutable, sin reducer**: los objetos no cambian; una operación devuelve un objeto nuevo.
- **Variación por datos y composición, no por subclases**: no hay una clase por tipo de entidad ni por habilidad, sino instancias configuradas.
- **Abstracciones que reducen complejidad**: ser pragmáticos y no añadir clases que hoy no aporten nada.
- **Hacer imposibles los estados imposibles** cuando el sistema de tipos lo permita.

## Decisiones acordadas

### 1. `Floor` es el contexto raíz

`Floor` contiene el estado global: sus casillas, todos los crawlers y el historial.
Por ahora no hay `Dungeon` por encima: con `Floor` es suficiente.

### 2. El historial vive dentro del `Floor`

Las acciones y efectos devuelven un `Floor` nuevo (`execute(...): Floor`). Lo que ocurre y no se deduce del estado
(un fallo, una inmunidad, cada golpe de un combo, una muerte, el resultado del azar) se registra como `Event`
en el historial del propio `Floor`, por ejemplo con `floor.record(event): Floor`.

Así la firma sigue siendo simple y no se pierde información para los tests ni para las reglas que dependen del pasado.

Eventos actuales: `Moved`, `Blocked`, `Hit`, `Died`.

### 3. `Turn(floor, actor)` es el contexto de una acción

`Turn` es lo que reciben acciones, efectos, condiciones y objetivos mientras alguien actúa:
en qué mundo estamos (`floor`) y quién actúa ahora (`actor`).

El objetivo **no** forma parte del turno: lo calcula un `Target` contra el turno
(`Self`, `Adjacent(direction)`...). Devuelve una lista porque puede haber 0, 1 o muchos afectados;
una lista vacía es el caso normal de "no hay nadie".

```
turn = Turn(floor, actor = #1)

Skill(Adjacent(North), Damage(5)).execute(turn)
  └─ Adjacent(North).resolve(turn)
       1. busca en turn.floor dónde está turn.actor (#1) → (4,5)
       2. mira la casilla al norte, (4,4) → allí está el crawler #7
       3. devuelve [#7]
  └─ Damage(5).apply(turn, #7) → Floor nuevo con #7 a −5 de vida + evento Hit en el historial
```

`Skill(target, effect)` es la acción genérica: aplica el efecto a cada objetivo, en orden, encadenando el `Floor`.
`Walk(direction)` es la acción de moverse.

### 4. Las entidades se referencian por `EntityId`

Con estado inmutable, una referencia a un objeto queda desactualizada en cuanto se crea un `Floor` nuevo.
Por eso todo (turnos, objetivos, eventos) referencia a las entidades por `EntityId`, y cada pieza
busca la entidad en el `Floor` que recibe.

### 5. Un único `Crawler`; héroe y monstruo son datos

No hay clases `Hero` ni `Monster`. Todos son `Crawler`, y lo que los distingue son sus datos:

- **`faction: Faction`** (enum, por pragmatismo, igual que `Element` en el vídeo) dice quién es hostil a quién
  (`crawler.isHostileTo(other)`).
- **`health: Health`**: value object que nunca es negativo; a 0 está agotada.
- **El `Floor` no sabe quién es el jugador.** Lo sabe la clase que gestiona la partida, que guarda su `EntityId` y la usa para:
  - decidir quién elige la acción de cada turno: el jugador si el actor es ese id, la IA en otro caso;
  - saber cuándo termina la partida: cuando ese crawler ya no está vivo.
- **El `Crawler` no decide nada**: es un dato. Cómo elige su acción un monstruo se diseña aparte.

### 6. Las posiciones las guarda el `Floor` en un mapa `Position → Crawler`, con coordenadas globales

- **Coordenadas globales**: el floor es una sola rejilla.
- **`Floor.crawlers: Map<Position, Crawler>`**:
  - Que dos crawlers ocupen la misma casilla es imposible por construcción, porque la clave del mapa es única.
  - Un crawler sin posición también es imposible: está en el mapa o no existe en el floor.
  - "¿Quién está en (4,4)?" es un acceso directo, lo que facilita choques, `Adjacent(direction)` y bloqueos.
- **El `Crawler` no sabe dónde está**: solo describe qué es (id, facción, vida...). El "dónde" es cosa del floor,
  y se le pregunta a él (`floor.positionOf(id)`, que devuelve `null` si ya no está).
- **Moverse es una operación del `Floor`** (`floor.move(id, direction): Floor`), no del crawler. Así la posición
  nunca puede quedar desincronizada. Es un paso a la casilla vecina; si no existe, no es transitable o está ocupada,
  el crawler no se mueve y se registra `Blocked`.

Alternativas descartadas:

- **Posición dentro del `Crawler`**: permite dos crawlers en la misma casilla, salvo que se valide a mano.
- **Crawlers dentro de cada room**: cambiar de room puede dejar al crawler en dos rooms o en ninguna.

### 7. El `Floor` solo tiene casillas; la room es un concepto del generador

`Floor.tiles: Map<Position, Tile>` es todo el terreno. No hay clase `Room` en el dominio.

- `Tile` es un enum (`Ground`, `Wall`, `Door`) con `isWalkable`. Las paredes son casillas no transitables.
- Una posición que no está en `tiles` no existe en el floor. `floor.contains(position)` lo dice y
  `floor.neighborOf(position, direction)` devuelve `null` fuera.
- Formas, tamaños e interiores con obstáculos son solo datos del mapa: no afectan al dominio.
- **El generador sí piensa en rooms** (por ejemplo, una rejilla 3×3 de rooms de 8×8 con paredes dobles)
  y las pinta en un único mapa de tiles. Esas medidas son configuración (`FloorLayout`), no reglas.
- **`Door` existe desde ya** aunque hoy se comporte como el suelo: es lo que permite recuperar el concepto de room.

Cuando una regla necesite saber "en qué room estoy" (`AllInRoom`, roles de room, IA que se activa al entrar...):

1. **Derivarla**: room = casillas transitables conectadas sin cruzar una `Door`. Preferida mientras no haya datos por room.
2. **Etiquetarla**: regiones con nombre en el floor, si una room necesita datos propios (rol, cerrada...).

Alternativas descartadas:

- **`Floor` con `rooms: List<Room>` y cada room con sus tiles**: añade la invariante de no solapamiento y una
  búsqueda por room sin que hoy ninguna regla lo necesite.
- **Room como rectángulo con paredes calculadas en el borde**: ata el dominio al 8×8 rectangular.

### 8. `Position` es solo una coordenada

`Position(x, y)` representa una casilla de la rejilla global: no tiene identidad (dos `Position(3, 4)` son la misma),
es inmutable (moverse calcula otra posición) y es la clave de los mapas del `Floor`.

**No conoce el tamaño del floor.** Solo valida que `x` e `y` no sean negativas.
Si una posición existe o no en un nivel lo decide el `Floor` que la usa.

Se implementa como **full value class** de Kotlin 2.5 (`value class Position(val x: Int, val y: Int)`).
Es experimental y está activada con `-Xfull-value-classes` en `game/build.gradle.kts`.

Alternativa descartada:

- **Validar el rango `0..23` en el `init` de `Position`**: acopla una coordenada al tamaño de un floor concreto,
  y cada ajuste de tamaño rompería el dominio y los tests.

### 9. Invariantes en el dominio, parámetros en datos

Hay dos tipos de reglas, y solo uno va en los `init`:

- **Invariantes estructurales**: se cumplen sea cual sea la configuración. Las valida el dominio.
  - Dos crawlers no comparten casilla (garantizado por el mapa, decisión 6).
  - Cada crawler está en una casilla transitable del floor.
  - Los ids de los crawlers son únicos.
- **Parámetros de diseño**: números que se ajustarán al probar el juego (número de rooms, rejilla 3×3,
  tamaño de room, tamaño del floor). **No se validan en el dominio**: viven en un dato de configuración
  (provisionalmente `FloorLayout`), que consume el generador del nivel, no el `Floor`.

El tamaño del `Floor` se deduce de sus casillas.

### 10. Morir es salir del mapa

Cuando `Damage` agota la vida de un crawler, se quita del floor y se registra `Died`.
"Vivo" equivale a "está en `crawlers`" (`floor.isAlive(id)`), así que no hay crawlers muertos ocupando casillas.
Un efecto sobre un id que ya no está no hace nada.

## Diagrama actual

```mermaid
classDiagram
    class Floor {
        <<immutable>>
        +tiles: Map~Position, Tile~
        +crawlers: Map~Position, Crawler~
        +history: List~Event~
        +contains(position: Position) Boolean
        +tileAt(position: Position) Tile?
        +neighborOf(position: Position, direction: Direction) Position?
        +crawlerAt(position: Position) Crawler?
        +positionOf(id: EntityId) Position?
        +crawler(id: EntityId) Crawler?
        +isAlive(id: EntityId) Boolean
        +move(id: EntityId, direction: Direction) Floor
        +replace(crawler: Crawler) Floor
        +remove(id: EntityId) Floor
        +record(event: Event) Floor
    }
    class Tile {
        <<enumeration>>
        Ground
        Wall
        Door
        +isWalkable: Boolean
    }
    class Position {
        <<value object>>
        +x: Int
        +y: Int
    }
    class Direction {
        <<enumeration>>
        North
        South
        East
        West
    }
    class FloorLayout {
        <<config del generador>>
        +roomCount
        +roomSize
    }
    class Crawler {
        <<immutable>>
        +id: EntityId
        +faction: Faction
        +health: Health
        +damaged(amount: Int) Crawler
        +isHostileTo(other: Crawler) Boolean
    }
    class Health {
        <<value object>>
        +points: Int
        +isDepleted: Boolean
    }
    class Faction {
        <<enumeration>>
        Adventurers
        Monsters
    }
    class Turn {
        <<immutable>>
        +floor: Floor
        +actor: EntityId
    }
    class Action {
        <<interface>>
        +execute(turn: Turn) Floor
    }
    class Skill {
        +target: Target
        +effect: Effect
    }
    class Walk {
        +direction: Direction
    }
    class Target {
        <<interface>>
        +resolve(turn: Turn) List~EntityId~
    }
    class Self
    class Adjacent {
        +direction: Direction
    }
    class Effect {
        <<interface>>
        +apply(turn: Turn, target: EntityId) Floor
    }
    class Damage {
        +amount: Int
    }
    class Event {
        <<sealed>>
        Moved
        Blocked
        Hit
        Died
    }
    Floor "1" *-- "*" Tile : indexed by Position
    Floor "1" *-- "*" Crawler : indexed by Position
    Floor "1" *-- "*" Event
    FloorLayout ..> Floor : configura la generación
    Crawler --> Faction
    Crawler --> Health
    Turn --> Floor
    Action <|.. Skill
    Action <|.. Walk
    Skill --> Target
    Skill --> Effect
    Target <|.. Self
    Target <|.. Adjacent
    Effect <|.. Damage
    Action ..> Turn
    Target ..> Turn
    Effect ..> Turn
```

## Pendiente de decidir

- **Clase gestora de la partida**: la propuesta es `Game(floor, player: EntityId)` con `play(action): Game` e `isOver()`.
  `play` ejecutaría la acción del jugador y después resolvería los turnos de los monstruos hasta que le toque otra vez al jugador.
- **Orden de los turnos**:
  - A. Ronda fija: jugador y luego cada monstruo vivo en orden.
  - B. Velocidad o energía.
  - C. Estrategia `TurnOrder` inyectada.
- **IA de los monstruos**: cómo se elige la acción de un crawler que no controla el jugador.
- **Composición de acciones**: el resto del equivalente de `Move → Attempt → Effect / Condition / Number` del vídeo
  (precisión, combos, condiciones, números dinámicos). Hoy solo existen `Skill`, `Target` y `Effect`.
- **Azar**: fuente de aleatoriedad inyectable para que los tests sean deterministas.
- **Rooms en las reglas**: cuándo hacen falta y si se derivan o se etiquetan (decisión 7).
- **Generación del nivel**: rejilla de rooms, puertas, llaves, y la forma de `FloorLayout`.
- **Objetos sobre el terreno** (llaves, cofres...): irían en otro mapa del floor, no en `Tile`.
