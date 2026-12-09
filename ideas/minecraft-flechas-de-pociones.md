# Mod de Minecraft: flechas de pociones en la mesa de flechero

> Estado: idea. Sin diseño ni código todavía.

## Problema

La **mesa de flechero** no sirve para nada en vanilla: solo es un bloque de trabajo para
los aldeanos flecheros. Al hacer clic derecho no abre ninguna interfaz.

Las flechas con efecto de vanilla (flecha + poción persistente en la mesa de crafteo) se
quedan cortas: solo afectan si aciertan a una entidad, con un efecto reducido (1/8 de la
duración), y si fallas la flecha se pierde sin hacer nada.

## Idea

Darle función a la mesa de flechero: una interfaz donde se **juntan pociones con flechas**
para hacer **flechas de poción**. Al dispararlas se comportan según dónde impactan:

- **Impacta a un jugador o un mob:** se aplica como una **poción arrojadiza** (splash)
  sobre él y quienes estén cerca.
- **Impacta el suelo, una pared o cualquier cosa que no sea un mob:** deja una **nube de
  efecto en la zona**, como las pociones persistentes o el aliento de dragón.

```mermaid
flowchart TD
    A[Mesa de flechero] -->|flechas + poción| B[Flecha de poción]
    B -->|se dispara| C{¿Contra qué impacta?}
    C -->|jugador o mob| D[Efecto como poción arrojadiza<br/>sobre el objetivo y alrededores]
    C -->|bloque u otra cosa| E[Nube de efecto en la zona<br/>como poción persistente]
```

## Preguntas abiertas

- **Interfaz de la mesa:** ¿qué huecos tiene? (flechas, poción, ¿algún catalizador?)
  ¿Cuántas flechas salen por poción?
- **Tipo de poción de entrada:** ¿vale cualquier poción (normal, arrojadiza, persistente)
  o depende del tipo? Por ejemplo, persistente → nube más grande o más larga.
- **Potencia:** ¿duración completa, la de una poción arrojadiza o reducida? Con muchas
  flechas por poción puede quedar demasiado fuerte en PvP.
- **Convivencia con las flechas con efecto de vanilla:** ¿se sustituyen, se mantienen
  las dos, o la mesa de flechero también puede hacer las de vanilla?
- **Otras entidades:** barcos, vagonetas, soportes de armadura, marcos… ¿cuentan como
  "no mob" y crean nube?
- **Flechas en el suelo:** ¿se pueden recoger después de crear la nube o se consumen?
- **Ballesta y dispensador:** ¿funcionan igual? ¿Y las flechas con fuegos artificiales?
- **Aspecto:** color de la punta según la poción (como las de vanilla) y partículas en
  vuelo.
- Versión de Minecraft y loaders: probablemente la misma decisión que en el mod de mapas
  (MultiLoader-Template + Stonecutter, ver `minecraft-carpeta-de-mapas.md`).
