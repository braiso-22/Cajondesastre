# Diseño OOP de un sistema de combate tipo Pokémon

## 1. Proceso antes de programar (Método de Diseño)

### ¿Cómo empieza y qué preguntas se hace sobre el dominio?

El autor inicia el diseño utilizando un enfoque **Top-Down** (de arriba hacia abajo / de fuera hacia adentro). En lugar de comenzar por las partes individuales (como los ataques o las estadísticas), se pregunta **cómo se consumirá cada abstracción** antes de definir cómo se construye.

Su objetivo primordial no es imitar el código interno histórico de Pokémon, sino **crear abstracciones efectivas que reduzcan la complejidad**.

Las preguntas fundamentales que plantea son:

- ¿Cuáles son las reglas invariantes que todos los movimientos deben cumplir?
- ¿Cómo podemos hacer que los estados imposibles sean imposibles a nivel de sistema de tipos?

### Identificación y filtrado de conceptos (sustantivos, verbos y reglas)

**Sustantivos → objetos/tipos.** Mapea directamente conceptos del dominio a interfaces y clases:

| Concepto    | Significado                       |
| ----------- | --------------------------------- |
| `Battle`    | El combate / turno                |
| `Battler`   | El Pokémon                        |
| `Move`      | Movimiento                        |
| `Attempt`   | Intento de impacto                |
| `Effect`    | Efecto en el estado               |
| `Condition` | Predicados contextuales           |
| `Number`    | Valores numéricos adaptativos     |

**De verbos a sustantivos (Command Pattern).** Transforma la acción de "ejecutar un ataque" (un verbo) en un objeto de primera clase (`IMove` / `IEffect`), lo que permite tratar las acciones como datos: almacenarlas en listas, pasarlas por parámetro o decorarlas.

**Conceptos descartados:**

- **Herencia masiva de movimientos:** descarta crear una subclase por cada movimiento (p. ej. `class ThunderboltMove extends Move`), ya que causaría una explosión inmanejable de clases. Prefiere instanciar una clase genérica `Move` configurada con piezas comportamentales.
- **Valores nulos (`null`):** descarta el uso de `null` para efectos opcionales o ausentes, reemplazándolo por el patrón **Null Object** (`NoEffect`).
- **Valores numéricos primitivos hardcodeados:** descarta usar `double` o `int` estáticos en efectos donde el valor dependa del contexto del combate, sustituyéndolos por la interfaz `INumber`.

### Herramientas de diseño y orden de decisiones

Usa diagramas informales de grafos de objetos (*object diagrams*) para visualizar cómo se conectan e inyectan las instancias. El orden de decisión sigue este flujo:

1. Estructurar el entorno global y la dirección del turno (`Battle` y `Battler`) *(04:15)*.
2. Definir la interfaz principal del comando (`IMove`) con el método `execute(Battle)` *(06:30)*.
3. Descomponer el movimiento de forma descendente: `IAttempt` → `ICondition` → `IEffect` → `INumber` / `ITarget` *(13:10)*.
4. Envolver las acciones en decoradores (`WithPrecondition`, `WithApplicability`) para gestionar validaciones de reglas previas *(09:40)*.

---

## 2. Modelado (Tipos, Estado, Combate, Variación y Value Objects)

### A. Lista de clases, interfaces y tipos

#### Movimientos

- **`IMove`** (interfaz): abstracción principal del movimiento. Contiene `execute(Battle battle): void` *(06:30)*.
- **`Move`** (clase concreta): implementa `IMove`. Contiene `Name` (string), `Element` (enum) y `Attempt` (`IAttempt`) *(09:10)*.
- **`WithPrecondition`** y **`WithApplicability`** (decoradores de `IMove`): envuelven un `IMove` para validar condiciones previas a nivel de combate (`ICondition<Battle>`) o de Pokémon objetivo (`ICondition<Battler>`) *(09:40)*.

#### Intentos

- **`IAttempt`** (interfaz): define la ejecución de un intento de ataque. Contiene `execute(Battle battle): void` *(13:20)*.
- **`Attempt`** (clase concreta): representa un intento simple. Almacena `Animation`, `Accuracy` (`ICondition<Battle>`), `OnHit` (`IEffect`), `OnMiss` (`IEffect`) y `After` (`IEffect`) *(14:10)*.
- **`Cascade`** (composite de `IAttempt`): ejecuta una lista secuencial de intentos (p. ej. *Triple Kick*); si uno falla, se interrumpe la cadena *(15:50)*.
- **`Combo`** (composite de `IAttempt`): ejecuta un efecto `Every` repetidamente un número de veces determinado por un `INumber` (p. ej. *Fury Attack*) *(16:40)*.

#### Efectos

