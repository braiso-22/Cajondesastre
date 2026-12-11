# Página web: de tarareo a partitura multipista

> Estado: idea con las primeras decisiones (grill del 2026-12-11). Sin código todavía.

## Idea original

Una página donde **canto o tarareo** una melodía y:

1. Se analiza el audio y se sacan las **notas** que he cantado.
2. Me da una **transcripción a MIDI** y un **pentagrama**, ambos **editables**.
3. Puedo **grabar varias tomas** y cada una es una **pista** con un **sonido distinto**
   (piano, bajo, cuerdas…), para ir montando una canción por capas.

## Flujo

```mermaid
flowchart LR
    M[Micrófono] --> G[Grabar toma<br/>con metrónomo]
    G --> A[Audio de la toma]
    A --> D[Detección de notas<br/>en el navegador]
    D --> C[Cuantizar<br/>a tempo y compás]
    C --> N[Notas de la pista]
    N --> E1[Editor piano roll]
    N --> E2[Pentagrama]
    E1 <--> N
    E2 <--> N
    N --> P[Pista: instrumento,<br/>volumen, mute/solo]
    P --> R[Reproducción<br/>de todas las pistas]
    P --> X[Exportar<br/>MIDI / MusicXML / PDF]
```

Las **notas** son la única fuente de verdad: el piano roll y el pentagrama son dos vistas
de lo mismo, y editar en una actualiza la otra. El audio original se guarda para poder
volver a transcribir o escucharlo de guía.

## Modelo (borrador)

```mermaid
classDiagram
    class Proyecto {
        tempo
        compás
        tonalidad
        pistas
    }
    class Pista {
        nombre
        instrumento
        volumen
        mute y solo
        toma
        notas
    }
    class Toma {
        audio
        offset
    }
    class Nota {
        altura MIDI
        inicio en pulsos
        duración en pulsos
        velocidad
    }
    Proyecto "1" --> "*" Pista
    Pista "1" --> "0..1" Toma
    Pista "1" --> "*" Nota
```

## Piezas técnicas candidatas

Todo puede ir **en el navegador**, sin servidor:

