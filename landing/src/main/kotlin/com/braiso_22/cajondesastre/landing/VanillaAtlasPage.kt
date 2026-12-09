package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Página de presentación del mod de Minecraft Vanilla Atlas.
 * Enlaza al repo de GitHub y muestra un clip corto en bucle de cada mecánica. Los clips
 * los graba el propio mod (`scripts/record-videos.sh` en su repo) y se copian a
 * `static/vanilla-atlas/videos/`, cada uno con un póster `.jpg` del mismo nombre.
 * En español e inglés: ver [Translated] y `landing/DESIGN.md`.
 */

internal const val VANILLA_ATLAS_REPO = "https://github.com/braiso-22/vanilla-atlas"

/** Ruta de la página dentro de cada idioma: `/es/vanilla-atlas`, `/en/vanilla-atlas`. */
internal const val VANILLA_ATLAS_PAGE = "/vanilla-atlas"

/** Un clip del mod: `videos/[name].mp4` y su póster `videos/[name].jpg`. Los clips no se traducen; [alt] sí. */
private class Clip(val name: String, val alt: String)

private class Mechanic(val title: String, val text: String, val clip: Clip)

private class VanillaAtlasTexts(
    val description: String,
    val back: String,
    val status: String,
    val tagline: String,
    val viewCode: String,
    val heroClip: Clip,
    val howItWorks: String,
    val mechanics: List<Mechanic>,
    val principleTitle: String,
    val principle: String,
)

private val vanillaAtlasTexts = Translated(
    es = VanillaAtlasTexts(
        description = "Vanilla Atlas: una carpeta de mapas para Minecraft que llevas en la mano izquierda.",
        back = "← Cajón de sastre",
        status = "En desarrollo · Fabric y NeoForge",
        tagline = "Una carpeta de mapas para la mano izquierda. Te enseña siempre el mapa de donde estás " +
            "y rellena con mapas vacíos lo que aún no has cartografiado.",
        viewCode = "Ver el código en GitHub",
        heroClip = Clip(
            "1-mapa-en-mano",
            "Volando hacia el este: el atlas de la mano izquierda cambia al mapa siguiente y luego dibuja uno nuevo",
        ),
        howItWorks = "Cómo funciona",
        mechanics = listOf(
            Mechanic(
                "Mete los mapas en la carpeta",
                "Pincha los mapas sobre el atlas en el inventario. Los mapas vacíos se guardan aparte " +
                    "y se gastan solos cuando llegas a una zona que todavía no tiene mapa.",
                Clip("2-meter-mapas", "Mapas vacíos y un mapa metidos en el atlas desde el inventario"),
            ),
            Mechanic(
                "La carpeta por dentro",
                "Usa el atlas para abrirlo: ves todos sus mapas, sacas uno con un clic o lo mandas " +
                    "directo al inventario con mayúsculas y clic. Los mapas vacíos tienen su propio hueco.",
                Clip("3-lista-de-mapas", "La lista de mapas del atlas: sacando mapas al inventario"),
            ),
            Mechanic(
                "Cada mapa en su sitio",
                "En el modo mapa los mapas se colocan donde están en el mundo. Arrástralos, " +
                    "acerca y aleja con la rueda y cambia de escala, de 1:1 a 1:16.",
                Clip("4-vista-de-mapa", "El modo mapa del atlas: arrastrando, con zoom y cambiando de escala"),
            ),
            Mechanic(
                "Vaciarla de golpe",
                "Agáchate y usa el atlas: los mapas salen uno a uno, como al vaciar una bolsa.",
                Clip("5-vaciar", "Los mapas saliendo del atlas uno a uno"),
            ),
        ),
        principleTitle = "Cartografía de verdad",
        principle = "Sin minimapa, sin HUD y sin waypoints. Sigue haciendo falta fabricar mapas " +
            "y explorar para tener el mundo cartografiado.",
    ),
    en = VanillaAtlasTexts(
        description = "Vanilla Atlas: a map folder for Minecraft that you carry in your off-hand.",
        back = "← Cajón de sastre",
        status = "In development · Fabric and NeoForge",
        tagline = "A map folder for your off-hand. It always shows the map of where you are " +
            "and fills in what you haven't charted yet with empty maps.",
        viewCode = "View the code on GitHub",
        heroClip = Clip(
            "1-mapa-en-mano",
            "Flying east: the atlas in the off-hand switches to the next map, then draws a new one",
        ),
        howItWorks = "How it works",
        mechanics = listOf(
            Mechanic(
                "Put your maps in the folder",
                "Click maps onto the atlas in your inventory. Empty maps are kept apart " +
                    "and spent on their own when you reach an area that has no map yet.",
                Clip("2-meter-mapas", "Empty maps and a map put into the atlas from the inventory"),
            ),
            Mechanic(
                "Inside the folder",
                "Use the atlas to open it: you see all its maps, take one out with a click or send it " +
                    "straight to your inventory with shift-click. Empty maps have a slot of their own.",
                Clip("3-lista-de-mapas", "The atlas's list of maps: taking maps out to the inventory"),
            ),
            Mechanic(
                "Every map in its place",
                "In map mode the maps are laid out where they are in the world. Drag them around, " +
                    "zoom with the mouse wheel and switch scale, from 1:1 to 1:16.",
                Clip("4-vista-de-mapa", "The atlas's map mode: dragging, zooming and switching scale"),
            ),
            Mechanic(
                "Empty it in one go",
                "Sneak and use the atlas: the maps come out one by one, like emptying a bundle.",
                Clip("5-vaciar", "The maps coming out of the atlas one by one"),
            ),
        ),
        principleTitle = "Real cartography",
        principle = "No minimap, no HUD and no waypoints. You still have to craft maps " +
            "and explore to chart your world.",
    ),
)