- **`IEffect`** (interfaz): representa una mutación del estado de batalla. Contiene `apply(Battle battle): void` *(22:15)*.
- **`FormulaDamage`, `DirectDamage`, `Paralysis`, `RestoreHP`** (efectos hoja): modificaciones concretas de estado *(22:40)*.
- **`Sequence`** (composite de `IEffect`): ejecuta múltiples `IEffect` en orden *(07:30)*.
- **`ConditionEffect`** (composite de `IEffect`): ejecuta un efecto `pass` o `fail` según el resultado de un `ICondition` *(07:45)*.

#### Condiciones

- **`ICondition<T>`** (interfaz genérica): predicado de evaluación. Contiene `check(T input): boolean` *(18:10)*.
- **`And`, `Or`, `Not`** (composites de `ICondition`): operadores lógicos sobre otras condiciones *(08:50)*.
- **`HasElement`, `IsParalyzed`, `Probability`** (condiciones hoja): evaluaciones específicas de estado o azar *(18:30)*.
- **`For`** (elevador / *lifter*): convierte un `ICondition<Battler>` en un `ICondition<Battle>` apoyándose en un `ITarget` *(19:50)*.

#### Selectores y valores

- **`ITarget`** (interfaz selector): contiene `resolve(Battle battle): Battler` (p. ej. `Attacker`, `Defender`) *(20:10)*.
- **`INumber`** (interfaz estrategia): representa valores cuantitativos evaluados dinámicamente. Contiene `evaluate(Battle battle): double` *(26:30)*.

### B. Representación del estado (mutabilidad vs. inmutabilidad)

- **Combate mutable por simplicidad:** la clase `Battle` mantiene el estado de forma mutable. Los métodos `execute(Battle)` y `apply(Battle)` modifican directamente la instancia de combate recibida.
- **Alternativa inmutable expresada:** el autor aclara que, en un diseño funcional/inmutable, `execute` recibiría un estado y devolvería uno nuevo: `execute(Battle): Battle` o `execute(Turn): Turn`.
- **Movimientos inmutables:** los objetos de movimiento y sus componentes (`Move`, `Attempt`, `Effect`, `Condition`) son completamente inmutables una vez instanciados.

### C. Modelado del combate / turno

La clase `Battle` representa el contexto del turno y almacena la dirección del combate mediante dos roles: `Attacker` y `Defender`.

1. El `Battler` (invocador) contiene los `IMove` inyectados.
2. Al resolver un movimiento, el invocador llama a `move.execute(battle)`, pasando la instancia de `Battle` (el receptor).
3. El movimiento muta la batalla.
4. Al concluir el turno, la clase `Battle` invierte las referencias de atacante y defensor.

### D. Tratamiento de la variación sin `switch`/`if` por tipo

Se elimina cualquier sentencia condicionada por tipo mediante **Composición + Patrón Strategy**:

- Las **variaciones de daño** ocurren inyectando distintas implementaciones de `IEffect` (`FormulaDamage`, `DirectDamage`).
- La **variación de comportamiento cuantitativo** se resuelve inyectando distintos `INumber` (p. ej. un valor fijo vs. `WeightedDistribution`).
- La **variación de reglas de activación** se logra componiendo operadores lógicos `And` / `Or` / `Not` en `ICondition`.

### E. Value Objects y abstracciones de dominio

- **`INumber`:** actúa como un Value Object evaluable que encapsula fórmulas o distribuciones probabilísticas.
- **`ITarget` (`Attacker`, `Defender`):** Value Objects inmutables que representan la selección de rol en el combate.
- **Enums (`Element`):** utilizados para los tipos elementales de Pokémon (`Normal`, `Electric`, `Fighting`, `Ground`).

---

## 3. Principios y Heurísticas (OOP, Antipatrones y Frases Clave)

### A. Principios OOP aplicados

- **Composición sobre herencia:** los movimientos se construyen ensamblando piezas pequeñas (`Attempt`, `Effect`, `Condition`) en lugar de heredar de una clase base.
- **Single Responsibility Principle (SRP):** cada clase tiene un único propósito. Por ejemplo, `WithApplicability` solo verifica compatibilidad, `FormulaDamage` solo calcula daño de fórmula y `Probability` solo evalúa el azar.
- **Open/Closed Principle (OCP):** se agregan nuevos tipos de ataques, efectos o condiciones creando nuevas clases que implementan `IEffect`, `ICondition` o `INumber`, sin modificar el código existente.
- **Dependency Injection:** todas las dependencias comportamentales se inyectan en los constructores.
- **Null Object Pattern:** sustitución de referencias nulas por instancias de `NoEffect` en parámetros opcionales (`onMiss`, `after`), suprimiendo los `if (effect != null)`.

### B. Antipatrones criticados y alternativas

