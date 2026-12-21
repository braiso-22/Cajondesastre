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
        assertEquals("/en/minecraft", redirect("/minecraft", "en-US,en;q=0.9"))
        assertEquals("/es/minecraft/mixed-meals", redirect("/minecraft/mixed-meals", "es"))
        assertEquals("/es/flights", redirect("/flights", "es"))
        // Vanilla Atlas vivía en /vanilla-atlas: los enlaces viejos llevan a su sitio nuevo
        assertEquals("/es/minecraft/vanilla-atlas", redirect("/vanilla-atlas", "es"))
        val moved = client.get("/en/vanilla-atlas")
        assertEquals(HttpStatusCode.MovedPermanently, moved.status)
        assertEquals("/en/minecraft/vanilla-atlas", moved.headers[HttpHeaders.Location])
        // Un idioma que no existe no es una página
        assertEquals(HttpStatusCode.NotFound, client.get("/fr/minecraft").status)
    }

    @Test
    fun translatedPagesLinkToTheirOtherLanguage() = testApplication {
        routing { landingRoutes() }

        for ((page, other) in listOf("/es" to "/en", "/en/minecraft" to "/es/minecraft", "/en/minecraft/vanilla-atlas" to "/es/minecraft/vanilla-atlas")) {
            val body = client.get(page).bodyAsText()
            // Selector de idioma y versión alternativa para los buscadores
            assertTrue(body.contains("<a href=\"$other\" hreflang="), page)
            assertTrue(body.contains("<link href=\"$other\" rel=\"alternate\" hreflang="), page)
            assertTrue(body.contains("hreflang=\"x-default\""), page)
        }
        // Los enlaces internos siguen el idioma; los que no se traducen, no
        val en = client.get("/en").bodyAsText()
        assertTrue(en.contains("href=\"/en/minecraft\""))
        assertTrue(en.contains("href=\"/m90\""))
        assertTrue(client.get("/es/minecraft").bodyAsText().contains("href=\"/es\" class=\"back\""))
        assertTrue(client.get("/es/minecraft/mixed-meals").bodyAsText().contains("href=\"/es/minecraft\" class=\"back\""))
    }

    @Test
    fun minecraftPageListsModsAndTemplate() = testApplication {
        routing { landingRoutes() }

        assertTrue(client.get("/es/minecraft").bodyAsText().contains("En mi tiempo libre hago mods de Minecraft"))
        val response = client.get("/en/minecraft")
        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.bodyAsText()
        assertTrue(body.contains("In my spare time I make Minecraft mods"))
        // Cada mod y la plantilla enlazan a su detalle en el mismo idioma
        for (slug in listOf("vanilla-atlas", "mixed-meals", "dos-vacas", "potion-arrows", "mod-template")) {
            assertTrue(body.contains("href=\"/en/minecraft/$slug\""), slug)
            assertEquals(HttpStatusCode.OK, client.get("/en/minecraft/$slug").status, slug)
        }
        // Las portadas de las tarjetas existen
        Regex("/static/minecraft/[\\w-]+/videos/[\\w-]+\\.jpg\\?v=[0-9a-f]+").findAll(body).toList().also { assertEquals(3, it.size) }
            .forEach { assertEquals(HttpStatusCode.OK, client.get(it.value).status, it.value) }
        // La landing enlaza a la página general, no a cada mod
        val landing = client.get("/en").bodyAsText()
        assertTrue(landing.contains("href=\"/en/minecraft\""))
        assertFalse(landing.contains("href=\"/en/minecraft/vanilla-atlas\""))
    }

    @Test
    fun modPagesLinkToRepoAndServeTheirCssAndClips() = testApplication {
        routing { landingRoutes() }

        assertTrue(client.get("/es/minecraft/vanilla-atlas").bodyAsText().contains("Cómo funciona"))
        for ((slug, repo, clips) in listOf(
            Triple("vanilla-atlas", VANILLA_ATLAS_REPO, 5),
            Triple("mixed-meals", MIXED_MEALS_REPO, 3),
            Triple("dos-vacas", DOS_VACAS_REPO, 3),
            Triple("mod-template", MOD_TEMPLATE_REPO, 0),
            Triple("potion-arrows", POTION_ARROWS_REPO, 0),
            Triple("talking-parrots", null, 0),
        )) {
            val response = client.get("/en/minecraft/$slug")
            assertEquals(HttpStatusCode.OK, response.status, slug)
            assertTrue(response.contentType()!!.match(ContentType.Text.Html))
            val body = response.bodyAsText()
            assertTrue(body.contains("class=\"mod-$slug\""), slug)
            if (repo != null) assertTrue(body.contains("href=\"$repo\""), slug) else assertFalse(body.contains("github.com/braiso-22"), slug)
            val css = Regex("/static/minecraft/minecraft\\.css\\?v=[0-9a-f]+").find(body)?.value
            assertNotNull(css, "Falta el enlace al CSS en $slug")
            assertEquals(HttpStatusCode.OK, client.get(css).status)
            // Los clips y sus pósters existen, y los vídeos admiten peticiones Range (Safari)
            val videos = Regex("/static/minecraft/$slug/videos/[\\w-]+\\.mp4\\?v=[0-9a-f]+").findAll(body).map { it.value }.toList()
            assertEquals(clips, videos.size, slug)
            videos.forEach { video ->
                val partial = client.get(video) { header(HttpHeaders.Range, "bytes=0-99") }
                assertEquals(HttpStatusCode.PartialContent, partial.status, video)
                assertEquals(100, partial.bodyAsBytes().size, video)
            }
            Regex("/static/minecraft/$slug/videos/[\\w-]+\\.jpg\\?v=[0-9a-f]+").findAll(body).toList().also { assertEquals(clips, it.size, slug) }
                .forEach { assertEquals(HttpStatusCode.OK, client.get(it.value).status, it.value) }
        }
    }

    @Test
    fun flightsPageExplainsTheProjectWithoutLinkingToItsCode() = testApplication {
        routing { landingRoutes() }

        for ((lang, text) in listOf("es" to "Un contexto, un estilo", "en" to "One context, one style")) {
            val body = client.get("/$lang/flights").also { assertEquals(HttpStatusCode.OK, it.status, lang) }.bodyAsText()
            assertTrue(body.contains(text), lang)
            assertTrue(body.contains("mod-flights"), lang)
            // Código privado: ni enlace al repo ni botón de GitHub
            assertFalse(body.contains("github.com/braiso-22/Flights", ignoreCase = true), lang)
            assertFalse(body.contains("repo-link"), lang)
            // Vuelve a la landing, no a los mods
            assertTrue(body.contains("href=\"/$lang\""), lang)
        }
        assertTrue(client.get("/es").bodyAsText().contains("href=\"/es/flights\""))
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
