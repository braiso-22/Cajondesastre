package com.braiso_22.cajondesastre.landing

import io.ktor.server.html.*
import io.ktor.server.http.content.*
import io.ktor.server.routing.*

/**
 * Rutas web (HTML) servidas con kotlinx-html.
 * Se montan en la raíz: la landing page vive en "/" y la página de prueba
 * que replica metronoventa.com/es en "/m90". El CSS y el JS viven en
 * `resources/static` y se sirven en "/static".
 */
fun Route.landingRoutes() {
    get("/") {
        call.respondHtml { landingPage() }
    }
    get("/m90") {
        call.respondHtml { m90Page() }
    }
    get("/vanilla-atlas") {
        call.respondHtml { vanillaAtlasPage() }
    }
    staticResources(STATIC_PREFIX, STATIC_RESOURCES)
}
