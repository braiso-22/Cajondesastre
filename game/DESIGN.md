# Cenital game — diseño del dominio

Dungeon crawler cenital por turnos. Cada nivel es un `Floor`: una rejilla de casillas (`Tile`) con crawlers encima.
Este documento trata sobre todo el **dominio**. La capa de aplicación para la UI web está en la decisión 33.

> **Estado del código**: el event sourcing (decisiones 11 a 15) está implementado, salvo el azar (no hay aleatoriedad todavía).
> `Game.play` solo ejecuta la acción del jugador: los turnos de los monstruos esperan al orden de turnos y a la IA.

## Principios

Inspirados en *Rebuilding Pokémon with Object Oriented Programming* (Christopher Okhravi):

- **Top-down**: diseñar cada abstracción desde cómo se consume antes de decidir cómo se construye.
- **OOP inmutable, sin reducer**: los objetos no cambian; una operación devuelve un objeto nuevo.
- **Variación por datos y composición, no por subclases**: no hay una clase por tipo de entidad ni por habilidad, sino instancias configuradas.
- **Abstracciones que reducen complejidad**: ser pragmáticos y no añadir clases que hoy no aporten nada.
- **Hacer imposibles los estados imposibles** cuando el sistema de tipos lo permita.
- **Dominio puro**: sin I/O ni dependencias de infraestructura. Decide qué ocurre y sabe aplicarlo; no sabe guardar ni publicar.

## Decisiones acordadas

### 1. `Floor` es el contexto raíz

`Floor` es el estado del mundo: sus casillas y todos los crawlers.
Por ahora no hay `Dungeon` por encima: con `Floor` es suficiente.

### 2. Los hechos son `Event`, y son la fuente de verdad

Todo lo que ocurre se expresa como un `Event` del dominio: `Moved`, `Blocked`, `Hit`, `Died`...
Lo que no se deduce del estado (un fallo, una inmunidad, cada golpe de un combo, el resultado del azar) también es un evento.

Desde la decisión 11, los eventos **no son un registro al margen**: el `Floor` se deriva de ellos.
Sustituye al planteamiento anterior de `Floor.history` + `floor.record(event)`.

### 3. `Turn(floor, actor)` es el contexto de una acción

`Turn` es lo que reciben acciones, efectos, condiciones y objetivos mientras alguien actúa:
en qué mundo estamos (`floor`) y quién actúa ahora (`actor`).

El objetivo **no** forma parte del turno: lo calcula un `Target` contra el turno
(`Self`, `Adjacent(direction)`...). Devuelve **casillas** (`List<Position>`), no crawlers (decisión 17).
Es una lista porque puede haber 0, 1 o muchas; una lista vacía es el caso normal de "no hay ninguna casilla válida".

```
turn = Turn(floor, actor = #1)

Skill(Adjacent(North), Damage(5)).decide(turn)
  └─ Adjacent(North).resolve(turn)
       1. busca en turn.floor dónde está turn.actor (#1) → (4,5)
       2. la casilla al norte, (4,4), existe en el floor
       3. devuelve [(4,4)]
  └─ Damage(5).decide(turn, at = (4,4)) → allí está #7 → [Hit(#1, #7, 5)]   (y Died(#7) si se queda sin vida)
```

**`turn.decide(action): List<Event>` es la única entrada pública** para decidir una acción; el estado resultante
es `floor.apply(events)`. Es donde viven las reglas que valen para cualquier acción; luego delega en
`action.decide(turn)`, que es `internal` (por eso `Action`, `Effect` y `Event` son `sealed class` y no interfaces:
Kotlin no admite miembros `internal` en interfaces). Dentro del módulo, `Skill` y `Chain` siguen componiendo con
`decide`. El polimorfismo sigue en cada `Action`.

Reglas del turno hoy:

- El actor tiene que estar en el floor.
- La acción tiene que estar en el repertorio del actor (decisión 29).

Una acción que no cumple las reglas es un **comando inválido**: se rechaza con una excepción y no produce eventos.
No es un hecho del juego (a diferencia de `Blocked`, que sí lo es): la UI o la IA no deberían poder proponerla.

Alternativa descartada:

- **Dos entradas públicas (`action.decide(turn)` y `turn.decide(action)`)**: ambigüedad, y una se saltaría
  en silencio las reglas que se añadieran a la otra.

`Skill(target, effect)` es la acción genérica: decide el efecto para cada casilla objetivo, en orden.
`Walk(direction)` es la acción de moverse y `Chain(steps)` encadena varias acciones en el mismo turno (decisión 20).

### 4. Las entidades se referencian por `EntityId`

Con estado inmutable, una referencia a un objeto queda desactualizada en cuanto se crea un `Floor` nuevo.
Por eso todo (turnos, objetivos, eventos) referencia a las entidades por `EntityId`, y cada pieza
busca la entidad en el `Floor` que recibe. Un `EntityId` **nunca se reutiliza**: un evento antiguo debe seguir
significando lo mismo.

### 5. Un único `Crawler`; héroe y monstruo son datos

No hay clases `Hero` ni `Monster`. Todos son `Crawler`, y lo que los distingue son sus datos:

- **`faction: Faction`** (enum, por pragmatismo, igual que `Element` en el vídeo) dice quién es hostil a quién
  (`crawler.isHostileTo(other)`).
- **`health: Health(points, max)`**: value object con vida actual y máxima; `points` siempre está en `0..max`
  y a 0 está agotada. `Health.full(max)` crea una vida llena. El máximo existe ya para poder curar con tope.
- **El `Floor` no sabe quién es el jugador.** Lo sabe `Game`, que guarda su `EntityId` y lo usa para:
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
- **Moverse es un paso a la casilla vecina.** `Walk(direction)` decide `Moved(id, from, to)` si
  `floor.canEnter(to)` (la casilla existe, es transitable y está libre); si no, decide `Blocked(id, direction)`.
  `canEnter` es una consulta del floor para que la misma regla la usen la IA, los empujones o las invocaciones. Aplicar `Moved` es lo único que cambia
  una posición, así que nunca puede quedar desincronizada.

Alternativas descartadas:

- **Posición dentro del `Crawler`**: permite dos crawlers en la misma casilla, salvo que se valide a mano.
- **Crawlers dentro de cada room**: cambiar de room puede dejar al crawler en dos rooms o en ninguna.

### 7. El `Floor` solo tiene casillas; la room es un concepto del generador

`Floor.tiles: Map<Position, Tile>` es todo el terreno. No hay clase `Room` en el dominio.

- `Tile` es un `sealed interface` con `isWalkable` (decisión 30). Las paredes son casillas no transitables.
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
  - **No** es una invariante que los crawlers tengan vida: un crawler a 0 es válido a propósito (decisión 10).
    No añadir `require(health > 0)` al `init`.
- **Parámetros de diseño**: números que se ajustarán al probar el juego (número de rooms, rejilla 3×3,
  tamaño de room, tamaño del floor). **No se validan en el dominio**: viven en un dato de configuración
  (provisionalmente `FloorLayout`), que consume el generador del nivel, no el `Floor`.

El tamaño del `Floor` se deduce de sus casillas.

### 10. Morir es salir del mapa

