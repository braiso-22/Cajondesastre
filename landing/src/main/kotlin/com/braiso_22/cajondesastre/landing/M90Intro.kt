package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Intro de la página /m90: pantalla completa con un vídeo de oficinas (sin sonido) tapado por cintas
 * de precinto. Mientras quedan cintas el scroll está bloqueado y el scroll (rueda, swipe o teclado)
 * va despegando las cintas una tras otra en proporción a lo recorrido; hacia arriba se vuelven a
 * pegar, incluso las ya caídas, mientras quede alguna. Al caer la última se desbloquea el scroll
 * y se puede bajar a la página.
 *
 * Estilos y comportamiento en `resources/static/m90/m90-intro.css` y `m90-intro.js`.
 *
 * Vídeo: "People Working in an Office", de Kindel Media en Pexels (licencia libre de Pexels),
 * enlazado directamente desde su CDN.
 */

private const val INTRO_VIDEO = "https://videos.pexels.com/video-files/6773475/6773475-hd_1920_1080_30fps.mp4"
private const val TAPE_TEXT = "NO PASAR · METRONOVENTA · "

/** Sección de la intro; las cintas las construye `static/m90/m90-intro.js` (estilos en `m90-intro.css`). */
internal fun FlowContent.m90Intro() {
    section("intro") {
        id = "intro"
        attributes["aria-label"] = "Intro"
        video("intro-video") {
            attributes["autoplay"] = ""
            attributes["muted"] = ""
            attributes["loop"] = ""
            attributes["playsinline"] = ""
            attributes["preload"] = "auto"
            attributes["aria-hidden"] = "true"
            source {
                src = INTRO_VIDEO
                type = "video/mp4"
            }
        }
        div("intro-veil") {}
        div("intro-tapes") {
            attributes["aria-hidden"] = "true"
            attributes["data-text"] = TAPE_TEXT
        }
        p("intro-hint") {
            span("now") { +"Haz scroll para quitar el precinto" }
            span("next") { +"Sigue bajando ↓" }
        }
    }
}
