package com.braiso_22.cajondesastre.landing

import io.ktor.server.html.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.partialcontent.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

/**
 * Rutas web (HTML) servidas con kotlinx-html.
 * Se montan en la raíz: la landing vive en "/es" y "/en" ("/" redirige a uno de los dos),
 * los mods de Minecraft en "/es/minecraft" y cada uno en "/es/minecraft/{slug}", la de Flights en "/es/flights", y la página de prueba
 * que replica metronoventa.com/es en "/m90". El CSS y el JS viven en
 * `resources/static` y se sirven en "/static", con peticiones Range (`PartialContent`):
 * Safari las usa para reproducir los vídeos.
 */
fun Route.landingRoutes() {
    // Páginas traducidas: /es, /en, /es/minecraft… Sin prefijo redirigen al idioma (ver I18n.kt).
    for (lang in Lang.entries) {
        route(lang.path(LANDING_PAGE)) {
            get { call.respondTranslated(lang) { landingPage(lang) } }
            get(MINECRAFT_PAGE) { call.respondTranslated(lang) { minecraftPage(lang) } }
            (minecraftPages + flights).forEach { mod ->
                get(mod.page) { call.respondTranslated(lang) { modPage(lang, mod) } }
            }
            // Vanilla Atlas vivía antes en /{lang}/vanilla-atlas
            get(OLD_VANILLA_ATLAS_PAGE) { call.respondRedirect(lang.path(vanillaAtlas.page), permanent = true) }
        }
    }
    get("/") { call.redirectToLang(LANDING_PAGE) }
    get(MINECRAFT_PAGE) { call.redirectToLang(MINECRAFT_PAGE) }
    (minecraftPages + flights).forEach { mod -> get(mod.page) { call.redirectToLang(mod.page) } }
    get(OLD_VANILLA_ATLAS_PAGE) { call.redirectToLang(vanillaAtlas.page) }
    // Solo en español: es una réplica de metronoventa.com/es
    get("/m90") {
        call.respondHtml { m90Page() }
    }
    route(STATIC_PREFIX) {
        install(PartialContent)
        staticResources("", STATIC_RESOURCES)
    }
}

private const val OLD_VANILLA_ATLAS_PAGE = "/vanilla-atlas"