Cuando `Damage` agota la vida de un crawler, decide `Hit` seguido de `Died`. Aplicar `Hit` deja la vida a 0
y aplicar `Died` lo quita del floor.

Entre los dos eventos existe un instante en que un crawler a 0 de vida sigue en el mapa. **Se acepta**: solo
ocurre dentro de un lote, y `Game` solo expone estados entre lotes. A cambio, la muerte es un hecho explícito
(`Died`), útil para reglas del tipo "al morir…" y para la UI.

Alternativa descartada:

- **Que `Hit` quite al crawler al llegar a 0, sin `Died`**: más compacto, pero la muerte queda implícita.

> ⚠️ **Puede cambiar: cadáveres en el mapa.** Se quiere poder dejar los cadáveres unos turnos para inspeccionarlos.
> Si se hace, "morir es salir del mapa" deja de ser cierto y hay que decidir:
> - si un cadáver es un `Crawler` a 0 de vida o una cosa distinta sobre la casilla (otro mapa del floor);
> - si bloquea el paso (`canEnter`) y si puede ser objetivo de efectos;
> - qué significa entonces `isAlive` (hoy "está en el mapa"; pasaría a depender de la vida);
> - quién lo retira tras X turnos (un evento como `CorpseDecayed`, decidido al avanzar los turnos).
"Vivo" equivale a "está en `crawlers`" (`floor.isAlive(id)`), así que no hay crawlers muertos ocupando casillas.
Un efecto sobre una casilla donde no hay nadie no decide nada (lista vacía).

### 11. Event sourcing con el patrón Decider; el dominio es puro

El dominio son tres piezas puras, sin I/O:

- **Estado inicial**: el `Floor` de partida (lo crea el generador).
- **Decidir**: `action.decide(turn): List<Event>`. Una acción no cambia el mundo: dice qué ha pasado.
  Lo mismo para `Effect.decide(turn, target): List<Event>`. `Skill`, `Target` y la composición no cambian de forma.
- **Evolucionar**: `floor.apply(event): Floor`. El estado se obtiene plegando los eventos: `events.fold(initial) { f, e -> f.apply(e) }`.

**Cada evento sabe aplicarse** (`event.applyTo(floor): Floor`), y `floor.apply(event)` solo delega en él.
Así no hay un `when` gigante sobre el tipo de evento y añadir un evento nuevo no toca nada existente (Open/Closed),
en línea con la variación por composición del vídeo. `Blocked` y otros eventos puramente informativos se aplican
sin cambiar nada.

**Encadenar dentro de una acción**: cuando una acción produce varios eventos que dependen unos de otros
(un `Skill` que golpea a varios, un combo), cada paso decide sobre el estado ya evolucionado con los eventos anteriores.
Es el mismo `fold` que antes, pero acumulando eventos además de evolucionar el floor.

**Qué no sabe el dominio**: dónde se guardan los eventos, cómo se publican a la UI, la persistencia ni la red.
Eso es la capa de aplicación (`Game` y lo que haya por encima), que llama a `decide`, añade al log y evoluciona.

**Los eventos son hechos completos**: `Hit(attacker, target, requested = 5, dealt = 3)`, no "aplica la fórmula de daño".
Aplicar un evento nunca vuelve a ejecutar reglas.

Alternativa descartada:

- **Efectos que devuelven un `Floor` y apuntan eventos al margen** (el modelo anterior): los eventos no eran la
  fuente de verdad y no se podía reconstruir el estado a partir de ellos.

### 12. El log de la partida guarda eventos, no comandos

**Decisión: la fuente de verdad es un log de eventos.** Los comandos no se usan para reconstruir el estado.

- **Comando** = intención ("#1 ataca al norte"). Reproducir comandos vuelve a ejecutar las reglas: si cambia el
  balance (`Damage(5)` → `Damage(3)`), la misma partida puede acabar en derrota donde era victoria, o incluso
  volverse inválida (un movimiento contra una pared nueva).
- **Evento** = hecho ("#7 recibió 5", "#7 murió"). Reproducir eventos da siempre el mismo historial,
  cambien o no las reglas de decisión.

Cada entrada del log es un **lote** de eventos etiquetado con el comando que lo causó (quién actuó y con qué acción).
El comando es **metadato**: sirve para mostrar qué hizo el jugador y, si algún día interesa, para volver a simular
partidas reales con reglas nuevas y comparar balance. Nunca se usa para reconstruir el estado.

Matiz: los eventos son estables frente a cambios en *decidir*, pero no frente a cambios en *aplicar* o en la forma
del propio evento. Si un evento cambia de significado o de campos, se versiona y los antiguos se traducen al formato
nuevo al leerlos (*upcasting*).

Alternativa descartada:

- **Log de comandos + semilla**: más pequeño, pero el resultado depende de la versión de las reglas.

### 13. Hay dos historiales, y no se mezclan

| | Dónde | Qué contiene | ¿Se rebobina? |
|---|---|---|---|
| **Log de la partida** | `Game` | `Played(command, events)`, `Rewound(toVersion)` | No: solo crece (*append-only*) |
| **Historia del mundo** | Derivada del log | Los `Event` del dominio de la rama activa | Sí: es la rama en la que estás |

El dominio (`Floor`, acciones, efectos) solo conoce los eventos del mundo. `Played` y `Rewound` son de la capa de
aplicación. Si una regla del dominio necesita "recordar" algo del pasado (por ejemplo, cuántas veces ha golpeado
alguien), se guarda en el estado al aplicar el evento correspondiente, no consultando el log.

### 14. Rebobinar es un evento más: `Rewound(toVersion)`; el árbol es una proyección

Inspirado en el patrón Memento (el `Floor` inmutable es la instantánea) y en el undo de Emacs:
**rebobinar no borra nada**.

- Cada entrada del log tiene una **versión** (su posición en el log), y cada versión tiene un estado resultante:
  - `Played` en la versión *n*: el estado de la versión *n − 1* evolucionado con sus eventos.
  - `Rewound(toVersion = k)` en la versión *n*: el mismo estado que la versión *k*.
- El destino es **absoluto**, no relativo ("1 atrás"). Así no existe la ambigüedad de qué hace rebobinar
  justo después de rebobinar.
- Jugar después de rebobinar crea de hecho una **bifurcación**: la rama antigua sigue en el log.
- **El árbol de estados es un read model** (CQRS): una proyección del log que la UI usa para mostrar las ramas y
  elegir a qué versión volver. Cada `Played` cuelga del nodo de la versión anterior; cada `Rewound` mueve el nodo actual.
- Un paso del log es una llamada a `play`: la acción del jugador más las respuestas de los monstruos hasta que le
  vuelve a tocar. No se rebobina a mitad del turno de un monstruo.
- **Instantáneas como caché**: reconstruir el estado de una versión plegando desde el inicio es O(n).
  La capa de aplicación puede guardar `Floor` de versiones intermedias; es una optimización, no fuente de verdad.

Alternativas descartadas:

- **Borrar el último estado**: pierde información.
- **Árbol de estados como fuente de verdad**: el log lineal contiene la misma información y además el orden en que
  ocurrió todo; el árbol se deriva de él.

### 15. Azar determinista con semilla en el estado

Hoy no hay aleatoriedad, pero cuando la haya:

