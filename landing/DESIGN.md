# Landing — diseño de la internacionalización (i18n)

Las páginas HTML del módulo `landing` (generadas con kotlinx-html) en **español e inglés**.

> **Estado**: implementado (`I18n.kt`, `LandingPage.kt`, `VanillaAtlasPage.kt`, `LandingRoutes.kt`).
> **Cambio posterior (2026-12-14)**: los mods de Minecraft tienen una página general, `/{lang}/minecraft`, y cada uno
> su detalle en `/{lang}/minecraft/{slug}` (`MinecraftPage.kt`, `ModPage.kt` y un fichero de textos por mod).
> `/{lang}/vanilla-atlas` redirige (301) a `/{lang}/minecraft/vanilla-atlas`. Donde abajo pone `/vanilla-atlas`, léase eso.
> Los `hreflang` usan rutas relativas a la raíz (`/en/vanilla-atlas`): Google pide URLs completas, pero el servidor
> no conoce su dominio público detrás del proxy. Si importa el SEO, hay que añadir el dominio en configuración. Hoy todas las páginas llevan `lang = "es"` y los textos
> están escritos en el propio código Kotlin (`LandingPage.kt`, `VanillaAtlasPage.kt`, `M90Page.kt`).

## Alcance

| Ruta | ¿Se traduce? | Por qué |
|---|---|---|
| `/` (landing) | Sí | |
| `/vanilla-atlas` | Sí | Es la que más lo necesita: su público de Minecraft habla sobre todo inglés |
| `/m90` | **No** (propuesta) | Es una réplica de metronoventa.com/es: su contenido es el de esa web, que ya tiene sus propios idiomas (GL/ES) |
| `/game` | No | App de React aparte: su i18n, si llega, es otro diseño |
| `/api/*` | No | No es HTML |
| `/static/*` | No | CSS, JS, vídeos y pósters valen para los dos idiomas (los clips ya muestran el juego en inglés) |

## Investigación: librerías de i18n para Kotlin

No hay *la* librería estándar. kotlinx-html no trae nada, y Ktor solo trae un plugin pequeño.
Lo que más se parece a los *string resources* de Android en KMP son los recursos de Compose Multiplatform.

| Opción | Qué es | Cómo se elige el idioma | Encaje aquí |
|---|---|---|---|
| **Compose Multiplatform resources** (JetBrains) | Lo de "string resources" de KMP: `composeResources/values/strings.xml`, `values-en/…`, y un `Res.string.x` generado. Fuera de Compose se lee con `suspend fun getString(res)` | Con un `ResourceEnvironment` que sale del idioma **del sistema**. Para cambiarlo, la documentación usa `Locale.setDefault`, que es **global** | ❌ En un servidor cada petición puede pedir un idioma distinto a la vez: un idioma global da respuestas en el idioma equivocado. Además pide el plugin de Compose, está pensado para UI y el uso *headless* es un tema abierto (CMP-8068). No he comprobado si funciona en un módulo `kotlin("jvm")` sin multiplataforma |
| **moko-resources** (IceRock) | La alternativa clásica a la anterior: también usa `strings.xml` y un objeto `MR` generado, y tiene target JVM. Versión 0.27.1 (sep 2026) | No he comprobado si deja elegir el idioma en cada llamada | ⚠️ Pide el plugin multiplataforma. Está pensada para apps móviles |
| **`ktor-server-i18n`** (oficial de Ktor) | `install(I18n) { availableLanguages; defaultLanguage }` y `call.i18n("clave")`, que lee `messages/messages*.properties`. Va por la misma versión que el proyecto (3.6.2) | Solo con el idioma que pide la petición (`call.locale`, sacado de `Accept-Language`). No tiene un hook para sacarlo de la URL | ⚠️ Las claves son strings (`@PropertyKey` solo lo comprueba IntelliJ, no el compilador) y no admite argumentos. Choca con poner el idioma en la URL |
| **i18n4k** | Ficheros `.properties` → objetos Kotlin generados (`MyMessages.sayHello("x")`). 112 ★, 0.11.2 (abr 2026) | **Global** (`i18n4kConfig.locale = …`) | ❌ El mismo problema del idioma global en un servidor. Avisa de que su API no es estable |
| **Patois** | YAML → `AppStrings` tipados y un enum `AppLocale`. Tiene un plugin para Ktor (`call.strings`) que elige el idioma por petición y deja cambiar cómo se saca | Por llamada (`AppLocale.EN.toStrings()`) | Es la que mejor encaja en lo técnico, pero es muy inmadura: 3 ★ y versiones 0.1.x |
| **`ResourceBundle` del JDK** | `messages_es.properties` + `ResourceBundle.getBundle("messages", locale)` + `MessageFormat`. Sin dependencias | Con un `Locale` explícito en cada llamada | ✅ Funciona, pero las claves son strings y no queda bien para listas (las mecánicas, las páginas) |
| **Textos tipados en Kotlin** (sin librería) | Una clase de textos por página y una instancia por idioma | Por llamada: el idioma es un parámetro | ✅ Es la propuesta (abajo) |

