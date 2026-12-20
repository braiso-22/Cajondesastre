# Mod de Minecraft: hablar con loros

> Estado: idea con la dirección elegida (2026-12-20). Sin código todavía. Tiene página en el
> cajón de sastre: `/minecraft/talking-parrots` (`landing/.../TalkingParrots.kt`).

## Problema

En vanilla, los loros casi no hacen nada: se domestican con semillas, se te suben al hombro, bailan
cerca de un tocadiscos e imitan a veces el sonido de los mobs hostiles que tienen cerca. No hay
ninguna forma de **hablar** con ellos, aunque en la vida real lo que hace famosos a los loros es
justo eso: repetir lo que oyen.

## Dirección elegida: enseñarle palabras desde una interfaz

Decidido el 2026-12-20:

- **Clic derecho en un loro domesticado** abre una interfaz.
- En la interfaz le **enseñas palabras**. Cada palabra nueva **gasta una semilla de remolacha**
  (una de las semillas con las que se domestica en vanilla).
- También se configura:
  - **Cada cuánto habla.**
  - **Qué dice:** cosas al azar, o **solo lo que le has enseñado**.

```mermaid
flowchart TD
    D[Loro domesticado] -->|clic derecho| UI[Interfaz del loro]
    UI --> E[Enseñar una palabra]
    E -->|gasta 1 semilla de remolacha| W[(Palabras que sabe)]
    UI --> F[Frecuencia: cada cuánto habla]
    UI --> M{Modo}
    M -->|al azar| R[Dice cosas al azar]
    M -->|solo lo enseñado| W
    W --> H[El loro habla]
    R --> H
    F --> H
```

## Mods parecidos

Investigado el 2026-12-20 en Modrinth y CurseForge. La idea de que los loros hablen ya existe, pero
**ninguno tiene interfaz, ni coste por palabra, ni deja elegir la frecuencia o el modo**, y ninguno
es para Fabric y NeoForge en las versiones actuales.

Los que más se parecen:
- [Parrots Talk](https://www.curseforge.com/minecraft/mc-mods/parrots-talk): 1.16.5 y 1.17.1,
  Forge, sin actualizar desde 2021 (unas 2 000 descargas). **Es el más cercano:** aprende del chat
  de texto por repetición y dice más lo que más ha oído. Los salvajes aprenden de cualquiera; los
  domesticados, solo de su dueño. Sin interfaz ni coste; el clic derecho lo calla.
- [Parrot Voice](https://www.curseforge.com/minecraft/mc-mods/parrot-voice): 1.20.1, Forge, de
  diciembre de 2026 (casi sin descargas). Con Simple Voice Chat: graba la voz del dueño (clips de
  hasta 3 s, máximo 3 por loro) y la repite con la voz más aguda cuando alguien se acerca, cada
  10–20 s. Se gestiona por comandos y botones en el chat, sin interfaz.
- [PlasmoParrots](https://modrinth.com/plugin/plasmoparrots): plugin de Paper (26.1–26.3) para
  Plasmo Voice. Repite lo que oye por voz, deformado.

Otros que hacen hablar a los loros sin que les enseñes:
- [Apollo the Parrot](https://modrinth.com/mod/apollo-the-parrot): 26.1–26.3, Fabric. Los loros
  dicen frases del loro Apollo de las redes ("glassk", "it's a bowl"…). Frases fijas, sin enseñar.
- [Educate Your Parrots](https://modrinth.com/mod/educate-your-parrots): 1.21, Fabric. Recuerdan
  los últimos 64 **sonidos** del juego y los repiten al azar (o al hacerles clic sentado), con
  30 s de espera. No son palabras.
- Mods de terror que imitan la voz ([Mimicked](https://modrinth.com/mod/mimicked),
  [Revervox](https://modrinth.com/mod/revervox)): no tienen que ver con loros.

Lo que se puede aprovechar: de Parrots Talk, que un loro domesticado solo aprenda de su dueño y que
el clic derecho sirva para algo; de Parrot Voice, un máximo de palabras por loro y una espera entre
frases para que no sea spam.

## Otras direcciones (sin elegir)

Las que se apuntaron antes de decidir; pueden volver como extras:

- **Repetir el chat:** que oiga lo que escribes cerca y lo repita.
- **Reaccionar a sucesos:** soltar una palabra cuando llega un mob hostil, se hace de noche o vuelves a casa.
- **Hablar por voz:** repetir lo que dices por el micrófono, con voz aguda (necesitaría un mod de chat de voz).
- **Mensajero:** llevar una frase a otro jugador.

## Preguntas abiertas

- **Cómo se le enseña:** ¿escribiendo la palabra en la interfaz o grabándola con la voz?
- **Qué es «al azar»:** ¿palabras de una lista que trae el mod, sus sonidos de vanilla, o mezclar
  las suyas con las enseñadas?
- **Cómo habla:** ¿bocadillo sobre la cabeza, mensaje en el chat, sonido o varias?
- ¿Solo palabras sueltas o frases? ¿Con un límite de largo?
- ¿Cuántas palabras puede saber? ¿Se pueden borrar (y se devuelve la semilla)?
- ¿Solo el dueño puede abrir la interfaz y enseñarle?
- ¿Habla también cuando va en tu hombro?
- Frecuencia: ¿qué rango (de segundos a minutos) y qué valor por defecto?
- En multijugador, ¿hace falta algo contra el spam (frecuencia mínima, solo lo oye quien esté cerca)?
- Versión de Minecraft y loaders: probablemente la misma plantilla que el resto
  (`minecraft-mod-template`).