- El estado del generador vive **dentro del estado inmutable** y avanza al aplicar eventos. Nunca hay un `Random` global.
- Desde la misma versión, la misma acción da siempre el mismo resultado, también después de rebobinar (sin *save-scumming*).
- El resultado de cada tirada queda en el evento (es un hecho completo, decisión 11), así que reproducir el log
  no necesita volver a tirar.

### 16. `Action`, `Target` y `Effect` son `sealed interface`

Todas sus implementaciones son `data class` u `object` conocidas: se pueden comparar (`equals`) y serializar,
lo que necesita el comando que acompaña a cada lote del log (decisión 12).
Se renuncia a pasar una lambda como objetivo o efecto, y a añadir implementaciones fuera del módulo.

Alternativa descartada:

- **`fun interface`**: abierta y cómoda en tests, pero una lambda no tiene igualdad ni se puede serializar.

### 17. `Target` resuelve casillas; el `Effect` decide qué hacer con lo que hay en ellas

`Target.resolve(turn): List<Position>` y `Effect.decide(turn, at: Position)`.

- `Adjacent(direction)` devuelve la casilla vecina **esté ocupada o no**; solo da `[]` si cae fuera del floor.
- Cada efecto mira la casilla: `Damage` busca un crawler y, si no hay, no hace nada.
- Es el punto de extensión para efectos sobre el terreno o sobre lo que haya en la casilla (romper una pared,
  poner una trampa, recoger un objeto) sin cambiar `Target` ni `Skill`.

### 18. Fuego amigo por defecto

Los objetivos no filtran por facción: `Adjacent` afecta a quien haya, aliado o enemigo.
Si hace falta filtrar, se hará por composición (por ejemplo, un `Filtered(target, condition)` con `IsHostile`),
no dentro de cada `Target`.

### 19. Varios objetivos se ordenan de forma explícita

Un `Target` que devuelva varias casillas define su orden explícitamente (por posición o por id),
nunca el orden de iteración de un mapa. Así el resultado es determinista y razonable (decisión 15).
Hoy ningún `Target` devuelve más de una casilla.

### 20. Movimiento en rejilla de 4 direcciones; las diagonales se componen

`Direction` solo tiene `North`, `South`, `East` y `West`.

`Chain(steps)` es un composite de acciones: las ejecuta en orden en el mismo turno, cada una sobre el estado que
deja la anterior, y se detiene si el actor muere a mitad. Una diagonal sería `Chain(Walk(North), Walk(East))`.

Pendiente cuando se quieran diagonales: hoy, si el primer paso se bloquea, el segundo se intenta igualmente
(acaba en un movimiento recto). Si una diagonal debe ser "todo o nada", será un decorador sobre `Chain`
que descarta los eventos si alguno es `Blocked`.

### 21. `Hit` guarda el daño pedido y el real

`Hit(attacker, target, requested, dealt)`: `requested` es el daño del golpe y `dealt` la vida que se ha perdido
de verdad, que es menor cuando el golpe sobrepasa la vida que quedaba. Las estadísticas y la UI no tienen que deducir nada.

### 22. `Damage` siempre hace daño

El valor de un `Damage` tiene que ser mayor que 0. Un ataque que no quita vida no es un daño, sino otra cosa
(envenenar, empujar...), y será su propio efecto. Cuando haya inmunidades, serán un evento propio (`Immune`),
no un daño de 0.

- Con un `Fixed`, se valida al construir el `Damage`.
- Con un valor calculado, se valida al evaluarlo, siempre antes de mirar la casilla. Un valor no positivo es un
  error de configuración, no un caso de juego.

### 23. Los números son `Amount`, componibles (el `INumber` del vídeo)

`Amount.evaluate(turn): Int` es un `sealed interface` (decisión 16). Hoy existen:

- `Fixed(value)`: un valor fijo. `Damage(5)` es una forma corta de `Damage(Fixed(5))`.
- `Sum(parts)`: la suma de varios.
- `Times(amount, factor)`: un valor multiplicado por un entero.

Se llama `Amount` y no `Number` para no tapar `kotlin.Number`. Los valores que dependan del actor, del objetivo
o del azar se añadirán como nuevas implementaciones. Si alguno necesita la casilla objetivo, `evaluate` recibirá
también la posición. El resultado ya calculado siempre queda en el evento (decisión 11).

### 24. El floor solo cambia a través del dominio

- `replace`, `remove` y `relocate` son `internal`: son las primitivas que usan los eventos al aplicarse.
  Desde fuera del módulo el floor solo cambia con `floor.apply(event)`, que es como se reproduce un log.
- `Floor` sigue siendo `data class` por la igualdad estructural, útil en los tests, pero su constructor es
  `internal` con `@ConsistentCopyVisibility`, así que `copy` también es `internal`. Desde fuera se crea con
  `Floor(tiles, crawlers)`, que es una fábrica (`companion operator fun invoke`) con la misma sintaxis.
- Las invariantes del `init` se ejecutan siempre, también en cada `copy` interno.

Alternativa descartada:

- **`class` normal con `equals` y `hashCode` a mano**: más código para cerrar lo mismo.

### 25. Sin índice por id, por ahora

`positionOf(id)` y `crawler(id)` recorren los crawlers (O(n)). Con pocos crawlers no importa. Si llega a notarse,
se añade un índice `id → posición` **derivado** al construir el floor: al ser inmutable, no puede desincronizarse.

### 26. El terreno también puede cambiar, con eventos

`tiles` no es estático para siempre. Abrir una puerta o romper una pared será un evento (`DoorOpened`, `WallBroken`)
cuyo `applyTo` sustituye la casilla, igual que cualquier otro cambio de estado.

### 27. `Health` no acepta cantidades negativas

`health - n` y `health + n` exigen `n >= 0`. `minus` no baja de 0 y `plus` (curar) no pasa del máximo.
Así `Health` no depende de que quien la use valide antes.

### 28. Hostilidad como datos componibles (diseño, sin implementar)

Hoy `isHostileTo` es `faction != other.faction`, que vale con dos facciones. Con tres o más (neutrales,
facciones rivales de monstruos...), "distinta facción = enemigo" deja de servir. Entonces la hostilidad será una
relación **definida con datos y componible**, igual que `Amount` (decisión 23): un `sealed interface` de reglas
(`DifferentFaction`, una tabla de parejas hostiles, `Not`, `Any`...) que evalúa si un crawler es hostil a otro.
Con eso se puede montar el árbol de quién es enemigo de quién sin código nuevo por cada facción.
Se implementa cuando aparezca la tercera facción.

### 29. El crawler conoce su repertorio de acciones

`Crawler.repertoire` (un `Repertoire` de `Ability`, decisión 32) es lo que ese crawler puede hacer. Sigue sin decidir nada (es un dato), pero la IA
y la UI saben qué opciones tiene. Permite enemigos sin movimiento (un cactus viviente que solo ataca a lo que tiene
al lado) o sin ataque (un gusano inofensivo que solo te sigue).

`turn.decide` rechaza cualquier acción que no esté en el repertorio del actor (decisión 3). Se compara por igualdad
estructural (las acciones son data classes): el repertorio contiene las acciones concretas, ya configuradas.

### 30. `Tile` es un `sealed interface`; la puerta puede estar cerrada con llave

