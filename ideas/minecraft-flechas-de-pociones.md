# Mod de Minecraft: flechas de pociones en la mesa de flechero

> Estado: prueba en marcha en [`braiso-22/potion-arrows`](https://github.com/braiso-22/potion-arrows) (local: `../potion-arrows`): la flecha de dispersión funciona, sin mesa de flechero. Decisiones en `docs/requisitos/flechas.md` de ese repo.

## Problema

La **mesa de flechero** no sirve para nada en vanilla: solo es un bloque de trabajo para
los aldeanos flecheros. Al hacer clic derecho no abre ninguna interfaz.

Las flechas con efecto de vanilla (flecha + poción persistente en la mesa de crafteo) se
quedan cortas: solo afectan si aciertan a una entidad, con un efecto reducido (1/8 de la
duración), y si fallas la flecha se pierde sin hacer nada.

## Idea original

Darle función a la mesa de flechero: una interfaz donde se **juntan pociones con flechas**.
La flecha se comportaría según dónde impacta:

- **En un jugador o un mob:** como una poción arrojadiza.
- **En el suelo o cualquier otra cosa:** deja una nube de efecto, como el aliento de dragón.

Descartada el 2026-12-11 en favor de la dirección de abajo: así no se puede poner una nube
encima de un mob, ni disparar al suelo junto a un grupo para afectarlos a todos.

## Dirección propuesta: tres tipos de flecha

Decidido el 2026-12-11. El tipo de flecha lo decide **la poción que metes en la mesa**, no
contra qué impacta. Así las flechas copian las pociones de vanilla y se entienden sin
explicarlas:

| En la mesa | Flecha | Al impactar (en lo que sea) |
|---|---|---|
| — (receta vanilla en la mesa de crafteo) | **Flecha con efecto vanilla** | Igual que ahora. No se toca. |
| Flechas + poción arrojadiza | **Flecha de dispersión** | Revienta como una poción arrojadiza: afecta al objetivo y a quien esté cerca. |
| Flechas + poción arrojadiza + **aliento de dragón** | **Flecha de área** | Deja una nube como una poción persistente. |

```mermaid
flowchart TD
    P[Poción arrojadiza] --> M[Mesa de flechero]
    F[Flechas] --> M
    D[Aliento de dragón<br/>hueco de catalizador, opcional] -.-> M
    M -->|sin catalizador| S[Flecha de dispersión]
    M -->|con aliento de dragón| A[Flecha de área]
    S -->|impacta en lo que sea| S2[Efecto de poción arrojadiza<br/>en el objetivo y alrededores]
    A -->|impacta en lo que sea| A2[Nube de efecto<br/>como poción persistente]
    V[Receta vanilla<br/>mesa de crafteo] --> T[Flecha con efecto vanilla<br/>sin cambios]
```

- **Hueco de catalizador con aliento de dragón:** en vanilla es lo que convierte una
  poción arrojadiza en persistente, así que en la mesa hace lo mismo. Además permite
  fabricar flechas de área sin pociones persistentes (ver Matcha abajo).
- **Equilibrio:** **pocas flechas por poción** (p. ej. 4) y que **no se puedan recoger**
  después de impactar, como hace Lingering Tipped Arrows.
- **Coste:** son dos objetos nuevos con su textura (punta tintada según la poción, como
  las vanilla) y probablemente su propia entidad de proyectil.
- Con la vanilla no hay conflicto aunque la receta vanilla también use poción
  persistente: son estaciones distintas.

## Mods parecidos

Investigado el 2026-12-11. Cada mitad de la idea existe por separado, pero **ninguno tiene
flecha de dispersión** (todos mantienen el impacto vanilla en entidades) ni junta las dos
cosas.

La mesa de flechero hace flechas de poción:
- [The Fletching Table Mod](https://modrinth.com/mod/the-fletching-table-mod): 26.3,
  Fabric/NeoForge. Flechas con efecto a partir de cualquier tipo de poción.
- [Better Fletching Tables](https://modrinth.com/mod/bft): 1.21.3, abandonado. 16/32/64
  flechas según poción normal, arrojadiza o persistente.
- [The Fletching Table](https://modrinth.com/mod/thefletchingtable): 1.21.1, NeoForge.
  Igual que el anterior.
- [Fletching Expanded](https://modrinth.com/mod/fletching-expanded): 1.21.1, Fabric.
  Reforma completa con interfaz y flechas nuevas.

La flecha deja una nube:
- [Lingering Tipped Arrows](https://modrinth.com/mod/lingering-tipped-arrows): 26.2,
  Fabric. Nube de unos 8 s; la flecha no se puede recoger.
- [Better Tipped Arrows](https://modrinth.com/mod/better-tipped-arrows): 1.21.1, NeoForge.
- [Lingering Arrows](https://modrinth.com/mod/lingering-arrows): 1.21.9.

## Compatibilidad con Matcha Flavoured

Revisado el 2026-12-11 con el datapack 1.12.10 (la versión «mod» de Modrinth es el mismo
datapack metido en un `.jar`).

- **Sin choque técnico:** Matcha no toca la mesa de flechero ni la receta vanilla de
  flechas con efecto. Sus flechas *nightshade* y *apotropaic* son flechas con efecto
  vanilla y siguen igual.
- **No hay elaboración de pociones:** vacía el combustible del soporte de pociones y quita
  las recetas de sus ingredientes. No hay pociones persistentes por ninguna vía.
- **Sí hay pociones arrojadizas:** comidas arrojadizas que se fabrican con un frasco y se
  apilan de 64 (*pickled red mushrooms*: Veneno II, *bubbling mead*: Velocidad II…) y
  pociones arrojadizas que vende el clérigo.
- **Resultado:** las flechas de dispersión funcionan con esas pociones y las de área
  también, gracias al catalizador de aliento de dragón.
- **Ojo con el equilibrio:** sus comidas son baratas y apilables. Con pocas flechas por
  poción y sin recogerlas no se convierten en munición ilimitada.
- **Alternativa si se quiere respetar el diseño de Matcha** (quitó las pociones a
  propósito): que la mesa solo acepte pociones sin efectos personalizados. Con Matcha
  casi no tendría uso.

## Preguntas abiertas

- ¿Cuántas flechas por poción exactamente?
- ¿Se pueden recoger tras impactar? (inclinación: no)
- ¿Aceptar pociones con efectos personalizados (como las de Matcha) o solo las vanilla?
- ¿Aceptar también pociones normales (bebibles) como entrada, o solo arrojadizas?
- ¿Potencia: duración completa, la de una poción arrojadiza o reducida?
- **Ballesta y dispensador:** ¿funcionan igual?
- **Aspecto:** color de la punta según la poción y partículas en vuelo.
- Versión de Minecraft y loaders: probablemente la misma decisión que en el mod de mapas
  (MultiLoader-Template + Stonecutter, ver `minecraft-carpeta-de-mapas.md`).
