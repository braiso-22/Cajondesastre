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
- Versión de Minecraft: ¿cuál, y cuántas a la vez?
- ¿Se puede combinar con la mesa de cartografía (clonar la carpeta, bloquearla…)?

## Loaders: Fabric y NeoForge a la vez

Investigado el 2026-12-08. Opciones para publicar el mismo mod en varios loaders:

- **[Architectury](https://docs.architectury.dev/api/):** plugin de Gradle (módulo
  `common` + módulos `fabric` y `neoforge`) y una API común de eventos, registros y red.
  Activo, con versiones para 26.2. Pega: el jugador tiene que instalar Architectury API.
- **[MultiLoader-Template](https://github.com/jaredlll08/MultiLoader-Template):** la misma
  estructura `common` + un módulo por loader, pero sin API intermedia; en cada loader se usa
  su API propia. No añade dependencias para el jugador, a cambio de algo más de código.
- **[Stonecutter](https://codeberg.org/stonecutter/template-multiloader):** mantiene varias
  versiones de Minecraft desde el mismo código. Se combina con lo anterior
  (p. ej. [Stonecraft](https://github.com/meza/Stonecraft) = Stonecutter + Architectury).
- **[Sinytra Connector](https://modrinth.com/mod/connector):** lo instala el jugador para
  cargar mods de Fabric en NeoForge. Sirve de parche, no como soporte oficial.

**Inclinación:** MultiLoader-Template + Stonecutter. El mod es pequeño (un objeto, su render
en la mano izquierda y lógica de mapas), así que la parte específica de cada loader será
mínima y no compensa añadir la dependencia de Architectury API. Si las diferencias entre
loaders molestan, Architectury es la alternativa.
