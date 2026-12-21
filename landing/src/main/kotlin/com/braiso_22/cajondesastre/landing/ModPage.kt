package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Página de detalle de un mod de Minecraft (o de la plantilla): `/{lang}/minecraft/[Mod.slug]`. La usa también
 * Flights, que cuelga de la raíz ([Mod.parent] vacío) y enlaza a su app en vez de a su código ([Mod.app]).
 * Todas comparten estructura y estilo (`static/minecraft/minecraft.css`); cada una solo
 * cambia sus textos, sus secciones y el color de acento (`body.mod-[Mod.slug]` en el CSS).
 * Los clips de cada mod viven en `static/minecraft/[Mod.slug]/videos/`, cada uno con un
 * póster `.jpg` del mismo nombre.
 */
internal class Mod(
    /** Segmento de la URL y nombre de la carpeta de sus clips. */
    val slug: String,
    val repo: String?,
    val texts: Translated<ModTexts>,
    /** Dónde cuelga la página: los mods en `/minecraft`; [LANDING_PAGE] para colgar de la raíz. */
    val parent: String = MINECRAFT_PAGE,
    /** URL de la app en marcha, si la hay: la página enseña un botón para abrirla. */
    val app: String? = null,
) {
    /** Ruta dentro de cada idioma: `/minecraft/vanilla-atlas`. */
    val page get() = "$parent/$slug"

    fun clipPath(clip: Clip, extension: String) = "minecraft/$slug/videos/${clip.name}.$extension"
}

internal class ModTexts(
    val name: String,
    /** Una frase: la tarjeta del listado y la `meta description`. */
    val summary: String,
    val status: String,
    val tagline: String,
    val heroClip: Clip? = null,
    val sections: List<ModSection>,
) {
    /** La imagen de la tarjeta del listado: el clip principal o, si no hay, el primero de las secciones. */
    val cover: Clip?
        get() = heroClip ?: sections.filterIsInstance<ModSection.Mechanics>().flatMap { it.items }.firstOrNull()?.clip
}

/** Un clip del mod: `videos/[name].mp4` y su póster `videos/[name].jpg`. Los clips no se traducen; [alt] sí. */
internal class Clip(val name: String, val alt: String)

internal class Mechanic(val title: String, val text: String, val clip: Clip)

internal class Point(val title: String, val text: String)

internal sealed interface ModSection {
    val title: String

    /** Mecánicas con su clip, alternando texto e imagen. */
    class Mechanics(override val title: String, val items: List<Mechanic>) : ModSection

    /** Tarjetas de texto sin clip. */
    class Points(override val title: String, val items: List<Point>) : ModSection

    class Table(
        override val title: String,
        val head: List<String>,
        val rows: List<List<String>>,
        val note: String? = null,
    ) : ModSection

    /** Un párrafo corto y centrado. */
    class Note(override val title: String, val text: String) : ModSection
}

private val modPageTexts = Translated(
    es = ModPageTexts(
        back = "← Mods de Minecraft", home = "← Cajón de sastre", viewCode = "Ver el código en GitHub",
        openApp = "Abrir la app",
    ),
    en = ModPageTexts(
        back = "← Minecraft mods", home = "← Cajón de sastre", viewCode = "View the code on GitHub",
        openApp = "Open the app",
    ),
)

private class ModPageTexts(val back: String, val home: String, val viewCode: String, val openApp: String)

internal fun HTML.modPage(lang: Lang, mod: Mod) {
    val t = mod.texts[lang]
    val common = modPageTexts[lang]
    this.lang = lang.code
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        meta(name = "description", content = "${t.name}: ${t.summary}")
        title(t.name)
        alternateLangs(mod.page)
        link(rel = "stylesheet", href = staticAsset(MINECRAFT_CSS))
    }
    body("mod-${mod.slug}") {
        header("topbar") {
            if (mod.parent == MINECRAFT_PAGE) {
                a(href = lang.path(MINECRAFT_PAGE), classes = "back") { +common.back }
            } else {
                a(href = lang.path(mod.parent), classes = "back") { +common.home }
            }
            div("topbar-end") {
                langSwitch(lang, mod.page)
                mod.repo?.let { a(href = it, classes = "repo-link") { +"GitHub" } }
            }
        }
        main {
            section("hero") {
                p("status") { +t.status }
                h1 { +t.name }
                p("tagline") { +t.tagline }
                mod.repo?.let { a(href = it, classes = "button") { +common.viewCode } }
                mod.app?.let { a(href = it, classes = "button") { +common.openApp } }
                t.heroClip?.let { clip(mod, it, "hero-shot") }
            }
            t.sections.forEach { section -> modSection(mod, section) }
        }
        mod.repo?.let { repo ->
            footer { a(href = repo) { +repo.removePrefix("https://") } }
        }
    }
}

private fun FlowContent.modSection(mod: Mod, section: ModSection) = when (section) {
    is ModSection.Mechanics -> section("mechanics") {
        h2 { +section.title }
        section.items.forEach { mechanic ->
            article("mechanic") {
                div("mechanic-text") {
                    h3 { +mechanic.title }
                    p { +mechanic.text }
                }
                clip(mod, mechanic.clip)
            }
        }
    }
    is ModSection.Points -> section("points") {
        h2 { +section.title }
        div("point-grid") {
            section.items.forEach { point ->
                article("point") {
                    h3 { +point.title }
                    p { +point.text }
                }
            }
        }
    }
    is ModSection.Table -> section("table-section") {
        h2 { +section.title }
        div("table-wrap") {
            table {
                thead { tr { section.head.forEach { th { +it } } } }
                tbody { section.rows.forEach { row -> tr { row.forEach { td { +it } } } } }
            }
        }
        section.note?.let { p("table-note") { +it } }
    }
    is ModSection.Note -> section("principle") {
        h2 { +section.title }
        p { +section.text }
    }
}

/** Clip en bucle y sin sonido: `muted` y `playsinline` hacen falta para que arranque solo en móvil. */
private fun FlowContent.clip(mod: Mod, clip: Clip, extraClass: String? = null) {
    figure(listOfNotNull("shot", extraClass).joinToString(" ")) {
        video {
            attributes["src"] = staticAsset(mod.clipPath(clip, "mp4"))
            attributes["poster"] = staticAsset(mod.clipPath(clip, "jpg"))
            attributes["aria-label"] = clip.alt
            attributes["preload"] = "metadata"
            autoPlay = true
            attributes["muted"] = ""
            loop = true
            attributes["playsinline"] = ""
        }
    }
}
