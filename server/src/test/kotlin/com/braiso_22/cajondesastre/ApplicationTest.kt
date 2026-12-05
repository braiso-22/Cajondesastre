package com.braiso_22.cajondesastre

import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class ApplicationTest {

    @Test
    fun rootServesLandingPage() = testApplication {
        application { module() }

        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.contentType()!!.match(ContentType.Text.Html))
    }

    @Test
    fun apiLivesUnderApiPrefix() = testApplication {
        application { module() }

        val response = client.get("/api/hello")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("Hello, Ktor!", response.bodyAsText())
    }

    @Test
    fun apiRoutesAreNotExposedWithoutPrefix() = testApplication {
        application { module() }

        assertEquals(HttpStatusCode.NotFound, client.get("/hello").status)
    }
}