**Conclusión:** las librerías "de recursos" (Compose, moko, i18n4k) están pensadas para una app con **un idioma
a la vez**: el del usuario del dispositivo. Un servidor responde **a la vez** en varios idiomas, así que necesita que el
idioma vaya en cada llamada. Eso solo lo hacen bien `ResourceBundle` y los textos tipados. Con dos idiomas y
cuatro páginas, lo tipado sale gratis y el compilador comprueba que no falte ninguna traducción.

## Propuesta

### 1. El idioma va en la URL

```
/es                  /en                  ← landing
/es/vanilla-atlas    /en/vanilla-atlas
```

- Cada idioma tiene su propio enlace para compartir, y los buscadores indexan los dos.
- Las rutas sin prefijo (`/`, `/vanilla-atlas`) siguen existiendo: **redirigen** (302) al idioma de la cookie `lang`
  si existe y, si no, al que pide el navegador en `Accept-Language`, con `Vary: Accept-Language, Cookie`. Si no pide
  ni `es` ni `en`, van a **inglés** (decisión B).
- Cada respuesta de `/{lang}/…` guarda ese idioma en la cookie `lang` (decisión C): quien cambia de idioma con el
  selector lo mantiene la próxima vez que entre por una URL sin prefijo.
- Así no se rompe ningún enlace que ya exista.

```mermaid
sequenceDiagram
    actor B as Navegador
    participant K as Ktor (landingRoutes)
    B->>K: GET /vanilla-atlas<br/>Accept-Language: en-GB,en;q=0.9 (sin cookie)
    K->>K: cookie lang? no → Lang.negotiate(acceptLanguageItems) → EN
    K-->>B: 302 Location: /en/vanilla-atlas<br/>Vary: Accept-Language, Cookie
    B->>K: GET /en/vanilla-atlas
    K->>K: Lang.fromCode("en") → EN<br/>vanillaAtlasTexts[EN]
    K-->>B: 200 <html lang="en"> …<br/>Set-Cookie: lang=en
    B->>K: clic en el selector: GET /es/vanilla-atlas
    K-->>B: 200 <html lang="es"> …<br/>Set-Cookie: lang=es
    B->>K: otro día: GET /vanilla-atlas (cookie lang=es)
    K-->>B: 302 Location: /es/vanilla-atlas
    Note over B,K: Un código que no existe (/fr/vanilla-atlas) → 404
```

### 2. `Lang` y `Translated<T>`

```mermaid
classDiagram
    class Lang {
        <<enum>>
        ES
        EN
        +code: String
        +fromCode(code: String) Lang?
        +negotiate(accepted: List~HeaderValue~) Lang
    }
    class Translated~T~ {
        +es: T
        +en: T
        +get(lang: Lang) T
    }
    class CommonTexts {
        +siteName: String
        +switchTo: String
    }
    class LandingTexts {
        +tagline: String
        +pages: List~Page~
        +features: List~Feature~
    }
    class VanillaAtlasTexts {
        +tagline: String
        +heroClipAlt: String
        +mechanics: List~Mechanic~
        +principle: String
    }
    Translated~T~ ..> Lang : get(lang)
    Translated~T~ o-- CommonTexts
    Translated~T~ o-- LandingTexts
    Translated~T~ o-- VanillaAtlasTexts
```

```kotlin
internal enum class Lang(val code: String) { ES("es"), EN("en") }

/** Un valor en cada idioma. El constructor pide todos: si se añade un idioma, no compila hasta traducirlo todo. */
internal class Translated<T>(val es: T, val en: T) {
    operator fun get(lang: Lang): T = when (lang) { Lang.ES -> es; Lang.EN -> en }
}

internal val vanillaAtlasTexts = Translated(
    es = VanillaAtlasTexts(tagline = "Una carpeta de mapas para la mano izquierda…", /* … */),
    en = VanillaAtlasTexts(tagline = "A map folder for your off-hand…", /* … */),
)

internal fun HTML.vanillaAtlasPage(lang: Lang) {
    val t = vanillaAtlasTexts[lang]
    this.lang = lang.code
    // …
}
```

- **Lo que no se traduce se queda fuera de los textos**: URL del repo, nombres propios ("Vanilla Atlas", "Cenital").
  Los clips tampoco se traducen; cada `Mechanic` guarda el nombre de su clip (decisión D).
- Cada página guarda sus textos junto a ella (`VanillaAtlasTexts` en `VanillaAtlasPage.kt`). Lo común
  (`CommonTexts`: el selector de idioma, "← Cajón de sastre") va en un fichero `I18n.kt` con `Lang` y `Translated`.

