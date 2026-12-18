package com.braiso_22.cajondesastre.landing

/**
 * Mixed Meals: cocinar comida y pociones en un Wok. Los clips salen de los GIF de
 * `docs/media/` de su repo, pasados a MP4 con un póster del último fotograma.
 */
internal const val MIXED_MEALS_REPO = "https://github.com/braiso-22/mixedmeals"

internal val mixedMeals = Mod(
    slug = "mixed-meals",
    repo = MIXED_MEALS_REPO,
    texts = Translated(
        es = ModTexts(
            name = "Mixed Meals",
            summary = "Cocina comida y pociones en un Wok: platos apilables cuyos efectos suman la duración de todas las pociones.",
            status = "Publicado · Fabric y NeoForge",
            tagline = "Cocina comida y pociones de vanilla juntas en un Wok. Salen platos apilables, " +
                "y las pociones del mismo efecto suman su duración: ocho de Visión nocturna, casi una hora.",
            sections = listOf(
                ModSection.Mechanics(
                    "Cómo funciona",
                    listOf(
                        Mechanic(
                            "Cocina en el Wok",
                            "Fabrica el Wok con un caldero, dos cadenas de hierro y una hoguera. Mete hasta nueve " +
                                "comidas o pociones, espera unos diez segundos y saca el plato: su descripción " +
                                "dice qué lleva. Las botellas vacías te las devuelve.",
                            Clip("1-cocinar", "Cocinando pan, zanahorias y filete en el Wok"),
                        ),
                        Mechanic(
                            "Las duraciones se suman",
                            "Pon al menos una comida y varias pociones del mismo efecto. El plato dura lo que " +
                                "todas juntas: seis pociones de Visión nocturna de 8 minutos dan un plato de 48.",
                            Clip("2-sumar-efectos", "Seis pociones de Visión nocturna y un pan, cocinados en un plato de 48 minutos"),
                        ),
                        Mechanic(
                            "Cómetelo",
                            "Al comerlo te da el efecto, como las pociones con las que lo hiciste. " +
                                "Y a diferencia de ellas, los platos se apilan.",
                            Clip("3-comer", "Comiendo el plato de noche: da Visión nocturna"),
                        ),
                    ),
                ),
                ModSection.Table(
                    "¿Qué plato sale?",
                    head = listOf("Si los ingredientes llevan…", "Sale un…"),
                    rows = listOf(
                        listOf("Pan", "Bocata"),
                        listOf("Carne (y no pan)", "Estofado"),
                        listOf("Verdura (y nada de lo anterior)", "Ensalada"),
                        listOf("Fruta (y nada de lo anterior)", "Macedonia"),
                        listOf("Ninguna de las anteriores", "Estofado"),
                    ),
                    note = "Si mezclas efectos distintos o solo echas pociones, sale Basura. " +
                        "Lo que alimenta el plato es la suma de sus ingredientes.",
                ),
            ),
        ),
        en = ModTexts(
            name = "Mixed Meals",
            summary = "Cook food and potions in a Wok: stackable meals whose effects add up the duration of every potion.",
            status = "Released · Fabric and NeoForge",
            tagline = "Cook vanilla food and potions together in a Wok. You get stackable meals, and potions " +
                "of the same effect add up their durations: eight Night Vision potions, almost an hour.",
            sections = listOf(
                ModSection.Mechanics(
                    "How it works",
                    listOf(
                        Mechanic(
                            "Cook in the Wok",
                            "Craft the Wok from a cauldron, two iron chains and a campfire. Put in up to nine " +
                                "foods or potions, wait about ten seconds and take your dish: its tooltip " +
                                "lists what went in. You get the empty bottles back.",
                            Clip("1-cocinar", "Cooking bread, carrots and steak in the Wok"),
                        ),
                        Mechanic(
                            "Durations add up",
                            "Add at least one food and several potions of the same effect. The meal lasts as " +
                                "long as all of them together: six 8-minute Night Vision potions make a 48-minute meal.",
                            Clip("2-sumar-efectos", "Six Night Vision potions and a bread cooked into one 48-minute meal"),
                        ),
                        Mechanic(
                            "Eat it",
                            "Eating it gives you the effect, like the potions it was made from. " +
                                "And unlike them, meals stack.",
                            Clip("3-comer", "Eating the meal at night gives Night Vision"),
                        ),
                    ),
                ),
                ModSection.Table(
                    "Which dish do I get?",
                    head = listOf("If your ingredients include…", "You get a…"),
                    rows = listOf(
                        listOf("Bread", "Sandwich"),
                        listOf("Meat (and no bread)", "Stew"),
                        listOf("Vegetables (and none above)", "Salad"),
                        listOf("Fruit (and none above)", "Fruit Salad"),
                        listOf("None of the above", "Stew"),
                    ),
                    note = "Mixing different effects, or cooking only potions, gives Garbage. " +
                        "A dish is as filling as all its ingredients put together.",
                ),
            ),
        ),
    ),
)