| Antipatrón | Crítica | Alternativa |
| --- | --- | --- |
| Subtipado exhaustivo (una clase por movimiento) | Jerarquías gigantescas de clases de ataque | Instancias de `Move` configuradas con composiciones de patrones |
| Comprobaciones de `null` dispersas | Uso de `null` para denotar ausencia de acción | `NoEffect` |
| Purismo rígido con los Enums | Los puristas de OOP consideran los Enums procedimentales | Usar Enums para conceptos estáticos como `Element` es pragmático y evita complejidad innecesaria |

### C. Reglas prácticas y frases clave

> **"Make impossible states impossible"** — Hacer que los estados imposibles sean imposibles a nivel de sistema de tipos. *(04:10)*

> **"Turn verbs into nouns"** — Convertir los verbos y acciones en sustantivos y objetos. *(14:30)*

> **"Don't use null to represent the absence of behavior — use a real object that does nothing."** *(18:45)*

> **"Create abstractions that reduce complexity, not abstractions that introduce additional complexity."** *(01:50)*

---

## 4. Evolución del Diseño (Iteraciones y Trade-offs)

### A. Iteraciones y refactorizaciones

1. **Primera aproximación (métodos en clases monolíticas):** codificar la lógica directamente dentro de los Pokémon o con bloques `if`/`else`. *Problema:* inflexibilidad y duplicación.
2. **Abstracción a Command Pattern (`IMove`):** empaquetar la ejecución dentro de objetos ejecutables `execute(Battle)`.
3. **Separación del *gating* mediante decoradores (`WithPrecondition` y `WithApplicability`):** al notar que algunos ataques fallaban por reglas globales y otros por inmunidad de tipo, generando mensajes distintos (*"But it failed"* vs. *"But it didn't affect..."*), extrajo las validaciones a decoradores.
4. **Generalización de valores a `INumber`:** reemplazó los tipos `double` primitivos por `INumber` al requerir efectos con golpes múltiples aleatorios o basados en estados.

### B. Decisiones abiertas y trade-offs reconocidos

- **Mutabilidad de `Battle` vs. inmutabilidad pura:** mutar `Battle` simplifica la firma a `void`, pero pierde la transparencia referencial de devolver una nueva `Battle` en cada turno.
- **Referencias del receptor en el patrón Command:** en el patrón Command clásico, el comando almacena la referencia al receptor. Aquí se optó por pasar `Battle` como argumento a `execute(battle)`. Almacenar el receptor en el constructor habría obligado a introducir una factoría de movimientos (`MoveFactory`) por cada combate.
- **Uso de Enums en lugar de subtipos:** optar por `Element` como Enum en lugar de clases de tipo es un compromiso entre pureza OOP y simplicidad técnica.

---

## 5. Lenguaje y Detalles Técnicos

**Lenguaje:** C# / Java (OOP con tipado estático fuerte).

**Construcciones del lenguaje utilizadas:**

- **Interfaces:** `IMove`, `IAttempt`, `IEffect`, `ICondition<T>`, `INumber`, `ITarget`.
- **Genéricos (polimorfismo paramétrico):** `ICondition<T>` parametrizado para `Battle` o `Battler`.
- **Sobrecarga de constructores / parámetros opcionales:** permite definir `Attempt` asignando `NoEffect` por defecto.

### Testeo y validación del diseño

Valida la flexibilidad del diseño expresando movimientos reales del juego con mecánicas radicalmente distintas:

```csharp
// 1. Tackle: Movimiento simple con precisión y daño de fórmula (29:30)
var tackle = new Move(
    name: "Tackle",
    element: Element.Normal,
    attempt: new Attempt(
        animation: Animation.Tackle,
        accuracy: new Probability(0.95),
        onHit: new FormulaDamage(40)
    )
);

// 2. Body Slam: Daño de fórmula + efecto condicional secundario (30:00)
var bodySlam = new Move(
    name: "Body Slam",
    element: Element.Normal,
    attempt: new Attempt(
        animation: Animation.BodySlam,
        accuracy: new Probability(1.00),
        onHit: new Sequence(
            new FormulaDamage(85),
            new ConditionEffect(
                condition: new Probability(0.30),
                pass: new Paralysis(Target.Defender)
            )
        )
    )
);

// 3. Triple Kick: Secuencia en cascada de varios intentos (31:00)
var tripleKick = new Move(
    name: "Triple Kick",
    element: Element.Fighting,
    attempt: new Cascade(
        new Attempt(Animation.Kick, new Probability(0.90), new FormulaDamage(10)),
        new Attempt(Animation.Kick, new Probability(0.90), new FormulaDamage(20)),
        new Attempt(Animation.Kick, new Probability(0.90), new FormulaDamage(30))
    )
);

// 4. Jump Kick: Efecto en caso de fallo (onMiss crash damage) (32:10)
var jumpKick = new Move(
    name: "Jump Kick",
    element: Element.Fighting,
    attempt: new Attempt(
        animation: Animation.Kick,
        accuracy: new Probability(0.95),
        onHit: new FormulaDamage(100),
        onMiss: new CrashDamage(Target.Attacker)
    )
);

// 5. Fury Attack: Combo con número de golpes variable (WeightedDistribution) (36:00)
var furyAttack = new Move(
    name: "Fury Attack",
    element: Element.Normal,
    attempt: new Combo(
        animation: Animation.Tackle,
        accuracy: new Probability(0.85),
        hits: new WeightedDistribution(
            (2, 0.375), (3, 0.375), (4, 0.125), (5, 0.125)
        ),
        every: new FormulaDamage(15)
    )
);

// 6. Thunder Wave: Movimiento decorado con Aplicabilidad y Precondición (38:00)
var thunderWave = new WithApplicability(
    condition: new Not(new HasElement(Element.Ground)),
    move: new WithPrecondition(
        condition: new Not(new For(Target.Defender, new IsParalyzed())),
        move: new Move(
            name: "Thunder Wave",
            element: Element.Electric,
            attempt: new Attempt(
                animation: Animation.Thunder,
                accuracy: new Probability(1.00),
                onHit: new Paralysis(Target.Defender)
            )
        )
    )
);
```

