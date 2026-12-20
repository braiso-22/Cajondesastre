# Mod de Minecraft: hablar con loros

> Estado: idea. Sin diseño ni código todavía.

## Problema

En vanilla, los loros casi no hacen nada: se domestican con semillas, se te suben al hombro, bailan
cerca de un tocadiscos e imitan a veces el sonido de los mobs hostiles que tienen cerca. No hay
ninguna forma de **hablar** con ellos, aunque en la vida real lo que hace famosos a los loros es
justo eso: repetir lo que oyen.

## Idea

Poder **hablar con los loros**: que oigan lo que dices y te contesten.

Posibles direcciones, sin decidir:

- **Repetir el chat:** el loro domesticado oye lo que escribes cerca y, de vez en cuando, lo
  repite en un bocadillo sobre su cabeza o en el chat.
- **Aprender frases:** cada loro recuerda unas pocas frases que ha oído y las suelta al azar,
  o cuando pasa algo (llega un mob hostil, se hace de noche, vuelves a casa).
- **Hablar por voz:** que repita lo que dices por el micrófono, con una voz aguda y deformada
  (necesitaría un mod de chat de voz).
- **Mensajero:** le dices una frase y la lleva a otro jugador (encaja con multijugador).

```mermaid
flowchart LR
    J[Jugador dice algo<br/>chat o voz] --> L[Loro domesticado cerca]
    L --> M[(Memoria del loro<br/>pocas frases)]
    M -->|al azar o por un suceso| R[El loro lo repite<br/>bocadillo, chat o sonido]
```

## Preguntas abiertas

- ¿Chat de texto, voz o las dos cosas?
- ¿Solo los loros domesticados, o cualquiera?
- ¿Cuántas frases recuerda y cuándo las olvida?
- ¿Las repite cualquiera que esté cerca, o solo su dueño?
- ¿Cómo se ve: bocadillo sobre la cabeza, mensaje en el chat o solo un sonido?
- En multijugador, ¿se puede abusar para spam? (límite de frases y de frecuencia).
- Buscar mods parecidos en Modrinth antes de decidir.
- Versión de Minecraft y loaders: probablemente la misma plantilla que el resto
  (`minecraft-mod-template`).
