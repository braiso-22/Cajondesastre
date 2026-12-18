package com.braiso_22.cajondesastre.landing

/**
 * Flechas de pociones en la mesa de flechero: todavía es una idea, sin repo ni clips.
 * Los textos resumen `ideas/minecraft-flechas-de-pociones.md`; si cambia la idea, cambian aquí.
 */
internal val potionArrows = Mod(
    slug = "potion-arrows",
    repo = null,
    texts = Translated(
        es = ModTexts(
            name = "Flechas de pociones",
            summary = "Un uso para la mesa de flechero: flechas que revientan como una poción o dejan una nube.",
            status = "Idea · todavía sin código",
            tagline = "Por fin un uso para la mesa de flechero: junta flechas con pociones arrojadizas y salen " +
                "flechas que revientan como una poción o dejan una nube al caer.",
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
                        listOf("Flechas + poción arrojadiza", "Flecha de dispersión", "Revienta como una poción arrojadiza: afecta al objetivo y a quien esté cerca"),
                        listOf("Flechas + poción arrojadiza + aliento de dragón", "Flecha de área", "Deja una nube, como una poción persistente"),
                    ),
                    note = "El tipo de flecha lo decide la poción que metes, no contra qué impacta: así puedes " +
                        "poner una nube encima de un mob o disparar al suelo junto a un grupo.",
                ),
                ModSection.Note(
                    "Por decidir",
                    "Pocas flechas por poción y que no se puedan recoger, para que no sean munición infinita. " +
                        "Falta decidir cuántas exactamente, cuánto dura el efecto y si funcionan igual " +
                        "con ballesta y dispensador.",
                ),
            ),
        ),
        en = ModTexts(
            name = "Potion Arrows",
            summary = "A use for the fletching table: arrows that burst like a potion or leave a cloud.",
            status = "Idea · no code yet",
            tagline = "A use for the fletching table at last: combine arrows with splash potions and get " +
                "arrows that burst like a potion or leave a cloud where they land.",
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
                        listOf("Arrows + splash potion", "Splash arrow", "Bursts like a splash potion: hits the target and anyone nearby"),
                        listOf("Arrows + splash potion + dragon's breath", "Area arrow", "Leaves a cloud, like a lingering potion"),
                    ),
                    note = "The potion you put in decides the kind of arrow, not what it hits: so you can drop " +
                        "a cloud on top of a mob or shoot the ground next to a group.",
                ),
                ModSection.Note(
                    "Still to decide",
                    "Few arrows per potion and no picking them back up, so they are not endless ammo. " +
                        "Still open: exactly how many, how long the effect lasts and whether crossbows " +
                        "and dispensers work the same.",
                ),
            ),
        ),
    ),
)
