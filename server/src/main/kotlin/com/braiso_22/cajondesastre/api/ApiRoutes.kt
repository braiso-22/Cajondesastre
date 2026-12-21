package com.braiso_22.cajondesastre.api

import com.braiso_22.cajondesastre.db.AppDatabase
import com.braiso_22.cajondesastre.sayHello
import io.ktor.http.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Prefijo común de toda la API. */
const val API_PREFIX = "/api"

/**
 * Rutas de la API. Se registran siempre dentro de [API_PREFIX],
 * así que aquí las rutas son relativas (p. ej. "hello" -> "/api/hello").
 */
fun Route.apiRoutes(database: AppDatabase? = null) {
    get("hello") {
        call.respondText(sayHello("Ktor"))
    }

    // Comprobación manual de la base. Despierta la base si está pausada (gasta cuota gratuita),
    // así que no se usa como health check periódico ni en el smoke test del despliegue.
    get("db/health") {
        if (database == null) {
            call.respondText("Base de datos no configurada", status = HttpStatusCode.ServiceUnavailable)
            return@get
        }
        val ok = runCatching { withContext(Dispatchers.IO) { database.ping() } }
        ok.fold(
            onSuccess = { call.respondText(if (it) "OK" else "KO", status = if (it) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable) },
            onFailure = {
                call.application.environment.log.warn("Fallo al conectar con la base", it)
                call.respondText("Error: ${it.message}", status = HttpStatusCode.ServiceUnavailable)
            },
        )
    }
}
