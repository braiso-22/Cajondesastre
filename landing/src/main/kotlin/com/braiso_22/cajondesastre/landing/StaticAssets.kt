package com.braiso_22.cajondesastre.landing

import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/** Carpeta de recursos (classpath) servida en [STATIC_PREFIX]. */
internal const val STATIC_RESOURCES = "static"
internal const val STATIC_PREFIX = "/static"

private val versions = ConcurrentHashMap<String, String>()

/**
 * URL de un recurso estático con `?v=` derivado de su contenido, para que el navegador
 * no se quede con una versión vieja tras un despliegue.
 */
internal fun staticAsset(path: String): String {
    val v = versions.computeIfAbsent(path) {
        val bytes = object {}.javaClass.getResourceAsStream("/$STATIC_RESOURCES/$path")
            ?.use { it.readBytes() }
            ?: error("No existe el recurso estático $STATIC_RESOURCES/$path")
        MessageDigest.getInstance("SHA-256").digest(bytes).take(5).joinToString("") { "%02x".format(it) }
    }
    return "$STATIC_PREFIX/$path?v=$v"
}
