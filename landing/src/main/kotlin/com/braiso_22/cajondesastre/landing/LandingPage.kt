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
    footer { padding: 2rem 1.5rem; opacity: .6; font-size: .9rem; text-align: center; }
""".trimIndent()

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
                a(href = "#features") { +"Características" }
                a(href = "/api/hello") { +"API" }
            }
        }
        main {
            section("hero") {
                h1 { +"Un poco de todo, bien ordenado" }
                p { +"Proyecto Kotlin Multiplatform con servidor Ktor y aplicación web." }
                a(href = "#features", classes = "button") { +"Descubrir" }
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
