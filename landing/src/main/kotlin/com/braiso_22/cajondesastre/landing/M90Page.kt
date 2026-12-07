package com.braiso_22.cajondesastre.landing

import kotlinx.html.*

/**
 * Página de prueba que replica https://metronoventa.com/es/ (tema Impreza de WordPress).
 * Estilos, medidas, breakpoints y animaciones se han trasladado del CSS/JS original.
 * Las imágenes se enlazan directamente desde el sitio original.
 */

private const val UPLOADS = "https://metronoventa.com/wp-content/uploads"
private const val LOGO_GREEN = "$UPLOADS/2023/12/metronoventa-logoverde_15.svg"
private const val LOGO_CREAM = "$UPLOADS/2023/12/metronoventa-logocrema_15.svg"
private const val MAPS_URL = "https://maps.app.goo.gl/J77wnkMZLDX3D2tz5"

/**
 * Gotham y Cabrito Didone son fuentes con licencia del sitio original (no se sirven a otros dominios),
 * así que se usan sustitutos libres de Google Fonts: Montserrat y Playfair Display (cursiva).
 */
private const val FONTS_URL =
    "https://fonts.googleapis.com/css2?family=Montserrat:ital,wght@0,400;0,700;1,400&family=Playfair+Display:ital@1&display=swap"

private val headerPhrases = listOf(
    "Que sabe que hay mil millones de verdades.",
    "que sabe que el presente es el futuro.",
    "que cree que las historias son lo único inmortal.",
    "que confía en la música para definir lo indefinible.",
    "que avanza con preguntas.",
    "que trabaja en silencio pero piensa en alto.",
)

private data class Slide(val image: String, val text: String)

private val slides = listOf(
    Slide("$UPLOADS/2023/12/slide01.jpg", "que sabe que en los hogares habitan universos"),
    Slide("$UPLOADS/2023/12/slide02.jpg", "que prefiere las ideas a los productos"),
    Slide("$UPLOADS/2023/12/slide03.jpg", "que cuando habla de presente, está hablando de futuro"),
    Slide("$UPLOADS/2023/12/slide04.jpg", "que busca y aprecia el valor de la transformación"),
)

private data class Work(
    val title: String,
    val client: String,
    val url: String,
    val image: String,
    val hoverImage: String
)

private val works = listOf(
    Work(
        title = "Cultura de vivir",
        client = "& Concello de A Coruña",
        url = "https://metronoventa.com/es/trabajo/cultura-de-vivir/",
        image = "$UPLOADS/2024/03/Metronoventa_CulturaDeVivir_1a.jpg",
        hoverImage = "$UPLOADS/2024/03/Metronoventa_CulturaDeVivir_3a-1024x683.jpg",
    ),
    Work(
        title = "FIGA",
        client = "& Academia Galega do Audiovisual",
        url = "https://metronoventa.com/es/trabajo/figa-foro-de-la-industria-gallega-del-audiovisual/",
        image = "$UPLOADS/2024/02/Metronoventa_FIGA_16x9.jpg",
        hoverImage = "$UPLOADS/2024/02/Metronoventa_FIGA_4a-1024x683.jpg",
    ),
)

private data class Service(val title: String, val lines: List<String>)

private val services = listOf(
    Service(
        "Cine publicitario",
        listOf(
            "Seducimos al público hablando de películas y no de anuncios. Grandes y pequeñas.",
            "Y para hacerlas nos rodeamos de una buena parte del talento audiovisual en Galicia.",
        ),
    ),
    Service(
        "Redes sociales",
        listOf("Retamos al algoritmo y al usuario. Nos volvemos veloces para producir ideas con agilidad y eficacia que calen en los teléfonos."),
    ),
    Service(
        "Animación",
        listOf("Damos vida a las ideas, porque las marcas están vivas. Dotamos de movimiento a logotipos, iconos o ilustraciones para campañas."),
    ),
    Service(
        "Gráfica y fotografía",
        listOf(
            "Editorial, campañas, material corporativo…",
            "Sesiones en estudio o al aire libre, fotografía de eventos en directo o para campañas medidas al milímetro.",
        ),
    ),
    Service(
        "Eventos",
        listOf("Galas, convenciones, presentaciones de producto, reuniones privadas, aprovechando una inmensa red de contactos de la que hemos sabido rodearnos."),
    ),
    Service(
        "Otros servicios",
        listOf("Campañas pensadas para todos los formatos, para los públicos exactos, entendiendo y haciendo nuestros los objetivos de quien nos las encarga."),
    ),
)

