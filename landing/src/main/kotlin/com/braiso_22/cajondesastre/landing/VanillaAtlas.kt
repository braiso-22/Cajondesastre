package com.braiso_22.cajondesastre.landing

/**
 * Vanilla Atlas: una carpeta de mapas para la mano izquierda. Los clips los graba el propio
 * mod (`scripts/record-videos.sh` en su repo) y se copian a `static/minecraft/vanilla-atlas/videos/`.
 */
internal const val VANILLA_ATLAS_REPO = "https://github.com/braiso-22/vanilla-atlas"

internal val vanillaAtlas = Mod(
    slug = "vanilla-atlas",
    repo = VANILLA_ATLAS_REPO,
    texts = Translated(
        es = ModTexts(
            name = "Vanilla Atlas",
            summary = "Una carpeta de mapas que llevas en la mano izquierda y te enseña siempre el mapa de donde estás.",
            status = "Publicado · Fabric y NeoForge",
            tagline = "Una carpeta de mapas para la mano izquierda. Te enseña siempre el mapa de donde estás " +
                "y rellena con mapas vacíos lo que aún no has cartografiado.",
            heroClip = Clip(
                "1-mapa-en-mano",
                "Volando hacia el este: el atlas de la mano izquierda cambia al mapa siguiente y luego dibuja uno nuevo",
            ),
            sections = listOf(
                ModSection.Mechanics(
                    "Cómo funciona",
                    listOf(
                        Mechanic(
                            "Mete los mapas en la carpeta",
                            "Pincha los mapas sobre el atlas en el inventario. Los mapas vacíos se guardan aparte " +
                                "y se gastan solos cuando llegas a una zona que todavía no tiene mapa.",
                            Clip("2-meter-mapas", "Mapas vacíos y un mapa metidos en el atlas desde el inventario"),
                        ),
                        Mechanic(
                            "La carpeta por dentro",
                            "Usa el atlas para abrirlo: ves todos sus mapas, sacas uno con un clic o lo mandas " +
                                "directo al inventario con mayúsculas y clic. Los mapas vacíos tienen su propio hueco.",
                            Clip("3-lista-de-mapas", "La lista de mapas del atlas: sacando mapas al inventario"),
                        ),
                        Mechanic(
                            "Cada mapa en su sitio",
                            "En el modo mapa los mapas se colocan donde están en el mundo. Arrástralos, " +
                                "acerca y aleja con la rueda y cambia de escala, de 1:1 a 1:16.",
                            Clip("4-vista-de-mapa", "El modo mapa del atlas: arrastrando, con zoom y cambiando de escala"),
                        ),
                        Mechanic(
                            "Vaciarla de golpe",
                            "Agáchate y usa el atlas: los mapas salen uno a uno, como al vaciar una bolsa.",
                            Clip("5-vaciar", "Los mapas saliendo del atlas uno a uno"),
                        ),
                    ),
                ),
                ModSection.Note(
                    "Cartografía de verdad",
                    "Sin minimapa, sin HUD y sin waypoints. Sigue haciendo falta fabricar mapas " +
                        "y explorar para tener el mundo cartografiado.",
                ),
            ),
        ),
        en = ModTexts(
            name = "Vanilla Atlas",
            summary = "A map folder you carry in your off-hand that always shows the map of where you are.",
            status = "Released · Fabric and NeoForge",
            tagline = "A map folder for your off-hand. It always shows the map of where you are " +
                "and fills in what you haven't charted yet with empty maps.",
            heroClip = Clip(
                "1-mapa-en-mano",
                "Flying east: the atlas in the off-hand switches to the next map, then draws a new one",
            ),
            sections = listOf(
                ModSection.Mechanics(
                    "How it works",
                    listOf(
                        Mechanic(
                            "Put your maps in the folder",
                            "Click maps onto the atlas in your inventory. Empty maps are kept apart " +
                                "and spent on their own when you reach an area that has no map yet.",
                            Clip("2-meter-mapas", "Empty maps and a map put into the atlas from the inventory"),
                        ),
                        Mechanic(
                            "Inside the folder",
                            "Use the atlas to open it: you see all its maps, take one out with a click or send it " +
                                "straight to your inventory with shift-click. Empty maps have a slot of their own.",
                            Clip("3-lista-de-mapas", "The atlas's list of maps: taking maps out to the inventory"),
                        ),
                        Mechanic(
                            "Every map in its place",
                            "In map mode the maps are laid out where they are in the world. Drag them around, " +
                                "zoom with the mouse wheel and switch scale, from 1:1 to 1:16.",
                            Clip("4-vista-de-mapa", "The atlas's map mode: dragging, zooming and switching scale"),
                        ),
                        Mechanic(
                            "Empty it in one go",
                            "Sneak and use the atlas: the maps come out one by one, like emptying a bundle.",
                            Clip("5-vaciar", "The maps coming out of the atlas one by one"),
                        ),
                    ),
                ),
                ModSection.Note(
                    "Real cartography",
                    "No minimap, no HUD and no waypoints. You still have to craft maps " +
                        "and explore to chart your world.",
                ),
            ),
        ),
    ),
)
