# Tarareo a partitura — diseño del dominio

Dominio de la página donde cantas o tarareas, se sacan las notas y montas una canción de varias pistas. La idea y
las decisiones de producto están en [`ideas/tarareo-a-partitura.md`](../ideas/tarareo-a-partitura.md).

> **Estado del código**: modelo de la canción, limpieza y deshacer implementados. El front ya existe
> (`app/webApp/src/tarareo/`) pero usa una sesión provisional en TS. Pendientes: la partitura (decisión 16),
> conectar el módulo desde `sharedLogic` y los tests.

## Principios

Los mismos que en [`game`](../game/DESIGN.md): OOP inmutable sin reducer, variación por composición, hacer imposibles
los estados imposibles y dominio puro (sin audio, IndexedDB ni dibujo: eso es de `webApp`).

## Modelo

```mermaid
classDiagram
    class Song {
        tempo: Tempo
        timeSignature: TimeSignature
        key: Key
        cleanup: List~Cleanup~
        tracks: List~Track~
        addTrack() removeTrack() renameTrack() changeInstrument()
        record(track, take) requantize(track)
        addNote() moveNote() resizeNote() removeNote()
    }
    class Track {
        id: TrackId
        name
        instrument: GmProgram
        take: Take?
        notes: List~Note~
    }
    class Take {
        audio: AudioId
        transcription: List~RawNote~
        latencySeconds
    }
    class RawNote {
        pitch: Pitch
        startSeconds
        durationSeconds
        amplitude
    }
    class Note {
        id: NoteId
        pitch: Pitch
        start: Ticks
        duration: Ticks
    }
    class Cleanup {
        <<sealed interface>>
        apply(notes, song) List~Note~
    }
    class Quantize {
        grid: Ticks
    }
    class SnapToKey {
        <<object>>
    }
    class SongHistory {
        current: Song
        commit(song) undo() redo()
    }
    Song "1" --> "*" Track
    Song "1" --> "*" Cleanup
    Track "1" --> "0..1" Take
    Track "1" --> "*" Note
    Take "1" --> "*" RawNote
    Cleanup <|.. Quantize
    Cleanup <|.. SnapToKey
    SongHistory --> Song
```

Grabar una toma:

```mermaid
sequenceDiagram
    participant W as webApp
    participant S as Song
    participant T as Take
    participant C as Cleanup
    W->>W: grabar con claqueta y pasar el audio por Basic Pitch
    W->>S: record(trackId, Take(audio, rawNotes, latency))
    S->>T: toNotes(tempo, ids)
    T-->>S: notas en Ticks, sin limpiar
    loop cada paso de song.cleanup
        S->>C: apply(notas, song)
        C-->>S: notas limpias
    end
    S-->>W: Song nueva
    W->>W: history.commit(song)
```

## Decisiones acordadas

Grill del 2026-12-11.

### 1. El tiempo se mide en `Ticks`, 480 por negra

Enteros, como en MIDI: sin errores de redondeo, divisibles por 3 para los tresillos (`Ticks.QUARTER / 3`) y se
exportan a MIDI tal cual. Sirven para posiciones y duraciones.

### 2. `Pitch` es el número MIDI

`Pitch(midi)` en 0..127. Si se escribe Do# o Reb no lo guarda el dominio: lo deduce la partitura con la tonalidad.

### 3. Deshacer es una pila de canciones

Como `Song` es inmutable, `SongHistory` (capa de aplicación) guarda las anteriores y las deshechas. No hay log de
eventos como en `game`: en un editor no aporta nada más.

### 4. `Song` es el contexto raíz, en el módulo `music`

Paquete `com.braiso_22.cajondesastre.music`, hermano de `game`.

### 5. Una toma por pista

Una `Track` tiene como mucho una `Take`. Grabar otra vez la sustituye, y con ella las notas. Para otra melodía,
otra pista.

### 6. La toma guarda la transcripción en crudo

La `Take` guarda las `RawNote` de Basic Pitch, en segundos y sin limpiar. Las notas de la pista se derivan de ahí y
luego se editan. `requantize` las vuelve a sacar con el tempo y la limpieza actuales, y **pierde las ediciones**
(la UI avisa antes).

### 7. `Key` es tónica y modo mayor o menor

`Key(tonic: PitchClass, mode: Mode)`. Da la escala para `SnapToKey` y la armadura para la partitura. Otros modos
(dórico, mixolidio…) son otro valor de `Mode`.

