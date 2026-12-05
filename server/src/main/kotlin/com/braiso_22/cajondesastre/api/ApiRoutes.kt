package com.braiso_22.cajondesastre.api

import com.braiso_22.cajondesastre.sayHello
import io.ktor.server.response.*
import io.ktor.server.routing.*

/** Prefijo común de toda la API. */
const val API_PREFIX = "/api"

/**
 * Rutas de la API. Se registran siempre dentro de [API_PREFIX],
 * así que aquí las rutas son relativas (p. ej. "hello" -> "/api/hello").
 */
fun Route.apiRoutes() {
    get("hello") {
        call.respondText(sayHello("Ktor"))
    }
}