| Pieza | Candidatas |
|---|---|
| Grabación | Web Audio API + `MediaRecorder` / `AudioWorklet` |
| Detección de notas | [Basic Pitch](https://github.com/spotify/basic-pitch-ts) (`@spotify/basic-pitch`, Spotify, Apache-2.0, TensorFlow.js, modelo de ~900 KB). Alternativa ligera: [Pitchy](https://github.com/ianprime0509/pitchy) (detección de tono clásica, para una voz) |
| Pentagrama | VexFlow, OpenSheetMusicDisplay (desde MusicXML) o abcjs |
| MIDI | `@tonejs/midi` para leer/escribir el `.mid` |
| Sonidos y reproducción | Tone.js + soundfonts (p. ej. `smplr`) |

Basic Pitch está pensado para audio polifónico; para una sola voz tarareada puede bastar
algo más simple (Pitchy/YIN) más un buen segmentador de notas. Habría que probar las dos.

## Lo difícil

- **El tarareo es impreciso**: desafinación, deslizamientos entre notas, vibrato,
  respiraciones. El autor de Humline dice que el editor acabó importando tanto como la
  detección. Ayudas posibles: ajustar a la tonalidad, fusionar notas cortas, umbral de
  duración mínima.
- **Ritmo**: sin metrónomo no se puede cuantizar bien. Grabar siempre con claqueta y
  cuenta atrás simplifica mucho el pentagrama.
- **Latencia** de grabación en el navegador: hay que compensarla para que las pistas
  cuadren entre sí.
- **Pentagrama editable**: VexFlow solo dibuja; la edición (clic, arrastrar, teclado) la
  tenemos que hacer nosotros. El piano roll es mucho más fácil de editar que la partitura.

## Productos parecidos

Buscado el 2026-12-11. Ninguno junta las tres cosas (transcripción de voz + pentagrama
editable + multipista con instrumentos) en una web:

- [Humline](https://devpost.com/software/humline): estudio en el navegador. Graba hasta
  20 s, convierte a notas con Pitchy en un Web Worker, editar y exportar MIDI. Una sola
  voz, sin pentagrama. Lo más parecido.
- [Basic Pitch](https://basicpitch.spotify.com/about): demo web de Spotify, audio a MIDI.
  Sin editor ni multipista.
- [Klangio / Sing2Notes](https://klang.io/?p=8741): voz a partitura, exporta PDF, MIDI
  y MusicXML. De pago, una sola pista.
- [Rys Up Audio](https://rysupaudio.com/pages/audio-to-midi-converter): transcripción en el
  navegador y separación de pistas de una mezcla (no grabación por capas).
- [Humming Note](https://apps.apple.com/us/app/humming-note/id1575316445): app de iOS, MIDI.
  Las reseñas dicen que falla muchas notas.
- [Hum2Song](https://github.com/toxtli/hum2song): genera acompañamiento automático para
  una melodía cantada. Otro enfoque.

## Decisiones

Tomadas el 2026-12-11.

| # | Tema | Decisión |
|---|---|---|
| 1 | Ubicación | Dentro de `app`, como el juego cenital. |
| 2 | Reparto | **Dominio en Kotlin, navegador en TS.** Módulo Kotlin nuevo (p. ej. `music`, hermano de `game`) con proyecto, pistas, notas, cuantización y ajuste a tonalidad: inmutable y testeable. `sharedLogic` lo expone con `@JsExport`. `webApp` (React/TS) graba, llama a Basic Pitch, reproduce con Tone.js, dibuja y exporta. |
| 3 | Cuándo transcribir | **Al terminar la toma.** Mientras cantas solo se muestra la altura como guía. |
| 4 | Ritmo | **Metrónomo obligatorio:** el proyecto tiene tempo y compás, y cada toma empieza con cuenta atrás y claqueta. |
| 5 | Editor | **Se edita en el piano roll; el pentagrama solo se ve** y se redibuja solo. Editar sobre el pentagrama, más adelante. |
| 6 | Detección | **Basic Pitch** (`@spotify/basic-pitch`). |
| 7 | Limpieza de notas | **Cuantizar a la rejilla** (figura mínima configurable) y **ajustar a la tonalidad** (opcional). No se fuerza una sola voz ni se quitan las notas cortas automáticamente: eso se corrige a mano en el piano roll. |
| 8 | Qué suena | **Instrumentos.** Cada pista tiene un botón para oír también su toma original de guía. |
| 9 | Guardado | **IndexedDB**, solo en el navegador, audio incluido. Sin servidor ni cuentas. |
| 10 | Instrumentos | **Unos pocos soundfonts General MIDI** (piano, bajo, cuerdas, guitarra, flauta, sintetizador…) cargados bajo demanda. Su programa GM se usa al exportar. |
| 11 | Percusión | **No en la primera versión.** |
| 12 | Exportar | **MIDI multipista, MusicXML y PDF/imagen** del pentagrama. Sin WAV de momento. |

```mermaid
flowchart LR
    subgraph webApp [webApp · React/TS]
        Mic[Grabadora<br/>+ metrónomo] --> BP[Basic Pitch]
        UI[Piano roll<br/>y pistas]
        VF[Pentagrama]
        TJ[Tone.js<br/>+ soundfonts]
        DB[(IndexedDB)]
        EX[Exportar<br/>MIDI · MusicXML · PDF]
    end
    subgraph kotlin [music + sharedLogic · Kotlin]
        D[Proyecto / Pista / Nota<br/>inmutables]
        Q[Cuantizar<br/>ajustar a tonalidad]
    end
    BP -->|notas en segundos| Q --> D
    UI -->|ediciones| D
    D -->|estado| UI
    D --> VF
    D --> TJ
    D --> EX
    D <--> DB
```

La frontera es la de la decisión 7: Basic Pitch devuelve notas en **segundos**, y el
dominio las pasa a **pulsos** con el tempo del proyecto. A partir de ahí todo es Kotlin.

## Preguntas abiertas

- **Modelo:** ¿cómo exactamente las clases inmutables del dominio? (siguiente MD con
  diagrama de clases, al estilo de `game`)
- **Nombre del módulo:** ¿`music`, `hum`, otro?
- **Polifonía:** sin forzar una sola voz, ¿cómo se muestran en el pentagrama los acordes
  o solapes que saque Basic Pitch?
- **Figura mínima por defecto:** ¿semicorchea? ¿Tresillos?
- **Tonalidad:** ¿la elige el usuario o se detecta de la primera toma?
- **Cambios de tempo y compás:** ¿fijos para todo el proyecto?
- **Retraso de grabación:** ¿cómo se mide? (prueba de claqueta, ajuste manual)
- **Pentagrama:** ¿VexFlow directo, o generar MusicXML y pintarlo con
  OpenSheetMusicDisplay (y así se reutiliza para exportar)?
- **Lista exacta de instrumentos** y de qué soundfont salen.
- **Duración máxima** de una toma.
