package com.braiso_22.cajondesastre.landing

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.routing.*
import io.ktor.server.testing.*
import kotlin.test.*

class LandingRoutesTest {

    @Test
    fun landingIsServedInEachLanguage() = testApplication {
        routing { landingRoutes() }

        for ((lang, text) in listOf("es" to "Un poco de todo, bien ordenado", "en" to "A bit of everything, neatly arranged")) {
            val response = client.get("/$lang")
            assertEquals(HttpStatusCode.OK, response.status, lang)
            assertTrue(response.contentType()!!.match(ContentType.Text.Html))
            val body = response.bodyAsText()
            assertTrue(body.contains("<!DOCTYPE html>", ignoreCase = true))
            assertTrue(body.contains("<html lang=\"$lang\""), lang)
            assertTrue(body.contains("Cajón de sastre"))
            assertTrue(body.contains(text), lang)
            // Visitar un idioma lo recuerda en la cookie
            assertEquals(lang, response.setCookie().single { it.name == LANG_COOKIE }.value)
        }
    }

    @Test
    fun pagesWithoutLanguageRedirectToCookieOrBrowserLanguage() = testApplication {
        routing { landingRoutes() }
        val client = createClient { followRedirects = false }

        suspend fun redirect(path: String, acceptLanguage: String? = null, cookie: String? = null): String? {
            val response = client.get(path) {
                acceptLanguage?.let { header(HttpHeaders.AcceptLanguage, it) }
                cookie?.let { header(HttpHeaders.Cookie, "$LANG_COOKIE=$it") }
            }
            assertEquals(HttpStatusCode.Found, response.status, "$path $acceptLanguage $cookie")
            assertEquals("Accept-Language, Cookie", response.headers[HttpHeaders.Vary])
            return response.headers[HttpHeaders.Location]
        }

        assertEquals("/es", redirect("/", "es-ES,es;q=0.9,en;q=0.8"))
        assertEquals("/en", redirect("/", "en-GB"))
        assertEquals("/es", redirect("/", "fr-FR,fr;q=0.9,es;q=0.5"))
        // Sin ningún idioma nuestro, o sin cabecera: inglés
        assertEquals("/en", redirect("/", "fr-FR,fr;q=0.9"))
        assertEquals("/en", redirect("/"))
        // La cookie gana al navegador; una cookie inválida se ignora
        assertEquals("/es", redirect("/", "en-GB", cookie = "es"))
        assertEquals("/en", redirect("/", "en-GB", cookie = "fr"))
        assertEquals("/en/vanilla-atlas", redirect("/vanilla-atlas", "en-US,en;q=0.9"))
        assertEquals("/es/vanilla-atlas", redirect("/vanilla-atlas", "es"))
        // Un idioma que no existe no es una página
        assertEquals(HttpStatusCode.NotFound, client.get("/fr/vanilla-atlas").status)
    }

    @Test
    fun translatedPagesLinkToTheirOtherLanguage() = testApplication {
        routing { landingRoutes() }

        for ((page, other) in listOf("/es" to "/en", "/en/vanilla-atlas" to "/es/vanilla-atlas")) {
            val body = client.get(page).bodyAsText()
            // Selector de idioma y versión alternativa para los buscadores
            assertTrue(body.contains("<a href=\"$other\" hreflang="), page)
            assertTrue(body.contains("<link href=\"$other\" rel=\"alternate\" hreflang="), page)
            assertTrue(body.contains("hreflang=\"x-default\""), page)
        }
        // Los enlaces internos siguen el idioma; los que no se traducen, no
        val en = client.get("/en").bodyAsText()
        assertTrue(en.contains("href=\"/en/vanilla-atlas\""))
        assertTrue(en.contains("href=\"/m90\""))
        assertTrue(client.get("/es/vanilla-atlas").bodyAsText().contains("href=\"/es\" class=\"back\""))
    }

    @Test
    fun vanillaAtlasLinksToRepoAndServesItsCssAndClips() = testApplication {
        routing { landingRoutes() }

        assertTrue(client.get("/es/vanilla-atlas").bodyAsText().contains("Cómo funciona"))
        val response = client.get("/en/vanilla-atlas")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.contentType()!!.match(ContentType.Text.Html))
        val body = response.bodyAsText()
        assertTrue(body.contains("Vanilla Atlas"))
        assertTrue(body.contains("How it works"))
        assertTrue(body.contains("href=\"$VANILLA_ATLAS_REPO\""))
        val css = Regex("/static/vanilla-atlas/vanilla-atlas\\.css\\?v=[0-9a-f]+").find(body)?.value
        assertNotNull(css, "Falta el enlace al CSS")
        assertEquals(HttpStatusCode.OK, client.get(css).status)
        // Los clips y sus pósters existen, y los vídeos admiten peticiones Range (Safari)
        val videos = Regex("/static/vanilla-atlas/videos/[\\w-]+\\.mp4\\?v=[0-9a-f]+").findAll(body).map { it.value }.toList()
        assertEquals(5, videos.size)
        videos.forEach { video ->
            val partial = client.get(video) { header(HttpHeaders.Range, "bytes=0-99") }
            assertEquals(HttpStatusCode.PartialContent, partial.status, video)
            assertEquals(100, partial.bodyAsBytes().size, video)
        }
        Regex("/static/vanilla-atlas/videos/[\\w-]+\\.jpg\\?v=[0-9a-f]+").findAll(body).toList().also { assertEquals(5, it.size) }
            .forEach { assertEquals(HttpStatusCode.OK, client.get(it.value).status, it.value) }
        // La landing la enlaza en el menú
        assertTrue(client.get("/en").bodyAsText().contains("href=\"/en/vanilla-atlas\""))
    }

    @Test
    fun m90ServesMetronoventaReplica() = testApplication {
        routing { landingRoutes() }

        val response = client.get("/m90")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.contentType()!!.match(ContentType.Text.Html))
        val body = response.bodyAsText()
        assertTrue(body.contains("Somos poetas. Somos soldados."))
        assertTrue(body.contains("Cine publicitario"))
        assertTrue(body.contains("ola@metronoventa.com"))
        // La intro con el vídeo precintado va antes de la cabecera
        assertTrue(body.indexOf("id=\"intro\"") in 0 until body.indexOf("id=\"page-header\""))
        assertTrue(body.contains("<video"))
        // El CSS y el JS se enlazan como estáticos y se sirven
        for (asset in listOf("m90/m90.css", "m90/m90-intro.css", "m90/m90.js", "m90/m90-intro.js")) {
            val url = Regex("/static/" + Regex.escape(asset) + "\\?v=[0-9a-f]+").find(body)?.value
            assertNotNull(url, "Falta el enlace a $asset")
            val res = client.get(url)
            assertEquals(HttpStatusCode.OK, res.status, asset)
            assertTrue(res.bodyAsText().isNotBlank(), asset)
        }
    }
}