---

## 6. Resumen Final

### A. Los 10 aprendizajes más importantes

1. **Diseñar Top-Down** *(02:15)*: define las interfaces desde el punto de vista del cliente que las consume antes de implementar su estructura interna.
2. **Patrón Command para acciones** *(14:30)*: convierte los verbos de acción en objetos (`IMove`) para poder almacenarlos, parametrizarlos y decorarlos.
3. **Composición sobre herencia** *(13:10)*: construye comportamientos complejos ensamblando objetos pequeños (`Attempt`, `Effect`, `Condition`) en lugar de subclases.
4. **Patrón Null Object** *(18:45)*: utiliza objetos que representan la ausencia de acción (`NoEffect`) para eliminar condicionales de tipo `null`.
5. **Inyección de estrategias (`IEffect`)** *(03:20)*: aísla las variaciones de algoritmos de estado mediante la interfaz `IEffect` inyectada en el contexto.
6. **Estructuras recursivas con Composite** *(07:50)*: permite que secuencias y condiciones contengan elementos de su mismo tipo (`Sequence`, `And`, `Or`), logrando anidamientos infinitos.
7. **Decoradores para reglas y precondiciones** *(11:40)*: envuelve comandos (`WithPrecondition`, `WithApplicability`) para añadir controles de paso sin modificar la lógica base del movimiento.
8. **Evaluación perezosa y contextual (`INumber`)** *(26:30)*: abstrayendo números como evaluadores contra el estado (`Battle`), se soporta aleatoriedad y fórmulas sin fijar primitivos estáticos.
9. **Elevación de contexto o *lifting* (`For`)** *(19:50)*: eleva predicados de entidad individual (`Battler`) a condiciones globales de entorno (`Battle`) mediante selectores de objetivo (`ITarget`).
10. **Hacer imposibles los estados imposibles** *(04:10)*: diseña el sistema de tipos de manera que el compilador impida instanciar combinaciones de juego inválidas.

### B. Checklist para aplicar a un dungeon crawler cenital por turnos

- [ ] **Definir el estado global del entorno:** crear la clase `DungeonContext` (o `TurnState`) con la grilla, posición del héroe, enemigos, línea de visión y log de combate.
- [ ] **Convertir acciones de juego en comandos (`IAction`):** definir `IAction` con el método `Execute(DungeonContext context): void`.
- [ ] **Separar validación de ejecución mediante decoradores:** encapsular acciones en decoradores como `WithRangeCheck`, `WithResourceCost` (maná/energía) o `WithLineOfSight`.
- [ ] **Modelar intentos y resoluciones (`IActionAttempt`):** separar el intento de lanzar una habilidad de sus efectos, contemplando precisión, evasión y bloqueo.
- [ ] **Modelar alteraciones de estado como estrategias (`IEffect`):** definir la interfaz `IEffect` para modificar entidades o baldosas (`DamageEffect`, `KnockbackEffect`, `SpawnTileEffect`, `StatusEffect`).
- [ ] **Implementar el patrón Composite para cadenas y áreas:** crear `SequenceEffect` para combos, `AreaOfEffect` para ataques en ráfaga y `AndCondition` / `OrCondition` para requisitos de lanzamiento.
- [ ] **Abstraer valores numéricos adaptativos (`IStatNumber`):** reemplazar enteros fijos de daño o curación por evaluadores que reciban `DungeonContext` para calcular modificadores por terreno o estadísticas.
- [ ] **Adoptar el patrón Null Object (`NoAction` / `NoEffect`):** usar acciones y efectos nulos para casillas vacías o turnos pasados, evitando validaciones `null`.
