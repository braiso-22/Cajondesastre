# Mod de Minecraft: carpeta de mapas

> Estado: idea. Sin diseño ni código todavía.

## Problema

Los mapas de vanilla son incómodos: cada mapa es un objeto suelto, tienes que buscar
a mano el que corresponde a donde estás y cambiarlo cada vez que cruzas un borde.
Para explorar acabas con el inventario lleno de mapas y sin saber cuál es cuál.

## Idea

Una **carpeta de mapas** (un objeto nuevo) que guarda dentro muchos mapas y se lleva
en la **mano izquierda** (offhand).

- **Mapa automático:** muestra siempre el mapa guardado más cercano a tu posición,
  sin tener que elegirlo. Al cruzar de un mapa a otro cambia solo.
- **Mapas vacíos como "carga":** si metes mapas vacíos en la carpeta, se van gastando
  solos para cubrir las zonas por donde pasas y que aún no tienen mapa.
- **Espíritu vanilla:** una alternativa a JourneyMap que se sienta parte del juego.
  Nada de minimapa flotante ni waypoints mágicos: sigue haciendo falta fabricar
  mapas y explorar para tener el mundo cartografiado.

## Preguntas abiertas

- ¿Qué escala usan los mapas que crea la carpeta? ¿Fija, o la del primer mapa que metas?
- ¿Cómo se ve en la mano izquierda? ¿Como un mapa normal en offhand, o algo propio?
- ¿Cómo se sacan o reordenan mapas de la carpeta? ¿Una GUI tipo bundle o shulker?
- ¿Qué pasa en otras dimensiones (Nether, End)?
- Receta: ¿cuero + mapa? ¿libro + mapa?
- Loader y versión: ¿Fabric o NeoForge? ¿Qué versión de Minecraft?
- ¿Se puede combinar con la mesa de cartografía (clonar la carpeta, bloquearla…)?
