# Mod de Minecraft: «Imagina que tienes 2 vacas»

> Estado: publicado (0.1.0, Modrinth) y con página en la landing (`/{lang}/minecraft/dos-vacas`). Código en [`braiso-22/dos-vacas`](https://github.com/braiso-22/dos-vacas) (local: `../dos-vacas`), donde siguen las decisiones (`docs/requisitos/vacas.md`). Hecho desde la plantilla
> [`braiso-22/minecraft-mod-template`](https://github.com/braiso-22/minecraft-mod-template).

## Idea

Mod de broma (idea de un amigo): al **reproducir dos vacas**, el juego hace un homenaje a
Baity Bait:

1. Suena el audio **«Imagina que tienes 2 vacas»**.
2. En vez de los **corazones** de vanilla salen **«baitys»**: partículas con el avatar de Baity.
3. El **ternero** que nace lleva **la cara de Baity** (una imagen 2D plana delante de la cabeza)
   **hasta que se hace adulto**.

## Cómo funciona en vanilla (para situar los ganchos)

```mermaid
sequenceDiagram
    actor J as Jugador
    participant V1 as Vaca A
    participant V2 as Vaca B
    participant S as Servidor
    participant C as Cliente

    J->>V1: le da trigo
    V1->>S: setInLove()
    S-->>C: evento de entidad 18
    C->>C: partículas HEART alrededor de A
    J->>V2: le da trigo
    V2->>S: setInLove()
    S-->>C: evento 18 → corazones en B
    Note over V1,V2: se buscan (BreedGoal) unos segundos
    V1->>S: spawnChildFromBreeding(B)
    S->>S: nace el ternero (age = -24000, unos 20 min)
    S-->>C: evento 18 → corazones al nacer
    Note over S: el ternero crece hasta age = 0 → adulto
```

## Qué cambia el mod

```mermaid
flowchart TD
    T[Trigo a una vaca o champiñaca] --> L[Vaca enamorada]
    L -->|en vez de HEART| B1[Partículas «baity»]
    L --> N[Nace el ternero]
    N --> AU[Suena «Imagina que tienes 2 vacas»]
    N --> B2[Partículas «baity»]
    N --> F[Ternero con cara de Baity]
    F -->|crece: age llega a 0| AD[Vaca adulta normal]
```

### Piezas técnicas (previsión)

| Pieza | Cómo | Lado |
|---|---|---|
| Audio | `SoundEvent` propio + `sounds.json` + `.ogg`; se reproduce en el servidor para que lo oigan todos los cercanos | común |
| Partículas «baity» | `ParticleType` propio con la textura del avatar; mixin que cambia `HEART` por la nuestra cuando la entidad es una vaca | cliente |
| Cara del ternero | capa de render (`RenderLayer`) en el renderer de la vaca, un quad 2D pegado al hueso de la cabeza (sigue sus giros) solo si `isBaby` | cliente |
| Dominio | casi nada propio: quizá la regla «¿lleva cara?» y «¿suena el audio?» | — |

## Decidido

- 2026-12-18: es un **mod aparte** hecho desde la plantilla (Fabric + NeoForge, todas las 26.x).
- 2026-12-18: el audio suena **al nacer el ternero**, una vez por cría, desde el servidor (lo oyen
  todos los jugadores cercanos).
- 2026-12-18: llevan la cara **todos los terneros** de vaca y champiñaca (también los del huevo de
  spawn o generados en el mundo): basta con `isBaby` en el render, sin guardar ni sincronizar nada.
- 2026-12-18: animales: **vaca** (con sus variantes templada, cálida y fría) y **champiñaca**.
- 2026-12-18: los corazones se cambian por «baitys» **solo cuando la entidad es una vaca o una
  champiñaca**; el resto de animales sigue con corazones.
- 2026-12-18: el usuario aporta el **audio** (`.ogg`) y el **avatar** (`.png`); Claude ayuda a
  buscarlos y a prepararlos. Se **publica en Modrinth** (decisión del usuario: es una imagen
  pública y ya hay contenido parecido de la comunidad).
- 2026-12-18: id **`dos_vacas`**, nombre **«Imagina que tienes 2 vacas»**, paquete **`dosvacas`**.
- 2026-12-18: el audio se oye a **16 bloques** y va en la categoría **«Criaturas» (`NEUTRAL`)**: quien
  no quiera oírlo lo baja ahí. **Sin configuración** propia (ni para audio, ni partículas, ni cara).
- 2026-12-18: las partículas «baity» se comportan **igual que los corazones** (cantidad, movimiento,
  duración y tamaño); solo cambia la textura.
- 2026-12-18: la cara es **una imagen grande** pegada delante del ternero, no del tamaño de su
  cabeza; la textura va con su resolución original (nada de 8×8 ni 32×32).
- 2026-12-18: la imagen **gira con la cabeza** del ternero (no es un *billboard*); desde atrás no
  se ve.
- 2026-12-18: la imagen lleva **fondo transparente**, sin recorte en círculo (la forma exacta se
  ve con la imagen real).

## Abierto

1. **Tamaño y sitio de la imagen:** se decide probándolo en el juego con la imagen real.
   Propuesta de partida: un cuadrado que tape el frente del ternero, centrado en la cabeza.
2. **Recursos:** falta el audio (`.ogg` mono) y el avatar (`.png` con fondo transparente), que
   aporta el usuario.
