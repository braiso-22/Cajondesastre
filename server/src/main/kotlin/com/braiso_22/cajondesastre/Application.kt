package com.braiso_22.cajondesastre

import com.braiso_22.cajondesastre.api.API_PREFIX
import com.braiso_22.cajondesastre.api.apiRoutes
import com.braiso_22.cajondesastre.db.AppDatabase
import com.braiso_22.cajondesastre.db.DatabaseConfig
import com.braiso_22.cajondesastre.landing.landingRoutes
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.http.content.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    // Azure SQL: solo si están DB_SERVER y DB_NAME (en tests y en local sin base, null)
    val database = DatabaseConfig.fromEnv()?.let(::AppDatabase)
    if (database != null) monitor.subscribe(ApplicationStopped) { database.close() }

    routing {
        // API: todo lo que cuelga de /api
        route(API_PREFIX) {
            apiRoutes(database)
        }
        // Web: páginas HTML (landing en "/")
        landingRoutes()
        // Juego: build de Vite de app/webApp, empaquetado en resources/webapp
        staticResources("/game", "webapp")
    }
}
