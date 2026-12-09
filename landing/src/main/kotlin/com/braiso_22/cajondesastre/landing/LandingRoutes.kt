package com.braiso_22.cajondesastre.landing

import io.ktor.server.html.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.partialcontent.*
import io.ktor.server.routing.*

/**
 * Rutas web (HTML) servidas con kotlinx-html.
 * Se montan en la raíz: la landing vive en "/es" y "/en" ("/" redirige a uno de los dos),
 * Vanilla Atlas en "/es/vanilla-atlas" y "/en/vanilla-atlas", y la página de prueba
 * que replica metronoventa.com/es en "/m90". El CSS y el JS viven en
 * `resources/static` y se sirven en "/static", con peticiones Range (`PartialContent`):
 * Safari las usa para reproducir los vídeos.
 */
fun Route.landingRoutes() {
    // Páginas traducidas: /es, /en, /es/vanilla-atlas… Sin prefijo redirigen al idioma (ver I18n.kt).
    for (lang in Lang.entries) {
        route(lang.path(LANDING_PAGE)) {
            get { call.respondTranslated(lang) { landingPage(lang) } }
            get(VANILLA_ATLAS_PAGE) { call.respondTranslated(lang) { vanillaAtlasPage(lang) } }
        }
    }
    get("/") { call.redirectToLang(LANDING_PAGE) }
    get(VANILLA_ATLAS_PAGE) { call.redirectToLang(VANILLA_ATLAS_PAGE) }
    // Solo en español: es una réplica de metronoventa.com/es
    get("/m90") {
        call.respondHtml { m90Page() }
    }
    route(STATIC_PREFIX) {
        install(PartialContent)
        staticResources("", STATIC_RESOURCES)
    }
}