- `Tile.Ground` y `Tile.Wall` son `data object`.
- `Tile.Door(locked)` es una `data class`: se cruza andando si `locked = false`; cerrada con llave, no es transitable.
- Las casillas que necesiten datos propios (puertas con una llave concreta, trampas...) serán más data classes.
- Abrir una puerta será un evento (decisión 26). Las llaves están por diseñar.

Alternativa descartada:

- **Seguir con un enum** (`DoorOpen`, `DoorLocked`...): explota en cuanto una casilla necesita datos.

### 31. `Position.step(direction)`; la `y` crece hacia el sur

- `position.step(direction): Position?` hace la aritmética del vecino y devuelve `null` si la coordenada saldría
  negativa. `floor.neighborOf` solo añade "y existe en este floor". La cuenta vive en `Position` y la existencia en `Floor`.
- **Sistema de coordenadas**: como en la pantalla, la `x` crece hacia el este y la `y` **hacia el sur**
  (`North` es `dy = -1`). La UI no debe invertirlo.

### 32. El repertorio es un `Repertoire` de `Ability` etiquetadas

Problema: con `actions: List<Action>` hay que recorrer la lista para cualquier pregunta, y no se sabe qué acción
es de ataque, cuál de movimiento o cuál de una funcionalidad futura. No es un problema de recorrido (un iterador
propio no lo resuelve), sino de que la lista es anónima y las acciones no dicen qué son.

**`Ability(name, tags, action)`: una acción con datos sobre ella**, como el `Move` del vídeo, que además de
comportamiento lleva `Name` y `Element`.

- `name`: cómo se llama ("Mordisco", "Embestida"). Lo necesita la UI y hace legible el log.
- `tags: Set<Tag>`: qué es. **Una habilidad puede tener varias etiquetas** (híbridas): una embestida es
  `{Movement, Attack}`. `Tag` es un enum por pragmatismo, como `Faction`: hoy `Attack` y `Movement`; se añaden
  valores cuando aparezca una funcionalidad nueva. Una habilidad tiene al menos una etiqueta.
- `action`: la `Action` concreta que se decide al usarla.

**`Repertoire(abilities)`: colección de primera clase** (*First-Class Collection*). `Crawler.repertoire`
sustituye a `Crawler.actions`. Envuelve la lista y responde preguntas del dominio, para que nadie la recorra a mano:

- `withTag(tag)`, y atajos `attacks` y `movements`: las habilidades que tienen esa etiqueta (una híbrida sale en las dos).
- `named(name)`: una habilidad por nombre.
- `contains(action)`: lo que usa la regla del repertorio de `turn.decide` (decisión 29).
- Invariante: los nombres no se repiten dentro de un repertorio.
- `Repertoire.empty` para los crawlers que no hacen nada.

Las etiquetas son **datos explícitos**, no una clasificación derivada de la estructura de la acción.

Alternativas descartadas:

- **Derivar la categoría de la acción** ("es un ataque si contiene un `Damage`", con un visitor sobre `Skill` y
  `Chain`): sin datos duplicados, pero ambiguo (¿un `Skill(Self, Damage)` es un ataque?, ¿un `Chain(Walk, Skill)`
  es movimiento o ataque?) y la clasificación queda escondida en código.
- **Un `kind` único**: no admite habilidades híbridas.
- **`Map<Tag, List<Action>>`**: obliga a repetir las híbridas en varias entradas y pierde el nombre.
- **Un iterador propio**: resuelve cómo se recorre, no qué es cada acción.

Fuera de alcance por ahora (decidido): **capacidades parametrizadas**. Cada `Ability` sigue guardando una acción
concreta (`Walk(North)` y `Walk(East)` son dos habilidades). Que una habilidad genere las acciones posibles en el
turno (`ability.options(turn)`, y `repertoire.options(turn)` para la IA y la UI) se decide cuando llegue la IA.

### 33. El front habla con una capa de aplicación (`GameSession`), nunca con el dominio

> Implementado como primera versión para tener algo visual. Revisable: es la propuesta de Claude, no una decisión cerrada.

La UI web (React, `app/webApp`) no puede ni debe usar el dominio directamente: las value classes y las
`sealed class` no se exportan a JS, y la UI no debe decidir reglas. Entre medias hay una **capa de aplicación** en
`app/sharedLogic` (paquete `cenital`), que depende de `:game`:

- **`GameSession`** (`@JsExport`): servicio de aplicación. Es lo único mutable: guarda el `Game` (inmutable) en curso.
  Recibe **comandos** y devuelve siempre un `GameView`:
  - `play(ability)`: juega una habilidad del repertorio del jugador **por nombre** (`repertoire.named`).
  - `towards(direction)`: el caso de uso de las flechas. Si hay un enemigo en la casilla vecina y el jugador tiene un
    ataque en esa dirección, ataca; si no, usa el movimiento en esa dirección. Es una regla de **interacción**
    (cómo se traduce una tecla en una habilidad), no del dominio.
  - `rewind(version)`, `undo()` (rebobinar al padre del nodo actual) y `restart()`.
  - Si el dominio rechaza un comando (excepción de `turn.decide` o de `Game`), la partida no cambia y el motivo
    va en `GameView.error`.
- **`GameView`** y compañía (`TileView`, `CrawlerView`, `AbilityView`, `LogLineView`, `TreeNodeView`): read model
  plano y exportable (`Int`, `String`, `Array`). Es una proyección del `Game`: el tablero, el log en texto y el árbol
  de estados (decisión 14) aplanado en orden de recorrido.
- **`Persona(name, kind)`**: cómo se presenta cada crawler (nombre y sprite). No es del dominio, que no tiene nombres:
  lo aporta el **escenario**.
- **`DemoScenario`**: un nivel escrito a mano en ASCII mientras no exista el generador (propuesta en la decisión 35).

La dirección de una habilidad (para colocar los botones y para `towards`) la deduce la capa de aplicación de la
acción (`Walk(d)` o `Skill(Adjacent(d), _)`). Si aparecen habilidades sin dirección única, la UI las lista aparte.

```mermaid
flowchart LR
    UI["React (app/webApp)"] -- "comandos: play, towards, rewind, undo, restart" --> S["GameSession (app/sharedLogic)"]
    S -- "GameView (read model plano)" --> UI
    S -- "game.play(action) / game.rewind(v)" --> G["Game (log de eventos)"]
    G -- "Turn.decide" --> D["Dominio (:game)"]
    SC["DemoScenario + Persona"] --> S
```

```mermaid
sequenceDiagram
    participant UI as React
    participant S as GameSession
    participant G as Game
    participant T as Turn
    UI->>S: towards("East")
    S->>S: ¿enemigo al este y ataque al este? → «Tajo este», si no «Paso este»
    S->>G: play(ability.action)
    G->>T: decide(action)
    T-->>G: eventos
    G-->>S: nuevo Game (log + Played)
    S-->>UI: GameView
```

Limitaciones conocidas de esta primera versión:

- Los monstruos no actúan: `Game.play` solo juega el turno del jugador (propuesta en la decisión 34).
- La victoria (`isWon`: no quedan monstruos) la calcula la vista; no es una regla del dominio.
- El nombre de la habilidad en el log se busca por igualdad de acción en el repertorio inicial del jugador
  (ver "Qué habilidad se usó, en el log" en pendientes).

