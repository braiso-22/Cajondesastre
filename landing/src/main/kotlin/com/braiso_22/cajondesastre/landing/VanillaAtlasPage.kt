package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Página de presentación del mod de Minecraft Vanilla Atlas.
 * Enlaza al repo de GitHub y muestra capturas de cada mecánica. Mientras no haya
 * capturas, cada hueco se pinta como un marcador con la descripción de lo que irá ahí.
 */

internal const val VANILLA_ATLAS_REPO = "https://github.com/braiso-22/vanilla-atlas"

/**
 * Una captura del mod. [file] es la ruta dentro de `static/vanilla-atlas/`;
 * `null` mientras la captura no exista.
 */
private class Screenshot(val alt: String, val file: String? = null)

private class Mechanic(val title: String, val text: String, val screenshot: Screenshot)

private val heroShot = Screenshot("El atlas en la mano izquierda mostrando el mapa de la zona")

private val mechanics = listOf(
    Mechanic(
        "Siempre el mapa de donde estás",
        "Lleva el atlas en la mano izquierda y muestra el mapa más cercano a tu posición. " +
            "Al cruzar de un mapa a otro cambia solo: no hay que buscar ni elegir.",
        Screenshot("El atlas cambiando de mapa al cruzar un borde"),
    ),
    Mechanic(
        "Los mapas vacíos se rellenan solos",
        "Mete mapas vacíos en el atlas y se gastan a medida que exploras, " +
            "cubriendo las zonas que todavía no tienen mapa.",
        Screenshot("Un mapa vacío convirtiéndose en el mapa de una zona nueva"),
    ),
    Mechanic(
        "Cartografía de verdad",
        "Sin minimapa, sin HUD y sin waypoints. Sigue haciendo falta fabricar mapas " +
            "y explorar para tener el mundo cartografiado.",
        Screenshot("El contenido del atlas: los mapas que llevas guardados"),
    ),
)

internal fun HTML.vanillaAtlasPage() {
    lang = "es"
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        meta(name = "description", content = "Vanilla Atlas: una carpeta de mapas para Minecraft que llevas en la mano izquierda.")
        title("Vanilla Atlas")
        link(rel = "stylesheet", href = staticAsset("vanilla-atlas/vanilla-atlas.css"))
    }
    body {
        header("topbar") {
            a(href = "/", classes = "back") { +"← Cajón de sastre" }
            a(href = VANILLA_ATLAS_REPO, classes = "repo-link") { +"GitHub" }
        }
        main {
            section("hero") {
                p("status") { +"En desarrollo · Fabric y NeoForge" }
                h1 { +"Vanilla Atlas" }
                p("tagline") {
                    +"Una carpeta de mapas para la mano izquierda. Te enseña siempre el mapa de donde estás "
                    +"y rellena con mapas vacíos lo que aún no has cartografiado."
                }
                a(href = VANILLA_ATLAS_REPO, classes = "button") { +"Ver el código en GitHub" }
                screenshot(heroShot, "hero-shot")
            }
            section("mechanics") {
                h2 { +"Cómo funciona" }
                mechanics.forEach { mechanic ->
                    article("mechanic") {
                        div("mechanic-text") {
                            h3 { +mechanic.title }
                            p { +mechanic.text }
                        }
                        screenshot(mechanic.screenshot)
                    }
                }
            }
        }
        footer {
            a(href = VANILLA_ATLAS_REPO) { +"github.com/braiso-22/vanilla-atlas" }
        }
    }
}

private fun FlowContent.screenshot(shot: Screenshot, extraClass: String? = null) {
    figure(listOfNotNull("shot", extraClass).joinToString(" ")) {
        val file = shot.file
        if (file == null) {
            div("shot-pending") {
                span("shot-pending-label") { +"Captura pendiente" }
                span { +shot.alt }
            }
        } else {
            img(src = staticAsset("vanilla-atlas/$file"), alt = shot.alt) {
                attributes["loading"] = "lazy"
            }
        }
    }
}
