package com.braiso_22.cajondesastre.landing

/**
 * «Imagina que tienes 2 vacas»: mod de broma en homenaje a Baity Bait. Los clips salen de
 * `docs/media/` de su repo: el GIF pasado a MP4 con un póster del último fotograma, y las dos
 * capturas como MP4 quietos con la propia captura de póster. Los textos resumen
 * `docs/requisitos/vacas.md` de ese repo y `ideas/minecraft-dos-vacas.md`.
 */
internal const val DOS_VACAS_REPO = "https://github.com/braiso-22/dos-vacas"

internal val dosVacas = Mod(
    slug = "dos-vacas",
    repo = DOS_VACAS_REPO,
    texts = Translated(
        es = ModTexts(
            name = "Imagina que tienes 2 vacas",
            summary = "Un mod de broma en homenaje a Baity Bait: al criar dos vacas, «baitys» en vez de corazones y terneros con su cara.",
            status = "Publicado · Fabric y NeoForge",
            tagline = "Un mod de broma en homenaje a Baity Bait. Cría dos vacas y suena «Imagina que tienes " +
                "dos vacas», salen «baitys» en vez de corazones y el ternero lleva su cara hasta que crece.",
            sections = listOf(
                ModSection.Mechanics(
                    "Cómo funciona",
                    listOf(
                        Mechanic(
                            "«Baitys» en vez de corazones",
                            "Dale trigo a dos vacas o champiñacas: en vez de corazones salen baitys pequeñitas " +
                                "bailando, y las vacas enamoradas se ponen la cara feliz de Baity hasta que crían.",
                            Clip("1-baitys", "Dos vacas enamoradas con la cara feliz de Baity, rodeadas de baitys bailando"),
                        ),
                        Mechanic(
                            "Terneros con la cara de Baity",
                            "Todos los terneros de vaca y de champiñaca llevan la cara de Baity, que gira con su " +
                                "cabeza, hasta que se hacen adultos. También los del huevo de spawn o los que " +
                                "aparecen en el mundo.",
                            Clip("2-terneros", "Un ternero de champiñaca y uno de vaca, los dos con la cara de Baity"),
                        ),
                        Mechanic(
                            "Imagina que tienes dos vacas",
                            "Cuando nace el ternero suena «Imagina que tienes dos vacas», y lo oye cualquier " +
                                "jugador a 16 bloques.",
                            Clip("3-dos-vacas", "Dos vacas enamoradas justo antes de que nazca el ternero"),
                        ),
                    ),
                ),
                ModSection.Note(
                    "Sin configuración",
                    "Funciona con las vacas (todas sus variantes) y las champiñacas; el resto de animales sigue " +
                        "con sus corazones. El audio va en la categoría «Criaturas»: si no lo quieres oír, bájalo ahí.",
                ),
            ),
        ),
        en = ModTexts(
            name = "Imagina que tienes 2 vacas",
            summary = "A joke mod in honour of Baity Bait: breed two cows and get «baitys» instead of hearts and calves wearing his face.",
            status = "Released · Fabric and NeoForge",
            tagline = "A joke mod in honour of Baity Bait. Breed two cows and you hear «Imagina que tienes " +
                "dos vacas» («imagine you have two cows»), «baitys» pop out instead of hearts and the calf " +
                "wears his face until it grows up.",
            sections = listOf(
                ModSection.Mechanics(
                    "How it works",
                    listOf(
                        Mechanic(
                            "Baitys instead of hearts",
                            "Feed wheat to two cows or mooshrooms: instead of hearts, little dancing Baitys pop " +
                                "out, and the cows in love put on Baity's happy face until they breed.",
                            Clip("1-baitys", "Two cows in love wearing Baity's happy face, surrounded by dancing Baitys"),
                        ),
                        Mechanic(
                            "Calves wear Baity's face",
                            "Every cow and mooshroom calf wears Baity's face, turning with its head, until it " +
                                "grows up. Calves from spawn eggs or spawned with the world too.",
                            Clip("2-terneros", "A mooshroom calf and a cow calf, both wearing Baity's face"),
                        ),
                        Mechanic(
                            "Imagine you have two cows",
                            "When the calf is born you hear «Imagina que tienes dos vacas», loud enough for " +
                                "every player within 16 blocks.",
                            Clip("3-dos-vacas", "Two cows in love right before the calf is born"),
                        ),
                    ),
                ),
                ModSection.Note(
                    "No settings",
                    "Works with cows (all their variants) and mooshrooms; every other animal keeps its hearts. " +
                        "The sound plays in the «Friendly Creatures» category: turn it down there if you'd rather not hear it.",
                ),
            ),
        ),
    ),
)