private val menu =
    listOf("somos" to "Somos", "trabajos" to "Trabajos", "servicios" to "Servicios", "contacto" to "Contacto")

/** Inserta líneas separadas por `<br>`. */
private fun FlowOrPhrasingContent.lines(lines: List<String>) {
    lines.forEachIndexed { i, line ->
        if (i > 0) br
        +line
    }
}

private fun String.jsonString() = "\"" + replace("\\", "\\\\").replace("\"", "\\\"") + "\""

internal fun HTML.m90Page() {
    lang = "es"
    head {
        meta(charset = "utf-8")
        meta(name = "viewport", content = "width=device-width, initial-scale=1")
        meta(name = "robots", content = "noindex, nofollow")
        title("Metronoventa (prueba)")
        link(rel = "preconnect", href = "https://fonts.googleapis.com")
        link(rel = "preconnect", href = "https://fonts.gstatic.com") { attributes["crossorigin"] = "" }
        link(rel = "stylesheet", href = FONTS_URL)
        link(rel = "stylesheet", href = staticAsset("m90/m90.css"))
        link(rel = "stylesheet", href = staticAsset("m90/m90-intro.css"))
    }
    body {
        m90Intro()
        header("l-header") {
            id = "page-header"
            div("subheader") {
                div("subheader-h") {
                    div("brand") {
                        a(href = "#", classes = "logo") {
                            attributes["aria-label"] = "Metronoventa"
                            img(src = LOGO_GREEN, alt = "Metronoventa", classes = "green")
                            img(src = LOGO_CREAM, alt = "", classes = "cream")
                        }
                        p("itext") {
                            +"Somos ese tipo de agencia "
                            span("itext-part") {
                                span("itext-text") {
                                    attributes["data-phrases"] = headerPhrases.joinToString(",", "[", "]") { it.jsonString() }
                                    +headerPhrases.first()
                                }
                                i("itext-cursor") {}
                            }
                        }
                    }
                    nav("nav") {
                        a(href = "#", classes = "nav-control") {
                            attributes["aria-label"] = "Menú"
                            span("nav-icon") { span {} }
                        }
                        ul("nav-list") {
                            menu.forEach { (anchor, label) ->
                                li {
                                    attributes["data-section"] = anchor
                                    a(href = "#$anchor") { +label }
                                }
                            }
                            li("langs") {
                                a(href = "https://metronoventa.com/") { +"GL" }
                                a(href = "#", classes = "current") { +"ES" }
                            }
                        }
                    }
                }
            }
        }
        main {
            section("l-section height_auto full_height") {
                id = "intro"
                div("l-section-h") {
                    div("carousel") {
                        div("carousel-stage") {
                            slides.forEachIndexed { i, slide ->
                                div(if (i == 0) "slide active" else "slide") {
                                    img(src = slide.image, alt = "")
                                    div("overlay") {
                                        p {
                                            +"Somos ese tipo de agencia "
                                            span("cabrito") { +slide.text }
                                        }
                                    }
                                }
                            }
                        }
                        div("dots") {
                            slides.indices.forEach { i ->
                                button(classes = if (i == 0) "active" else null) {
                                    attributes["aria-label"] = "Diapositiva ${i + 1}"
                                    span {}
                                }
                            }
                        }
                    }
                }
            }
            section("l-section full_height") {
                id = "somos"
                div("l-section-h") {
                    p("somos-text") {
                        lines(
                            listOf(
                                "Somos Metronoventa.",
                                "Un estudio creativo y una productora de contenidos.",
                                "Una agencia de publicidad eficaz y ágil.",
                                "Somos poetas. Somos soldados.",
                            ),
                        )
                    }
                }
            }
            section("l-section full_height") {
                id = "trabajos"
                div("l-section-h") {
                    div("works") {
                        works.forEach { work ->
                            article("work") {
                                div("work-h") {
                                    a(href = work.url, classes = "post-image") {
                                        img(
                                            src = work.image,
                                            alt = work.title
                                        )
                                    }
                                    a(href = work.url, classes = "hover-image") {
                                        attributes["tabindex"] = "-1"
                                        attributes["aria-hidden"] = "true"
                                        img(src = work.hoverImage, alt = "")
                                    }
                                    div("meta") {
                                        div("client") {
                                            img(src = LOGO_GREEN, alt = "Metronoventa")
                                            span { +work.client }
                                        }
                                        h2("cabrito") { a(href = work.url) { +work.title } }
                                    }
                                }
                            }
                        }
                    }
                    div("sep-medium") {}
                    div("btn-wrapper") {
                        a(href = "https://metronoventa.com/trabajos", classes = "btn") {
                            span { +"Ver más" }
                            span("icon") { +"+" }
                        }
                    }
                    div("sep-line") {}
                }
            }
            section("l-section full_height") {
                id = "servicios"
                div("l-section-h") {
                    div("accordion") {
                        services.forEach { service ->
                            div("acc-section") {
                                button(classes = "acc-header") {
                                    attributes["aria-expanded"] = "false"
                                    h3 { +service.title }
                                }
                                div("acc-content") {
                                    div("acc-content-h") { p { lines(service.lines) } }
                                }
                            }
                        }
                    }
                }
            }
            section("l-section full_height") {
                id = "contacto"
                div("l-section-h") {
                    div("contact") {
                        div("address") {
                            div {
                                h4 { +"A Coruña" }
                                p { lines(listOf("C/Enrique Mariñas Romero", "32G, 2º", "15009 Matogrande")) }
                                p {
                                    em { +"Teléfono:" }
                                    br
                                    a(href = "tel:34881028577") { strong { +"34 881 028 577" } }
                                }
                                p {
                                    em { +"Email:" }
                                    br
                                    a(href = "mailto:ola@metronoventa.com") { strong { +"ola@metronoventa.com" } }
                                }
                            }
                            div("follow") {
                                p {
                                    em { +"Síguenos en:" }
                                    br
                                    a(href = "https://www.instagram.com/somosmetronoventa/") {
                                        target = "_blank"
                                        rel = "noopener"
                                        strong { +"Instagram" }
                                    }
                                }
                            }
                        }
                        div("maps-col") {
                            div("maps") {
                                a(href = MAPS_URL) {
                                    target = "_blank"
                                    img(src = "$UPLOADS/2023/12/Mapa_2.png", alt = "Mapa de la oficina") {
                                        attributes["width"] = "467"
                                        attributes["height"] = "544"
                                    }
                                }
                                a(href = MAPS_URL) {
                                    target = "_blank"
                                    img(src = "$UPLOADS/2023/12/Mapa_1.png", alt = "Mapa de la zona") {
                                        attributes["width"] = "636"
                                        attributes["height"] = "544"
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        footer("l-footer") {
            section("l-section") {
                div("l-section-h") {
                    p {
                        a(href = "https://metronoventa.com/es/politica-de-privacidad-y-aviso-legal/") {
                            +"Política de privacidad y aviso legal"
                        }
                    }
                }
            }
        }
        a(href = "#", classes = "toplink") {
            title = "Volver arriba"
            attributes["aria-label"] = "Volver arriba"
            unsafe {
                raw("""<svg width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M7 14.5l5-5 5 5"/></svg>""")
            }
        }
        div("cursor") {}
        script(src = staticAsset("m90/m90-intro.js")) {}
        script(src = staticAsset("m90/m90.js")) {}
    }
}