### 8. Las notas tienen identidad: `NoteId`

Como `EntityId` en game. La canción reparte los ids de pistas y notas con un contador que nunca reutiliza un id.

### 9. La limpieza son pasos componibles

`sealed interface Cleanup` con `Quantize(grid)` y `SnapToKey`, que se aplican en orden. Reciben la canción como
contexto, como `Turn` en game. Quitar notas cortas o forzar una sola voz serían pasos nuevos.

### 10. El dominio pasa de segundos a ticks y descuenta el retraso de la toma

`Take.latencySeconds` se resta a cada `RawNote` y el `Tempo` convierte a `Ticks`. Las notas que acaban dentro del
retraso se descartan y una nota que se quedaría sin duración dura un tick (luego `Quantize` la alarga a la rejilla).

### 11. Notas: solapes libres, nada negativo

Inicio ≥ 0, duración > 0 y `Pitch` en 0..127. Se permiten acordes y solapes. Los ids de las notas de una pista son
únicos.

### 12. Se edita con métodos de `Song` que reciben ids

`song.moveNote(trackId, noteId, start, pitch)`, `song.addTrack(...)`… devuelven una canción nueva. `Song` es la única
puerta, y desde TS se llama sin lambdas. Un id que no existe es un error de programación (`error`).

### 13. El instrumento es un `GmProgram`

`GmProgram(0..127)`, cualquier instrumento General MIDI. La lista corta que se ofrece es cosa de la UI.

### 14. Volumen, mute y solo no son dominio

Solo afectan a la reproducción en `webApp`: no se guardan ni entran en deshacer.

### 15. Los pasos de limpieza son de la canción

`song.cleanup`, comunes a todas las pistas. Por defecto, `[Quantize(semicorchea)]`. Ajustar a la tonalidad se
activa añadiendo `SnapToKey`.

### 16. La partitura se calcula en Kotlin, en un paquete aparte

`music.notation`: de `Song` a compases con figuras, ligaduras entre compases y Do#/Reb según la tonalidad, y de ahí
MusicXML. TS solo la pinta. **Pendiente de diseñar.**

## Front y cómo conectar el módulo

El front está en `app/webApp/src/tarareo/` y se sirve en `/game/tarareo.html` (en desarrollo,
`http://localhost:5173/game/tarareo.html`). Como Cenital, solo habla con una fachada: la interfaz `SongSession`
(`session/SongSession.ts`), que recibe órdenes y devuelve un `SongView` de datos planos. Hoy la implementa
`FakeSongSession`, que copia las reglas de `Song` en TS.

```mermaid
flowchart LR
    UI[Componentes React] -->|órdenes| P[SongSession<br/>interfaz TS]
    P -.hoy.-> F[FakeSongSession + naiveScore<br/>provisional]
    P -.al conectar.-> K[Fachada @JsExport en sharedLogic]
    K --> H[SongHistory / Song<br/>módulo music]
    K --> N[music.notation<br/>ScoreView]
```

Para conectarlo:

1. `sharedLogic` depende de `:music` y exporta con `@JsExport` una fachada con la forma de `SongSession`
   (como `GameSession`): guarda un `SongHistory` y devuelve vistas planas (`SongView`, `TrackView`, `NoteView`).
2. `score(trackId)` devuelve el `ScoreView` que calcule `music.notation`: compases, figuras de VexFlow, alteraciones y
   ligaduras. El contrato está en `SongSession.ts`.
3. `save()` y crear la sesión desde un texto guardado: el dominio necesita **serializar `Song`** (nuevo requisito).
4. Cambiar `createSongSession` (`session/index.ts`) y borrar `FakeSongSession.ts` y `naiveScore.ts`.

La fachada traduce `grid` y `snapToKey` del `SongView` a la lista `song.cleanup` (`Quantize`, `SnapToKey`).

## Preguntas abiertas

- **Partitura** (decisión 16): ¿cómo se reparten en el pentagrama las notas solapadas? ¿Qué figuras se admiten
  (puntillos, tresillos)? ¿Clave de sol o de fa según la altura?
- **Serializar `Song`** para guardarla en IndexedDB: ¿kotlinx.serialization o un formato propio?
- **Cambiar el tempo** con notas ya grabadas: hoy las notas se quedan en sus ticks (suenan más rápido o más lento).
  ¿Es lo que se quiere?
- **Pistas vacías**: ¿se pueden reordenar?
