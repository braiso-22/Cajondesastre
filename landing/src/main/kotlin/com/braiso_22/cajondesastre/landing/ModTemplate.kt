package com.braiso_22.cajondesastre.landing

/** La plantilla de GitHub de la que salen los mods. Se lista aparte de los mods en `/minecraft`. */
internal const val MOD_TEMPLATE_REPO = "https://github.com/braiso-22/minecraft-mod-template"

internal val modTemplate = Mod(
    slug = "mod-template",
    repo = MOD_TEMPLATE_REPO,
    texts = Translated(
        es = ModTexts(
            name = "Minecraft Mod Template",
            summary = "La plantilla de la que salen mis mods: Kotlin, Fabric y NeoForge, todas las versiones 26.x.",
            status = "Plantilla de GitHub · MIT",
            tagline = "La plantilla de la que salen mis mods: un solo código en Kotlin para Fabric y NeoForge " +
                "en todas las versiones 26.x de Minecraft, con tests y publicación automática.",
            sections = listOf(
                ModSection.Points(
                    "Qué trae",
                    listOf(
                        Point(
                            "Un código, dos loaders",
                            "Con Stonecutter hay un único src/ para cada versión y loader: Minecraft 26.1 a 26.4, " +
                                "en Fabric y en NeoForge.",
                        ),
                        Point(
                            "Kotlin",
                            "Todo en Kotlin. Las clases Mixin se quedan como capas finas de Java.",
                        ),
                        Point(
                            "Tests de verdad",
                            "Tests unitarios, game tests de punta a punta en un servidor y tests en un cliente real.",
                        ),
                        Point(
                            "Publicar con un push",
                            "Al subir la versión, el workflow publica los jars en Modrinth, actualiza su descripción " +
                                "desde el README y crea el tag y la release en GitHub.",
                        ),
                        Point(
                            "Al día",
                            "scripts/sync-template.sh trae a cada mod los cambios que se hagan en la plantilla.",
                        ),
                    ),
                ),
                ModSection.Note(
                    "Para usarla",
                    "«Use this template» en GitHub, cambia el id y el nombre del mod en stonecutter.properties.toml, " +
                        "renombra el ejemplo y a programar.",
                ),
            ),
        ),
        en = ModTexts(
            name = "Minecraft Mod Template",
            summary = "The template my mods come from: Kotlin, Fabric and NeoForge, every 26.x version.",
            status = "GitHub template · MIT",
            tagline = "The template my mods come from: a single Kotlin codebase for Fabric and NeoForge " +
                "on every 26.x version of Minecraft, with tests and automatic releases.",
            sections = listOf(
                ModSection.Points(
                    "What's inside",
                    listOf(
                        Point(
                            "One codebase, two loaders",
                            "With Stonecutter there is a single src/ for every version and loader: Minecraft 26.1 " +
                                "to 26.4, on Fabric and NeoForge.",
                        ),
                        Point(
                            "Kotlin",
                            "Everything in Kotlin. Mixin classes stay as thin Java shims.",
                        ),
                        Point(
                            "Real tests",
                            "Unit tests, end-to-end game tests in a server and tests in a real client.",
                        ),
                        Point(
                            "Release with a push",
                            "Bump the version and the workflow publishes the jars to Modrinth, updates the " +
                                "description from the README and creates the tag and the GitHub release.",
                        ),
                        Point(
                            "Kept up to date",
                            "scripts/sync-template.sh brings the template's later changes into each mod.",
                        ),
                    ),
                ),
                ModSection.Note(
                    "Using it",
                    "«Use this template» on GitHub, set the mod's id and name in stonecutter.properties.toml, " +
                        "rename the example and start coding.",
                ),
            ),
        ),
    ),
)
