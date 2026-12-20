package com.braiso_22.cajondesastre.landing

/**
 * Flechas de pociones en la mesa de flechero: en desarrollo, sin publicar ni clips todavía.
 * Los textos resumen `docs/requisitos/flechas.md` de su repo; si cambian las decisiones, cambian aquí.
 */
internal const val POTION_ARROWS_REPO = "https://github.com/braiso-22/potion-arrows"

internal val potionArrows = Mod(
    slug = "potion-arrows",
    repo = POTION_ARROWS_REPO,
    texts = Translated(
        es = ModTexts(
            name = "Flechas de pociones",
            summary = "Un uso para la mesa de flechero: flechas que revientan como una poción o dejan una nube.",
            status = "En desarrollo · Fabric y NeoForge",
            tagline = "Por fin un uso para la mesa de flechero: junta flechas con pociones arrojadizas o " +
                "persistentes y salen flechas que revientan como una poción o dejan una nube al caer.",
            sections = listOf(
                ModSection.Note(
                    "El problema",
                    "La mesa de flechero no hace nada al usarla: solo es el bloque de trabajo de los aldeanos. " +
                        "Y las flechas con efecto de vanilla solo afectan si aciertan, con un octavo de la " +
                        "duración; si fallas, la flecha se pierde.",
                ),
                ModSection.Table(
                    "Tres tipos de flecha",
                    head = listOf("En la mesa", "Flecha", "Al impactar"),
                    rows = listOf(
                        listOf("— (receta vanilla en la mesa de crafteo)", "Flecha con efecto", "Igual que ahora"),
                        listOf("4 flechas + poción arrojadiza", "4 flechas de dispersión", "Revienta como una poción arrojadiza: afecta al objetivo y a quien esté cerca, con la duración completa"),
                        listOf("4 flechas + poción arrojadiza + aliento de dragón, o 4 flechas + poción persistente", "4 flechas de área", "Deja una nube, igual que una poción persistente"),
                    ),
                    note = "El tipo de flecha lo decide la poción que metes, no contra qué impacta: así puedes " +
                        "poner una nube encima de un mob o disparar al suelo junto a un grupo.",
                ),
                ModSection.Points(
                    "Cómo funciona",
                    listOf(
                        Point(
                            "Clic derecho en la mesa",
                            "Abre la mesa de flechero, con huecos para las flechas, la poción, el aliento de " +
                                "dragón y el resultado. Fabrica al momento, como la mesa de crafteo.",
                        ),
                        Point(
                            "Cuesta una poción",
                            "Cada poción da 4 flechas, y no se pueden recoger después de impactar: " +
                                "no son munición infinita.",
                        ),
                        Point(
                            "Arco y ballesta",
                            "Las dos las disparan. Se ven como una flecha con efecto del color de su poción.",
                        ),
                    ),
                ),
                ModSection.Note(
                    "Por decidir",
                    "Si la flecha hace también su daño normal o solo el efecto, si sirven las pociones de " +
                        "otros mods, si el dispensador las dispara y si llevan una textura propia.",
                ),
            ),
        ),
        en = ModTexts(
            name = "Potion Arrows",
            summary = "A use for the fletching table: arrows that burst like a potion or leave a cloud.",
            status = "In development · Fabric and NeoForge",
            tagline = "A use for the fletching table at last: combine arrows with splash or lingering potions " +
                "and get arrows that burst like a potion or leave a cloud where they land.",
            sections = listOf(
                ModSection.Note(
                    "The problem",
                    "The fletching table does nothing when you use it: it is only the villagers' job site. " +
                        "And vanilla tipped arrows only work if they hit, with an eighth of the duration; " +
                        "if you miss, the arrow is wasted.",
                ),
                ModSection.Table(
                    "Three kinds of arrow",
                    head = listOf("In the table", "Arrow", "On impact"),
                    rows = listOf(
                        listOf("— (vanilla recipe in the crafting table)", "Tipped arrow", "Same as now"),
                        listOf("4 arrows + splash potion", "4 splash arrows", "Bursts like a splash potion: hits the target and anyone nearby, with the full duration"),
                        listOf("4 arrows + splash potion + dragon's breath, or 4 arrows + lingering potion", "4 area arrows", "Leaves a cloud, just like a lingering potion"),
                    ),
                    note = "The potion you put in decides the kind of arrow, not what it hits: so you can drop " +
                        "a cloud on top of a mob or shoot the ground next to a group.",
                ),
                ModSection.Points(
                    "How it works",
                    listOf(
                        Point(
                            "Right-click the table",
                            "It opens the fletching table, with slots for arrows, the potion, dragon's breath " +
                                "and the result. It crafts instantly, like the crafting table.",
                        ),
                        Point(
                            "It costs a potion",
                            "Each potion makes 4 arrows, and they cannot be picked back up after they land: " +
                                "they are not endless ammo.",
                        ),
                        Point(
                            "Bow and crossbow",
                            "Both shoot them. They look like a tipped arrow in their potion's color.",
                        ),
                    ),
                ),
                ModSection.Note(
                    "Still to decide",
                    "Whether the arrow also deals its normal damage or only the effect, whether other mods' " +
                        "potions work, whether dispensers shoot them and whether they get their own texture.",
                ),
            ),
        ),
    ),
)