### 34. Turnos de los monstruos: ronda fija y un `Brain` que elige la acción (propuesta, sin implementar)

> **Propuesta de Claude, pendiente de que se decida.** Cierra, si se acepta, "Orden de los turnos" (opción A) e
> "IA de los monstruos" de la lista de pendientes. Nada de esto está en el código todavía.

Hoy `Game.play` ejecuta solo `Turn(current, player).decide(action)`. El resto ya sirve para cualquier crawler:
`Turn(floor, actor).decide(action)` comprueba que el actor está en el floor y que la acción está en su repertorio,
sea quien sea. Lo que falta es **quién elige la acción** de los demás y **en qué orden** actúan.

#### Orden de turnos: ronda fija (opción A)

Una llamada a `play` es una **ronda** (decisión 14: "la acción del jugador más las respuestas de los monstruos hasta
que le vuelve a tocar"):

1. Actúa el jugador con la acción que ha elegido.
2. Después actúa cada **otro crawler vivo al empezar la ronda**, en orden de `EntityId` ascendente. El orden por id
   es determinista y no depende de dónde esté cada uno (el orden de un `Map<Position, _>` no es una regla del juego).
3. Cada actor decide sobre el floor que han dejado los anteriores (como `inSequence`, decisión 11).
4. Si un crawler ha muerto antes de que le toque, se salta.
5. Si el jugador muere, la ronda se corta: no tiene sentido seguir y la partida ha terminado.

Las opciones B (velocidad o energía) y C (`TurnOrder` inyectado) se dejan para cuando haya algo que lo pida:
pasar de A a C es extraer este bucle a una estrategia, sin cambiar el resto.

#### Quién elige: `Brain`

```kotlin
/** Elige la acción de un crawler que no controla el jugador. null = no hace nada este turno. */
fun interface Brain {
    fun choose(turn: Turn): Action?
}
```

- **El `Crawler` sigue sin decidir nada** (decisión 5): el cerebro no está en el crawler, lo tiene `Game`.
  `Game` ya sabe quién es el jugador; para cualquier otro id, pregunta al `Brain`.
- **Un solo `Brain` para todos los monstruos**, inyectado en `Game` (`Game(initial, player, brain)`). La variedad
  sale de los **datos**: un cactus no anda porque su repertorio no tiene movimientos, no porque tenga otra IA
  (principio de variación por datos). Si algún día hace falta un comportamiento distinto por crawler, se pasa a
  `brains: Map<EntityId, Brain>` con uno por defecto.
- **Puro y determinista**: solo lee el `Turn`. Cuando haya azar, lo sacará de la semilla del estado (decisión 15).
- **No rompe el replay**: el log guarda eventos, no comandos (decisión 12). Cargar una partida no vuelve a preguntar
  al `Brain`, así que cambiar la IA no cambia partidas ya jugadas.
- **Lo que elige pasa por `turn.decide`** como cualquier comando: una acción fuera del repertorio es un bug de la IA
  y se rechaza igual que si la propusiera la UI.

#### Primera IA: `Chaser` ("si puedo atacar, ataco; si no, me acerco")

La IA no deduce la dirección de cada habilidad: **prueba** cada habilidad con `turn.decide(ability.action)`, que es
puro, y mira los eventos que saldrían. Así funciona con cualquier acción (incluidas `Chain` y las que vengan) sin
saber cómo está hecha por dentro.

1. **Atacar**: de `repertoire.attacks`, en orden, la primera cuyos eventos tengan algún `Hit` a un crawler hostil y
   ninguno a un aliado (hay fuego amigo, decisión 18).
2. **Acercarse**: si no puede atacar, elige el objetivo: el hostil más cercano (distancia Manhattan, empate por id
   menor). De `repertoire.movements`, la que deja al actor más cerca de ese objetivo, siempre que lo acerque de
   verdad (un `Blocked` no acerca). Empate: la primera del repertorio.
3. **Si no puede hacer ninguna de las dos**, devuelve `null` y no hace nada (el cactus sin nadie al lado).

```mermaid
flowchart TD
    A["Chaser.choose(turn)"] --> B{"¿algún ataque da Hit<br/>a un hostil y a ningún aliado?"}
    B -- sí --> C["ese ataque"]
    B -- no --> D{"¿hay algún hostil en el floor?"}
    D -- no --> N["null: no hace nada"]
    D -- sí --> E["objetivo = hostil más cercano<br/>(Manhattan, empate por id)"]
    E --> F{"¿algún movimiento acaba<br/>más cerca del objetivo?"}
    F -- sí --> G["el que más acerca<br/>(empate: orden del repertorio)"]
    F -- no --> N
```

Limitaciones conocidas, aceptadas para una primera versión:

- **Sin búsqueda de caminos**: con distancia Manhattan, un monstruo con un muro delante se queda atascado.
  Cuando moleste, se sustituye el paso 2 por un BFS sobre `canEnter`, sin cambiar la interfaz `Brain`.
- **Sin visión ni activación**: todos los monstruos persiguen desde el primer turno, aunque estén en otra parte del
  nivel. Cuándo "despierta" un monstruo (radio, línea de visión, entrar en su room, decisión 7) queda pendiente.
- **No hacer nada no queda en el log**: si `choose` devuelve `null`, no hay entrada. Si la UI quiere mostrar
  "el cactus espera", haría falta un evento informativo (como `Blocked`) o una entrada sin eventos.

Cuando lleguen las capacidades parametrizadas (decisión 32), el `Chaser` dejará de recorrer `attacks` y `movements`
y recorrerá `repertoire.options(turn)`: misma idea, más opciones.

#### El log: `Played` pasa a guardar la ronda entera

Hoy `Played(actor, action, events)` es una jugada de un solo actor. Con rondas, una entrada del log (una versión)
sigue siendo una llamada a `play`, pero dentro hay varias jugadas:

```kotlin
data class Played(val moves: List<Move>) : LogEntry {
    init { require(moves.isNotEmpty()) { "A round starts with the player's move" } }
    val events: List<Event> get() = moves.flatMap { it.events }
}

/** La jugada de un actor dentro de una ronda. El actor y la acción son metadatos; los eventos, la verdad. */
data class Move(val actor: EntityId, val action: Action, val events: List<Event>)
```

- La primera `Move` es siempre la del jugador.
- `history()`, `tree()` y `replay` no cambian de idea: siguen usando `played.events` (ahora la concatenación de la
  ronda). Una versión sigue siendo un nodo del árbol y no se rebobina a mitad de ronda (decisión 14).
- Los eventos siguen siendo la fuente de verdad y el actor y la acción, solo etiquetas (decisión 13).

```mermaid
sequenceDiagram
    participant S as GameSession
    participant G as Game
    participant T as Turn
    participant B as Brain
    S->>G: play(action del jugador)
    G->>T: Turn(floor, jugador).decide(action)
    T-->>G: eventos → floor'
    loop cada otro crawler vivo al empezar la ronda, por id
        alt sigue vivo y el jugador también
            G->>B: choose(Turn(floor', id))
            B-->>G: action o null
            G->>T: Turn(floor', id).decide(action)
            T-->>G: eventos → floor''
        end
    end
    G-->>S: Game + Played([Move del jugador, Move del limo, ...])
```

#### Cambios en la capa de aplicación (`GameSession`)

- **Log**: una línea por `Move`, no por `Played` ("Heroína: Tajo este", "Limo: Mordisco oeste"...).
- **Nombre de la habilidad**: hoy se busca en el repertorio del jugador. Pasa a buscarse en el repertorio inicial del
  **actor** de cada `Move` (sigue pendiente guardarlo en el log, ver pendientes).
- **`wasHit`**: los golpes de toda la ronda, así también parpadea la heroína cuando la muerden.
- **Árbol**: la etiqueta de un nodo es la acción del jugador (la primera `Move`).
- `towards` y `play` no cambian: siguen eligiendo solo la acción del jugador. El resto de la ronda la hace `Game`.

#### Pruebas que valdría la pena tener

- Ronda: tras `play`, cada monstruo vivo ha actuado una vez y en orden de id.
- Un monstruo que muere durante la acción del jugador no actúa.
- Si un monstruo mata al jugador, los siguientes no actúan y `isOver()` es cierto.
- `Chaser`: ataca si tiene un hostil al lado; no ataca si solo daría a un aliado; se acerca si no; el cactus sin nadie
  al lado devuelve `null`.
- `replay` de un log con rondas da el mismo estado sin llamar al `Brain` (por ejemplo, con un `Brain` que falla).

Alternativas descartadas:

- **IA dentro del `Crawler`** (`crawler.decide(...)`): contradice la decisión 5 y mezcla datos con comportamiento.
- **Que la UI o `GameSession` muevan a los monstruos** (llamando a `play` por cada uno): la regla de turnos se iría
  fuera del dominio, y cada monstruo crearía una versión propia, que se podría rebobinar a mitad de ronda
  (lo descarta la decisión 14).
- **Una entrada del log por actor**: el mismo problema; la versión dejaría de ser "un turno del jugador".
- **Deducir la dirección de cada habilidad** (como hace hoy `GameSession` para las flechas): solo funciona con
  `Walk` y `Skill(Adjacent)`. Probar la acción con `turn.decide` sirve para cualquiera.

### 35. Preparar la partida: mapa y ajustes configurables, o todo generado desde una semilla (propuesta, sin implementar)

> **Propuesta de Claude, pendiente de que se decida.** Si se acepta, cierra la primera versión de
> "Generación del nivel" de la lista de pendientes. Nada de esto está en el código todavía.
>
> Supuestos que hay que confirmar (la petición no los concretaba):
> - **"Ajustes iniciales"**: la vida de la heroína y, por cada tipo de monstruo, cuántos hay y con cuánta vida.
>   Los repertorios no se configuran (se eligen por tipo de crawler, como hoy).
> - **"Mapa configurable"**: se edita como texto ASCII con la leyenda que ya usa `DemoScenario`.
> - **"Todo random"**: la semilla decide el mapa, dónde aparece cada crawler y cuántos monstruos hay dentro de
>   unos rangos. La vida sigue siendo un ajuste (no se sortea).

Hoy `GameSession` arranca siempre con `DemoScenario.create()`: un nivel fijo escrito a mano. La página `/game` pasa a
tener **dos fases**: primero se prepara la partida y después se juega.

```mermaid
stateDiagram-v2
    [*] --> Preparando
    Preparando --> Preparando: editar mapa o ajustes / cambiar semilla → vista previa
    Preparando --> Jugando: Empezar (el mapa es válido)
    Jugando --> Jugando: jugar / rebobinar / reiniciar (mismo mapa)
    Jugando --> Preparando: Nueva partida
```

#### Dos formas de preparar el mapa, y una sola forma de empezar

- **A mano**: un editor de texto con el mapa en ASCII (`#` muro, `.` suelo, `+` puerta, `L` puerta cerrada con llave,
  `@` heroína, `s` limo, `c` cactus) y una vista previa que se actualiza al escribir.
- **Aleatorio**: un campo **semilla** y los parámetros del generador. "Generar" crea el mapa; con la misma semilla
  y los mismos parámetros sale siempre el mismo mapa. Si la semilla se deja vacía, la página elige una y **la
  muestra**, para poder repetir o compartir ese mapa.
- **Lo generado se puede retocar**: el generador escribe su resultado en el mismo editor ASCII. Así solo hay una forma
  de empezar (un mapa ASCII y unos ajustes) y se puede, por ejemplo, generar con una semilla y quitar un monstruo a mano.
  Si se edita, la semilla se muestra como "semilla 1234 (modificado)": ya no basta para reproducir el mapa.

```mermaid
flowchart LR
    subgraph Página de preparación
        M["Editor ASCII"]
        S["Semilla + parámetros"]
        A["Ajustes: vida de la heroína,<br/>vida por tipo de monstruo"]
    end
    S -- "Generar" --> G["LevelGenerator<br/>(puro, determinista)"]
    G -- "mapa ASCII" --> M
    M --> P["ScenarioParser"]
    A --> P
    P -- "errores (línea, columna)" --> M
    P -- "Scenario(floor, player, personas)" --> GA["Game(initial = floor, player)"]
```

#### Piezas nuevas

- **`Bestiary`** (capa de aplicación, `cenital`): por cada carácter, la plantilla de un tipo de crawler: `Persona`
  (nombre y sprite), facción, repertorio y vida por defecto. Sale de lo que hoy está repartido en `DemoScenario`
  (`hero`, `slime`, `cactus`). Añadir un monstruo es añadir una entrada, no código (variación por datos).
- **`ScenarioParser`** (capa de aplicación): `parse(map: String, settings: Settings): Result` con un `Scenario` o una
  lista de errores con línea y columna. Es lo que hoy hace `DemoScenario.create()`, pero con mapa y ajustes de entrada.
  Errores que detecta:
  - un carácter que no está en la leyenda;
  - ninguna `@` o más de una;
  - un mapa vacío.

  Las reglas que ya son invariantes del dominio (crawler sobre casilla transitable, ids únicos) las sigue validando
  el `Floor` (decisión 9). El parser no las repite, solo traduce el error a línea y columna.
  Las filas de distinto largo se rellenan con muro: no es un error.
- **`Settings`**: `playerHealth` y, por tipo de monstruo, su vida. En modo aleatorio también cuántos de cada tipo.
- **`LevelGenerator`** (paquete `generation` de `:game`, fuera del dominio): `generate(layout: FloorLayout, seed: Long):
  String`. Devuelve el mapa ASCII con los crawlers colocados. Es el consumidor de `FloorLayout` que ya preveían las
  decisiones 7 y 9. Depende del dominio solo para usar sus nombres (`Position`, `Direction`); el dominio no sabe que existe.
- **`FloorLayout`** deja de estar vacío: `roomsX`, `roomsY`, `roomSize`, `extraDoors` (probabilidad de abrir
  puertas que no hacen falta para conectar), `lockedDoors` y, por tipo de monstruo, un rango de cuántos hay
  (`slimes = 1..3`, `cacti = 0..2`). Son parámetros de diseño: no los valida el dominio (decisión 9).

#### Primer algoritmo del generador

Es el de la decisión 7, la rejilla de rooms:

1. Rejilla de `roomsX × roomsY` rooms de `roomSize × roomSize`, separadas por un muro compartido.
2. **Conectar todas las rooms**: un árbol de expansión aleatorio (DFS desde una room al azar). Cada arista del árbol
   es una puerta abierta en un punto al azar del muro compartido. Así, **todo el nivel es alcanzable**.
3. **Puertas extra**: cada par de rooms vecinas que no quedó conectado recibe una puerta con probabilidad `extraDoors`.
   Solo estas puertas extra pueden salir **cerradas con llave** (`lockedDoors`). Como las llaves no existen todavía
   (decisión 30), una puerta cerrada en el árbol podría dejar rooms inalcanzables.
4. **Heroína**: en una casilla al azar de una room al azar.
5. **Monstruos**: el número de cada tipo, sorteado dentro de su rango, en casillas libres al azar de las **otras**
   rooms, para que la partida no empiece con un monstruo pegado.

Todo el azar sale de un único `Random(seed)` local a `generate`, recorrido en un orden fijo. Si el `FloorLayout`
pide más monstruos de los que caben, el generador coloca los que puede y lo avisa (no es un error del dominio).

#### La semilla

- **Una semilla de texto**: en la UI es un `String`. Si es un número, se usa tal cual; si no ("patata"), se convierte
  a `Long` con un hash estable (no `String.hashCode`, que no está garantizado entre plataformas). Además, `Long` no se
  exporta bien a JS, así que la frontera con la UI usa `String` de todas formas.
- **Misma semilla + mismos parámetros + misma versión del generador = mismo mapa.** Si el algoritmo cambia, la misma
  semilla dará otro mapa. Es aceptable: **las partidas guardadas no dependen de la semilla**, porque `Game` guarda el
  `Floor` inicial (`Game.initial`) y el log de eventos (decisión 12), no cómo se generó.
- **Relación con el azar de la partida (decisión 15)**: cuando haya azar en el juego, su semilla inicial se puede
  derivar de esta misma (`Random(seed)` → primera tirada para el estado del floor). Así una semilla describe la
  partida entera. Hasta entonces, la semilla solo afecta a la generación.
- **Compartir**: la página pone la semilla y los parámetros en la URL (`/game?seed=patata&rooms=3x3`). Abrir el
  enlace lleva a la preparación con ese mapa ya generado.

#### Cambios en la capa de aplicación (`GameSession`)

Siguen siendo tipos planos y exportables (decisión 33):

- **`SetupForm`** (`@JsExport`): lo que edita la página: `mode` (`"manual"` o `"random"`), `seed: String`, `map: String`,
  `playerHealth: Int`, y por tipo de monstruo `MonsterSettingView(char, name, health, min, max)`, más los parámetros
  del `FloorLayout`.
- **Comandos nuevos**:
  - `defaultSetup(): SetupForm`: el formulario inicial (el mapa del `DemoScenario` actual, para no perderlo).
  - `generate(form): SetupForm`: rellena `map` (y `seed`, si estaba vacía) con el generador.
  - `preview(form): SetupPreview`: tablero (`TileView`/`CrawlerView`, los mismos que en la partida) y errores con
    línea y columna. Sirve para la vista previa en vivo.
  - `start(form): GameView`: crea el `Game` con el `Scenario` del parser. Si hay errores, no empieza y los devuelve.
- `restart()` vuelve a empezar **con el mismo setup** (mismo mapa). "Nueva partida" vuelve a la preparación con el
  último formulario, para retocarlo.
- `DemoScenario` deja de ser la fuente del nivel: queda como el mapa por defecto de `defaultSetup()`.

```mermaid
sequenceDiagram
    participant UI as React (preparación)
    participant S as GameSession
    participant LG as LevelGenerator
    participant P as ScenarioParser
    UI->>S: defaultSetup()
    S-->>UI: SetupForm (mapa demo)
    UI->>S: generate(form con seed "patata")
    S->>LG: generate(layout, hash("patata"))
    LG-->>S: mapa ASCII
    S-->>UI: SetupForm (map relleno)
    UI->>S: preview(form)
    S->>P: parse(map, settings)
    P-->>S: Scenario o errores
    S-->>UI: SetupPreview (tablero + errores)
    UI->>S: start(form)
    S-->>UI: GameView (a jugar)
```

#### Fuera de alcance (por ahora)

- Configurar el repertorio de cada crawler desde la página.
- Editar el mapa pintando con el ratón: el ASCII es suficiente para empezar y la vista previa ayuda.
- Guardar setups (`localStorage`) más allá de la URL.
- Generadores con otras formas (cuevas, rooms de tamaño variable): `LevelGenerator` puede ser una interfaz cuando
  haya un segundo algoritmo.

#### Pruebas que valdría la pena tener

- Generador: la misma semilla y el mismo layout dan el mismo mapa; semillas distintas, normalmente mapas distintos.
- Generador: desde la heroína se llega a todas las rooms sin cruzar puertas cerradas (BFS sobre `canEnter`).
- Generador: ningún monstruo empieza en la room de la heroína; el número de cada tipo está en su rango.
- Parser: errores con línea y columna correctas (carácter desconocido, sin `@`, dos `@`).
- Parser: el mapa del `DemoScenario` da el mismo `Floor` que hoy.
- `GameSession.start` con errores no cambia la partida en curso.
- `restart()` vuelve al mismo mapa del último `start`.

Alternativas descartadas:

- **Que el generador devuelva directamente un `Floor`**: más corto, pero entonces lo generado no se podría retocar
  y habría dos caminos para empezar una partida. El ASCII es el formato de intercambio entre los dos modos.
- **Generar dentro del dominio** (`Floor.random(seed)`): las rooms y los parámetros de diseño son del generador,
  no del dominio (decisiones 7 y 9).
- **Un `Random` global o sin semilla**: no se podría repetir ni compartir un mapa (va contra la decisión 15).
- **Guardar la semilla en lugar del `Floor` inicial**: haría que las partidas guardadas dependieran de la versión del
  generador (el mismo problema que guardar comandos, decisión 12).

## Diagrama actual

```mermaid
classDiagram
    class Game {
        <<capa de aplicación>>
        +initial: Floor
        +log: List~LogEntry~
        +player: EntityId
        +version: Int
        +current: Floor
        -states: List~Floor~
        +play(action: Action) Game
        +rewind(toVersion: Int) Game
        +stateAt(version: Int) Floor
        +history() List~Event~
        +tree() StateTree
        +isOver() Boolean
        +replay(initial, player, log)$ Game
    }
    class LogEntry {
        <<sealed>>
    }
    class Played {
        +actor: EntityId
        +action: Action
        +events: List~Event~
    }
    class Rewound {
        +toVersion: Int
    }
    class StateTree {
        <<read model>>
        +parentOf: Map~Int, Int~
        +current: Int
        +children(node: Int) List~Int~
        +pathToRoot(node: Int) List~Int~
    }
    class Floor {
        <<immutable>>
        +tiles: Map~Position, Tile~
        +crawlers: Map~Position, Crawler~
        +apply(event: Event) Floor
        +apply(events: List~Event~) Floor
        +contains(position: Position) Boolean
        +tileAt(position: Position) Tile?
        +neighborOf(position: Position, direction: Direction) Position?
        +crawlerAt(position: Position) Crawler?
        +positionOf(id: EntityId) Position?
        +crawler(id: EntityId) Crawler?
        +isAlive(id: EntityId) Boolean
        +canEnter(position: Position) Boolean
        ~replace(crawler: Crawler) Floor
        ~remove(id: EntityId) Floor
        ~relocate(id: EntityId, from: Position, to: Position) Floor
    }
    class Tile {
        <<sealed>>
        +isWalkable: Boolean
    }
    class Ground
    class Wall
    class Door {
        +locked: Boolean
    }
    class Position {
        <<value object>>
        +x: Int
        +y: Int
        +step(direction: Direction) Position?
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
    }
    class Crawler {
        <<immutable>>
        +id: EntityId
        +faction: Faction
        +health: Health
        +repertoire: Repertoire
        +damaged(amount: Int) Crawler
        +isHostileTo(other: Crawler) Boolean
    }
    class Health {
        <<value object>>
        +points: Int
        +max: Int
        +isDepleted: Boolean
    }
    class Repertoire {
        <<first-class collection>>
        +abilities: List~Ability~
        +withTag(tag: Tag) List~Ability~
        +attacks: List~Ability~
        +movements: List~Ability~
        +named(name: String) Ability?
        +contains(action: Action) Boolean
    }
    class Ability {
        <<immutable>>
        +name: String
        +tags: Set~Tag~
        +action: Action
    }
    class Tag {
        <<enumeration>>
        Attack
        Movement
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
        +decide(action: Action) List~Event~
    }
    class Action {
        <<sealed class>>
        ~decide(turn: Turn) List~Event~
    }
    class Skill {
        +target: Target
        +effect: Effect
    }
    class Walk {
        +direction: Direction
    }
    class Chain {
        +steps: List~Action~
    }
    class Target {
        <<sealed>>
        +resolve(turn: Turn) List~Position~
    }
    class Self
    class Adjacent {
        +direction: Direction
    }
    class Effect {
        <<sealed class>>
        ~decide(turn: Turn, at: Position) List~Event~
    }
    class Damage {
        +amount: Amount
    }
    class Amount {
        <<sealed>>
        +evaluate(turn: Turn) Int
    }
    class Fixed {
        +value: Int
    }
    class Sum {
        +parts: List~Amount~
    }
    class Times {
        +amount: Amount
        +factor: Int
    }
    class Event {
        <<sealed class>>
        ~applyTo(floor: Floor) Floor
    }
    class Moved
    class Blocked
    class Hit
    class Died

    Game "1" *-- "*" LogEntry
    LogEntry <|-- Played
    LogEntry <|-- Rewound
    Played "1" *-- "*" Event
    Game ..> StateTree : proyecta
    Game ..> Floor : deriva del log
    Floor "1" *-- "*" Tile : indexed by Position
    Floor "1" *-- "*" Crawler : indexed by Position
    FloorLayout ..> Floor : configura la generación
    Crawler --> Faction
    Crawler --> Health
    Crawler --> Repertoire
    Repertoire "1" *-- "*" Ability
    Ability --> "*" Tag
    Ability --> Action
    Tile <|.. Ground
    Tile <|.. Wall
    Tile <|.. Door
    Turn --> Floor
    Action <|.. Skill
    Action <|.. Walk
    Action <|.. Chain
    Chain --> "*" Action
    Skill --> Target
    Skill --> Effect
    Target <|.. Self
    Target <|.. Adjacent
    Effect <|.. Damage
    Damage --> Amount
    Amount <|.. Fixed
    Amount <|.. Sum
    Amount <|.. Times
    Sum --> "*" Amount
    Times --> Amount
    Event <|-- Moved
    Event <|-- Blocked
    Event <|-- Hit
    Event <|-- Died
    Action ..> Event : decide
    Effect ..> Event : decide
    Event ..> Floor : se aplica a
```

## Pendiente de decidir

- **Tipo de `EntityId`: `Int` o `kotlin.uuid.Uuid`.** `Uuid` es estable y multiplataforma en Kotlin 2.5.
  - `Int` con un contador en el estado (por ejemplo, `nextId` que avanza con un evento `Spawned`): simple,
    determinista y legible en tests y logs (`#7`). Único dentro de una partida.
  - `Uuid`: único en cualquier partida, servidor o fusión de logs, sin contador. Para no romper el determinismo
    no puede usar `Uuid.random()` dentro de `decide`: o se deriva de la semilla
    (`Uuid.fromLongs(random.nextLong(), random.nextLong())`, comprobado que es repetible) o se genera fuera y
    queda en el evento `Spawned`. Es menos legible en tests y obliga a fijar ids en ellos.
  - Como `EntityId` es una value class, cambiar de uno a otro solo afecta a quien crea ids... hasta que haya
    partidas guardadas: entonces el formato de los eventos ya depende de él.
- **Origen del daño (`Hit.attacker`)**: da por hecho que siempre ataca un crawler. Las trampas, los venenos al final
  del turno o el entorno no tienen atacante. Probablemente pase a ser una fuente (`source`: un crawler, una trampa,
  un estado...). Decidirlo antes de serializar partidas, porque cambiar la forma de un evento obliga a versionarlo (decisión 12).
- **Orden de los turnos** dentro de un `play` (propuesta: A, en la decisión 34):
  - A. Ronda fija: jugador y luego cada monstruo vivo en orden.
  - B. Velocidad o energía.
  - C. Estrategia `TurnOrder` inyectada.
- **IA de los monstruos**: cómo se elige la acción de un crawler que no controla el jugador
  (propuesta: `Brain` + `Chaser`, en la decisión 34). Queda abierto cuándo se activa un monstruo (visión, radio, room).
- **Composición de acciones**: el resto del equivalente de `Move → Attempt → Effect / Condition / Number` del vídeo
  (precisión, combos, condiciones, números dinámicos). Hoy solo existen `Skill`, `Target` y `Effect`.
- **Capacidades parametrizadas** (cuando llegue la IA): hoy cada `Ability` guarda una acción concreta
  (`Walk(North)`, `Walk(East)`...). La propuesta es `ability.options(turn): List<Action>` como factoría de las acciones
  posibles en el turno, y `repertoire.options(turn)` como "qué puedo hacer ahora" para la UI y la IA. Entonces la regla
  de `turn.decide` pasaría a "la acción está entre las opciones del turno" (decisión 32).
- **Qué habilidad se usó, en el log**: `Played` guarda la acción; podría guardar también el nombre de la `Ability`.
- **Serialización del log**: formato de eventos y comandos para guardar partidas, y cómo se versionan.
- **Forma del árbol** (`StateTree`): qué necesita la UI (nodos, rama activa, etiquetas por versión).
- **Rooms en las reglas**: cuándo hacen falta y si se derivan o se etiquetan (decisión 7).
- **Generación del nivel**: rejilla de rooms, puertas, llaves, y la forma de `FloorLayout`
  (propuesta de primera versión, con semilla y preparación de la partida, en la decisión 35). Las llaves siguen pendientes.
- **Objetos sobre el terreno** (llaves, cofres...): irían en otro mapa del floor, no en `Tile`.
