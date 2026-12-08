package com.braiso_22.cajondesastre.landing

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.routing.*
import io.ktor.server.testing.*
import kotlin.test.*

class LandingRoutesTest {

    @Test
    fun rootServesLandingHtml() = testApplication {
        routing { landingRoutes() }

        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.contentType()!!.match(ContentType.Text.Html))
        val body = response.bodyAsText()
        assertTrue(body.contains("<!DOCTYPE html>", ignoreCase = true))
        assertTrue(body.contains("Cajón de sastre"))
    }

    @Test
    fun vanillaAtlasLinksToRepoAndServesItsCss() = testApplication {
        routing { landingRoutes() }

        val response = client.get("/vanilla-atlas")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.contentType()!!.match(ContentType.Text.Html))
        val body = response.bodyAsText()
        assertTrue(body.contains("Vanilla Atlas"))
        assertTrue(body.contains("href=\"$VANILLA_ATLAS_REPO\""))
        val css = Regex("/static/vanilla-atlas/vanilla-atlas\\.css\\?v=[0-9a-f]+").find(body)?.value
        assertNotNull(css, "Falta el enlace al CSS")
        assertEquals(HttpStatusCode.OK, client.get(css).status)
        // La landing la enlaza en el menú
        assertTrue(client.get("/").bodyAsText().contains("href=\"/vanilla-atlas\""))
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