internal fun HTML.vanillaAtlasPage(lang: Lang) {
    val t = vanillaAtlasTexts[lang]
    this.lang = lang.code
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        meta(name = "description", content = t.description)
        title("Vanilla Atlas")
        alternateLangs(VANILLA_ATLAS_PAGE)
        link(rel = "stylesheet", href = staticAsset("vanilla-atlas/vanilla-atlas.css"))
    }
    body {
        header("topbar") {
            a(href = lang.path(LANDING_PAGE), classes = "back") { +t.back }
            div("topbar-end") {
                langSwitch(lang, VANILLA_ATLAS_PAGE)
                a(href = VANILLA_ATLAS_REPO, classes = "repo-link") { +"GitHub" }
            }
        }
        main {
            section("hero") {
                p("status") { +t.status }
                h1 { +"Vanilla Atlas" }
                p("tagline") { +t.tagline }
                a(href = VANILLA_ATLAS_REPO, classes = "button") { +t.viewCode }
                clip(t.heroClip, "hero-shot")
            }
            section("mechanics") {
                h2 { +t.howItWorks }
                t.mechanics.forEach { mechanic ->
                    article("mechanic") {
                        div("mechanic-text") {
                            h3 { +mechanic.title }
                            p { +mechanic.text }
                        }
                        clip(mechanic.clip)
                    }
                }
            }
            section("principle") {
                h2 { +t.principleTitle }
                p { +t.principle }
            }
        }
        footer {
            a(href = VANILLA_ATLAS_REPO) { +"github.com/braiso-22/vanilla-atlas" }
        }
    }
}

/** Clip en bucle y sin sonido: `muted` y `playsinline` hacen falta para que arranque solo en móvil. */
private fun FlowContent.clip(clip: Clip, extraClass: String? = null) {
    figure(listOfNotNull("shot", extraClass).joinToString(" ")) {
        video {
            attributes["src"] = staticAsset("vanilla-atlas/videos/${clip.name}.mp4")
            attributes["poster"] = staticAsset("vanilla-atlas/videos/${clip.name}.jpg")
            attributes["aria-label"] = clip.alt
            attributes["preload"] = "metadata"
            autoPlay = true
            attributes["muted"] = ""
            loop = true
            attributes["playsinline"] = ""
        }
    }
}
