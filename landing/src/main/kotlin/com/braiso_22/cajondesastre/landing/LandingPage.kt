package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

private val styles = """
    :root { color-scheme: light dark; --accent: #7f52ff; }
    * { box-sizing: border-box; }
    body {
        margin: 0;
        font-family: system-ui, -apple-system, "Segoe UI", Roboto, sans-serif;
        line-height: 1.6;
        background: Canvas;
        color: CanvasText;
    }
    header, main, footer { max-width: 960px; margin: 0 auto; padding: 0 1.5rem; }
    header { display: flex; justify-content: space-between; align-items: center; padding-top: 1.5rem; }
    header .logo { font-weight: 700; font-size: 1.25rem; }
    header nav a { margin-left: 1.25rem; color: inherit; text-decoration: none; opacity: .8; }
    header nav a:hover { opacity: 1; }
    .hero { padding: 5rem 0 3rem; text-align: center; }
    .hero h1 { font-size: clamp(2.25rem, 6vw, 3.5rem); margin: 0 0 1rem; line-height: 1.1; }
    .hero p { font-size: 1.2rem; opacity: .8; max-width: 40rem; margin: 0 auto 2rem; }
    .button {
        display: inline-block; padding: .8rem 1.6rem; border-radius: .5rem;
        background: var(--accent); color: #fff; text-decoration: none; font-weight: 600;
    }
    .features { display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 1.25rem; padding: 2rem 0 4rem; }
    .feature { border: 1px solid color-mix(in srgb, CanvasText 15%, transparent); border-radius: .75rem; padding: 1.5rem; }
    .feature h3 { margin-top: 0; }
    .pages { padding: 1rem 0 2rem; }
    .pages h2 { margin: 0 0 1rem; }
    .pages ul { list-style: none; margin: 0; padding: 0; display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 1.25rem; }
    .pages a {
        display: block; height: 100%; padding: 1.5rem; border-radius: .75rem; color: inherit; text-decoration: none;
        border: 1px solid color-mix(in srgb, var(--accent) 45%, transparent);
        transition: border-color .15s, transform .15s;
    }
    .pages a:hover { border-color: var(--accent); transform: translateY(-2px); }
    .pages strong { display: block; font-size: 1.15rem; margin-bottom: .35rem; }
    .pages code { font-size: .85rem; opacity: .6; }
    .pages .description { display: block; margin-top: .5rem; opacity: .8; }
    footer { padding: 2rem 1.5rem; opacity: .6; font-size: .9rem; text-align: center; }
    .lang-switch { margin-left: 1.25rem; display: inline-flex; gap: .5rem; font-size: .9rem; }
    header nav .lang-switch a { margin-left: 0; }
    .lang-switch .current { font-weight: 700; }
""".trimIndent()

/** Ruta de la landing dentro de cada idioma: `/es`, `/en`. */
internal const val LANDING_PAGE = ""

/**
 * Las demás páginas del sitio: se listan en el menú y en la sección "Páginas".
 * Si [translated], [path] no lleva idioma y el enlace se hace al del idioma actual.
 */
private class Page(val name: String, val path: String, val description: String, val translated: Boolean = false) {
    fun href(lang: Lang) = if (translated) lang.path(path) else path
}

private class Feature(val title: String, val description: String)

private class LandingTexts(
    val tagline: String,
    val intro: String,
    val discover: String,
    val pagesTitle: String,
    val pagesAnchor: String,
    val pages: List<Page>,
    val features: List<Feature>,
)

private val landingTexts = Translated(
    es = LandingTexts(
        tagline = "Un poco de todo, bien ordenado",
        intro = "Proyecto Kotlin Multiplatform con servidor Ktor y aplicación web.",
        discover = "Descubrir",
        pagesTitle = "Páginas",
        pagesAnchor = "paginas",
        pages = listOf(
            Page("Cenital", "/game", "El juego: front en React sobre la lógica compartida en Kotlin."),
            Page("Metronoventa", "/m90", "Réplica de metronoventa.com con intro de precinto animada."),
            Page("Mods de Minecraft", MINECRAFT_PAGE, "Los mods que hago en mi tiempo libre: Vanilla Atlas, Mixed Meals y los que vienen.", translated = true),
            Page("Flights", FLIGHTS_PAGE, "Planificación de vuelos de una aerolínea, modelada con DDD y Event Storming.", translated = true),
            Page("API", "/api/hello", "Endpoint de prueba del servidor Ktor."),
        ),
        features = listOf(
            Feature("Kotlin Multiplatform", "Lógica compartida entre servidor y web desde un único código base."),
            Feature("Servidor Ktor", "Backend ligero y asíncrono, con la API bajo el prefijo /api."),
            Feature("HTML tipado", "Esta página se genera en el servidor con kotlinx-html, sin plantillas."),
        ),
    ),
    en = LandingTexts(
        tagline = "A bit of everything, neatly arranged",
        intro = "A Kotlin Multiplatform project with a Ktor server and a web app.",
        discover = "Explore",
        pagesTitle = "Pages",
        pagesAnchor = "pages",
        pages = listOf(
            Page("Cenital", "/game", "The game: a React front end on top of the shared Kotlin logic."),
            Page("Metronoventa", "/m90", "A replica of metronoventa.com with an animated tape intro (in Spanish)."),
            Page("Minecraft mods", MINECRAFT_PAGE, "The mods I make in my spare time: Vanilla Atlas, Mixed Meals and more to come.", translated = true),
            Page("Flights", FLIGHTS_PAGE, "Airline flight planning, modelled with DDD and Event Storming.", translated = true),
            Page("API", "/api/hello", "Test endpoint of the Ktor server."),
        ),
        features = listOf(
            Feature("Kotlin Multiplatform", "Logic shared between server and web from a single codebase."),
            Feature("Ktor server", "A light, asynchronous back end, with the API under the /api prefix."),
            Feature("Typed HTML", "This page is generated on the server with kotlinx-html, no templates."),
        ),
    ),
)

internal fun HTML.landingPage(lang: Lang) {
    val t = landingTexts[lang]
    this.lang = lang.code
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        title("Cajón de sastre")
        alternateLangs(LANDING_PAGE)
        style { unsafe { raw(styles) } }
    }
    body {
        header {
            span("logo") { +"Cajón de sastre" }
            nav {
                t.pages.forEach { page -> a(href = page.href(lang)) { +page.name } }
                langSwitch(lang, LANDING_PAGE)
            }
        }
        main {
            section("hero") {
                h1 { +t.tagline }
                p { +t.intro }
                a(href = "#${t.pagesAnchor}", classes = "button") { +t.discover }
            }
            section("pages") {
                id = t.pagesAnchor
                h2 { +t.pagesTitle }
                ul {
                    t.pages.forEach { page ->
                        li {
                            a(href = page.href(lang)) {
                                strong { +page.name }
                                code { +page.href(lang) }
                                span("description") { +page.description }
                            }
                        }
                    }
                }
            }
            section("features") {
                id = "features"
                t.features.forEach { feature ->
                    article("feature") {
                        h3 { +feature.title }
                        p { +feature.description }
                    }
                }
            }
        }
        footer { +"© Cajón de sastre" }
    }
}
