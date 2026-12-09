package com.braiso_22.cajondesastre.landing

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.html.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import kotlinx.html.*
import java.util.Locale

/**
 * Internacionalización de las páginas de la landing (diseño en `landing/DESIGN.md`).
 * El idioma va en la URL (`/es/…`, `/en/…`); las rutas sin prefijo redirigen al de la
 * cookie [LANG_COOKIE] o, si no hay, al que pide el navegador en `Accept-Language`.
 */
internal enum class Lang(val code: String, val label: String) {
    ES("es", "ES"),
    EN("en", "EN");

    companion object {
        /** Si el navegador no pide ningún idioma que tengamos. */
        val DEFAULT = EN

        fun fromCode(code: String): Lang? = entries.firstOrNull { it.code == code }

        /**
         * El primer idioma de [accepted] (ya ordenados por `q`) que tengamos, comparando solo
         * el idioma: `en-GB` vale para [EN].
         */
        fun negotiate(accepted: List<HeaderValue>): Lang =
            accepted.firstNotNullOfOrNull { fromCode(Locale.forLanguageTag(it.value).language) } ?: DEFAULT
    }
}

/** Un valor en cada idioma. El constructor pide todos: si se añade un idioma, no compila hasta traducirlo todo. */
internal class Translated<T>(val es: T, val en: T) {
    operator fun get(lang: Lang): T = when (lang) {
        Lang.ES -> es
        Lang.EN -> en
    }
}

/** Ruta de una página traducida en un idioma: `""` → `/es`, `"/vanilla-atlas"` → `/es/vanilla-atlas`. */
internal fun Lang.path(page: String) = "/$code$page"

/** Cookie con el último idioma visitado: la usan las rutas sin prefijo para redirigir. */
internal const val LANG_COOKIE = "lang"
private const val LANG_COOKIE_MAX_AGE = 365 * 24 * 60 * 60

/** Responde con una página traducida a [lang] y guarda ese idioma en la cookie. */
internal suspend fun ApplicationCall.respondTranslated(lang: Lang, html: HTML.() -> Unit) {
    response.cookies.append(
        Cookie(LANG_COOKIE, lang.code, maxAge = LANG_COOKIE_MAX_AGE, path = "/", extensions = mapOf("SameSite" to "Lax")),
    )
    respondHtml(block = html)
}

/** Redirige (302) la página sin prefijo [page] al idioma de la cookie o, si no hay, al del navegador. */
internal suspend fun ApplicationCall.redirectToLang(page: String) {
    val lang = request.cookies[LANG_COOKIE]?.let(Lang::fromCode) ?: Lang.negotiate(request.acceptLanguageItems())
    response.header(HttpHeaders.Vary, "${HttpHeaders.AcceptLanguage}, ${HttpHeaders.Cookie}")
    respondRedirect(lang.path(page), permanent = false)
}

/** Las versiones de [page] en cada idioma, para los buscadores. `x-default` es la ruta que redirige. */
internal fun HEAD.alternateLangs(page: String) {
    Lang.entries.forEach { lang ->
        link(rel = "alternate", href = lang.path(page)) { attributes["hreflang"] = lang.code }
    }
    link(rel = "alternate", href = page.ifEmpty { "/" }) { attributes["hreflang"] = "x-default" }
}

/** Selector de idioma: un enlace a [page] en cada idioma, con el actual marcado. */
internal fun FlowContent.langSwitch(current: Lang, page: String) {
    nav("lang-switch") {
        attributes["aria-label"] = langSwitchLabel[current]
        Lang.entries.forEach { lang ->
            if (lang == current) {
                span("current") {
                    attributes["aria-current"] = "page"
                    +lang.label
                }
            } else {
                a(href = lang.path(page)) {
                    attributes["hreflang"] = lang.code
                    attributes["lang"] = lang.code
                    +lang.label
                }
            }
        }
    }
}

private val langSwitchLabel = Translated(es = "Idioma", en = "Language")
