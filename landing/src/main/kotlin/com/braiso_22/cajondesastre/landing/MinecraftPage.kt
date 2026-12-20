package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Página general de los mods de Minecraft: `/{lang}/minecraft`. Lista los mods y la plantilla;
 * cada uno tiene su página de detalle en `/{lang}/minecraft/{slug}` (ver [modPage]).
 */
internal const val MINECRAFT_PAGE = "/minecraft"

internal const val MINECRAFT_CSS = "minecraft/minecraft.css"

private const val GITHUB_PROFILE = "https://github.com/braiso-22"

/** Los mods, en el orden del listado. */
internal val minecraftMods = listOf(vanillaAtlas, mixedMeals, dosVacas, potionArrows, talkingParrots)

/** Todo lo que tiene página de detalle: los mods y la plantilla. */
internal val minecraftPages = minecraftMods + modTemplate

private class MinecraftTexts(
    val title: String,
    val description: String,
    val back: String,
    val tagline: String,
    val modsTitle: String,
    val toolingTitle: String,
    val tooling: String,
)

private val minecraftTexts = Translated(
    es = MinecraftTexts(
        title = "Mods de Minecraft",
        description = "Los mods de Minecraft que hago en mi tiempo libre, para Fabric y NeoForge.",
        back = "← Cajón de sastre",
        tagline = "En mi tiempo libre hago mods de Minecraft: cosas pequeñas que echo en falta mientras juego " +
            "y que podrían venir de serie. Todos en Kotlin, para Fabric y NeoForge.",
        modsTitle = "Mods",
        toolingTitle = "Cómo los hago",
        tooling = "Todos salen de la misma plantilla, así que cada mod nuevo empieza ya con tests, " +
            "todas las versiones y la publicación en Modrinth resueltas.",
    ),
    en = MinecraftTexts(
        title = "Minecraft mods",
        description = "The Minecraft mods I make in my spare time, for Fabric and NeoForge.",
        back = "← Cajón de sastre",
        tagline = "In my spare time I make Minecraft mods: small things I miss while playing that could " +
            "have shipped with the game. All in Kotlin, for Fabric and NeoForge.",
        modsTitle = "Mods",
        toolingTitle = "How I make them",
        tooling = "They all come from the same template, so every new mod starts with tests, " +
            "every version and Modrinth releases already sorted out.",
    ),
)

internal fun HTML.minecraftPage(lang: Lang) {
    val t = minecraftTexts[lang]
    this.lang = lang.code
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        meta(name = "description", content = t.description)
        title(t.title)
        alternateLangs(MINECRAFT_PAGE)
        link(rel = "stylesheet", href = staticAsset(MINECRAFT_CSS))
    }
    body("minecraft-hub") {
        header("topbar") {
            a(href = lang.path(LANDING_PAGE), classes = "back") { +t.back }
            div("topbar-end") {
                langSwitch(lang, MINECRAFT_PAGE)
                a(href = GITHUB_PROFILE, classes = "repo-link") { +"GitHub" }
            }
        }
        main {
            section("hero") {
                h1 { +t.title }
                p("tagline") { +t.tagline }
            }
            section("mod-list") {
                h2 { +t.modsTitle }
                ul("mod-cards") {
                    minecraftMods.forEach { mod -> li { modCard(lang, mod) } }
                }
            }
            section("mod-list tooling") {
                h2 { +t.toolingTitle }
                p("section-intro") { +t.tooling }
                ul("mod-cards") {
                    li { modCard(lang, modTemplate) }
                }
            }
        }
        footer {
            a(href = GITHUB_PROFILE) { +GITHUB_PROFILE.removePrefix("https://") }
        }
    }
}

/** Tarjeta de un mod: póster de su primer clip (si tiene), nombre, estado y resumen. */
private fun FlowContent.modCard(lang: Lang, mod: Mod) {
    val t = mod.texts[lang]
    a(href = lang.path(mod.page), classes = "mod-card mod-${mod.slug}") {
        val cover = t.cover
        if (cover != null) {
            img(src = staticAsset(mod.clipPath(cover, "jpg")), alt = "", classes = "mod-cover") {
                attributes["loading"] = "lazy"
            }
        } else {
            div("mod-cover mod-cover-empty") { +t.name }
        }
        div("mod-card-text") {
            span("status") { +t.status }
            strong { +t.name }
            span("description") { +t.summary }
        }
    }
}