### 3. En cada página

- `<html lang="…">` con el idioma de la página.
- En el `<head>`, `<link rel="alternate" hreflang="es|en|x-default">`. `x-default` apunta a la URL sin prefijo,
  la que redirige.
- En la cabecera, un **selector**: un enlace a la misma página en el otro idioma (`ES · EN`, con el actual marcado).
- Los enlaces internos llevan el prefijo del idioma actual (`/en` → `/en/vanilla-atlas`). Los que no se traducen
  (`/game`, `/m90`, `/api/hello`) no lo llevan.

### 4. Rutas

```mermaid
flowchart TD
    R["GET /{path}"] --> P{"¿el primer segmento<br/>es un código de Lang?"}
    P -- "es / en" --> PAGE["página con ese Lang + Set-Cookie lang<br/>(404 si la página no existe)"]
    P -- "no" --> T{"¿es una página traducible?<br/>( / , /vanilla-atlas )"}
    T -- "sí" --> N["cookie lang, si no Lang.negotiate(Accept-Language),<br/>si no EN → 302 /{lang}/{path}"]
    T -- "no" --> O["/m90, /static, /game, /api…<br/>igual que hoy"]
```

```kotlin
fun Route.landingRoutes() {
    for (lang in Lang.entries) route("/${lang.code}") {
        get { call.respondHtml { landingPage(lang) } }
        get("/vanilla-atlas") { call.respondHtml { vanillaAtlasPage(lang) } }
    }
    get("/") { call.redirectToLang("") }
    get("/vanilla-atlas") { call.redirectToLang("/vanilla-atlas") }
    get("/m90") { call.respondHtml { m90Page() } }
    // /static como ahora
}
```

`Lang.negotiate` usa `call.request.acceptLanguageItems()` de Ktor, que ya devuelve los idiomas ordenados por `q`.
No hace falta ninguna dependencia nueva.

### 5. Tests

- `/es/…` y `/en/…` responden 200 con `lang` correcto y un texto propio de cada idioma.
- `/` y `/vanilla-atlas` redirigen según `Accept-Language` (`en-GB` → `/en`, `es-ES` → `/es`, `fr`/sin cabecera → `/en`).
- La cookie `lang` gana a `Accept-Language`, y `/{lang}/…` la fija.
- `/fr/vanilla-atlas` → 404.
- Cada página enlaza su versión en el otro idioma (selector y `hreflang`).

## Decisiones

Respondidas el 2026-12-09:

| | Pregunta | Decisión |
|---|---|---|
| **A** | ¿Cómo se guardan y se resuelven los textos? | **Textos tipados en Kotlin** (`Translated<T>`). Primero se eligió `ktor-server-i18n`, pero no admite el idioma en la URL ni la cookie (ver abajo) |
| **B** | Idioma por defecto si el navegador no pide `es` ni `en` | **Inglés** |
| **C** | ¿Recordar el idioma elegido con una cookie? | **Sí**: al entrar en `/{lang}/…` se guarda `lang` en una cookie, y la redirección desde las rutas sin prefijo la mira antes que `Accept-Language` |
| **D** | En Vanilla Atlas, ¿cómo se emparejan clips y textos? | Los clips no se traducen (el juego sale en inglés y da igual). Cada `Mechanic` de los textos guarda el nombre de su clip (`"2-meter-mapas"`), así que el orden puede cambiar sin descuadrarse |
| **E** | ¿`/m90` se queda fuera? | **Sí** |
| **F** | ¿Dónde va el selector? | Una función común `FlowContent.langSwitch(lang, path)` que cada página coloca en su cabecera |

### Por qué no `ktor-server-i18n`

He leído el código de `ktor-server-i18n` 3.6.2 (`I18n.kt`, unas 100 líneas):

- En cada petición (`onCall`) elige el idioma **solo** con `Accept-Language`: el primero que esté **literalmente** en
  `availableLanguages`. No hay forma de pasarle el idioma de la URL ni de una cookie, y las claves de los
  atributos donde guarda el idioma son privadas, así que tampoco se pueden sobrescribir.
- La comparación es exacta: `en-GB` no casa con `en`. Funciona porque los navegadores suelen mandar también `en`
  (`en-GB,en;q=0.9`), pero no siempre.
- Carga `ResourceBundle.getBundle("messages.messages", locale)`, es decir, `messages/messages_es.properties`
  y `messages/messages_en.properties`, y traduce con `call.i18n("clave")`, que **solo recibe la clave** (no admite
  argumentos).
- Añade la cabecera `Content-Language` a la respuesta.

Con el plugin tal cual, cada página tendría **una sola URL** cuyo idioma decide el navegador, sin selector ni cookie.
Eso contradice C y la propuesta 1. Usar sus mismos `.properties` sin el plugin también era posible, pero se prefirieron
los textos tipados.
