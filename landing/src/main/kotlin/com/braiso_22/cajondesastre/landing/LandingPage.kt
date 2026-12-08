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
""".trimIndent()

/** Las demás páginas del sitio: se listan en el menú y en la sección "Páginas". */
private data class Page(val name: String, val href: String, val description: String)

private val pages = listOf(
    Page("Cenital", "/game", "El juego: front en React sobre la lógica compartida en Kotlin."),
    Page("Metronoventa", "/m90", "Réplica de metronoventa.com con intro de precinto animada."),
    Page("Vanilla Atlas", "/vanilla-atlas", "Mod de Minecraft: una carpeta de mapas para la mano izquierda."),
    Page("API", "/api/hello", "Endpoint de prueba del servidor Ktor."),
)

private data class Feature(val title: String, val description: String)

private val features = listOf(
    Feature("Kotlin Multiplatform", "Lógica compartida entre servidor y web desde un único código base."),
    Feature("Servidor Ktor", "Backend ligero y asíncrono, con la API bajo el prefijo /api."),
    Feature("HTML tipado", "Esta página se genera en el servidor con kotlinx-html, sin plantillas."),
)

internal fun HTML.landingPage() {
    lang = "es"
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        title("Cajón de sastre")
        style { unsafe { raw(styles) } }
    }
    body {
        header {
            span("logo") { +"Cajón de sastre" }
            nav {
                pages.forEach { page -> a(href = page.href) { +page.name } }
            }
        }
        main {
            section("hero") {
                h1 { +"Un poco de todo, bien ordenado" }
                p { +"Proyecto Kotlin Multiplatform con servidor Ktor y aplicación web." }
                a(href = "#paginas", classes = "button") { +"Descubrir" }
            }
            section("pages") {
                id = "paginas"
                h2 { +"Páginas" }
                ul {
                    pages.forEach { page ->
                        li {
                            a(href = page.href) {
                                strong { +page.name }
                                code { +page.href }
                                span("description") { +page.description }
                            }
                        }
                    }
                }
            }
            section("features") {
                id = "features"
                features.forEach { feature ->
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
