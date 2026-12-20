package com.braiso_22.cajondesastre.landing

/**
 * Loros parlanchines: todavía es una idea, sin repo ni clips.
 * Los textos resumen `ideas/minecraft-hablar-con-loros.md`; si cambia la idea, cambian aquí.
 */
internal val talkingParrots = Mod(
    slug = "talking-parrots",
    repo = null,
    texts = Translated(
        es = ModTexts(
            name = "Loros parlanchines",
            summary = "Enséñale palabras a tu loro y decide cada cuánto las dice.",
            status = "Idea · todavía sin código",
            tagline = "Los loros de verdad repiten lo que oyen; los de Minecraft no. Con este mod le enseñas " +
                "palabras a tu loro, y él las va soltando.",
            sections = listOf(
                ModSection.Note(
                    "El problema",
                    "En vanilla los loros se te suben al hombro, bailan con la música e imitan a veces a los " +
                        "mobs hostiles, pero no hay forma de hablar con ellos.",
                ),
                ModSection.Points(
                    "Cómo funcionaría",
                    listOf(
                        Point(
                            "Clic derecho en tu loro",
                            "Con el loro ya domesticado, el clic derecho abre su interfaz.",
                        ),
                        Point(
                            "Enséñale palabras",
                            "Cada palabra nueva que aprende te cuesta una semilla de remolacha.",
                        ),
                        Point(
                            "Tú decides cómo habla",
                            "Eliges cada cuánto habla y si dice cosas al azar o solo lo que le has enseñado.",
                        ),
                    ),
                ),
                ModSection.Note(
                    "Por decidir",
                    "Si se le enseña escribiendo o con la voz, cómo se ve cuando habla (bocadillo, chat o " +
                        "sonido), cuántas palabras puede saber y qué dice cuando habla al azar.",
                ),
            ),
        ),
        en = ModTexts(
            name = "Talking Parrots",
            summary = "Teach your parrot words and choose how often it says them.",
            status = "Idea · no code yet",
            tagline = "Real parrots repeat what they hear; Minecraft ones don't. With this mod you teach " +
                "your parrot words, and it keeps saying them.",
            sections = listOf(
                ModSection.Note(
                    "The problem",
                    "In vanilla, parrots ride on your shoulder, dance to music and sometimes imitate hostile " +
                        "mobs, but there is no way to talk to them.",
                ),
                ModSection.Points(
                    "How it would work",
                    listOf(
                        Point(
                            "Right-click your parrot",
                            "Once the parrot is tamed, right-clicking it opens its screen.",
                        ),
                        Point(
                            "Teach it words",
                            "Every new word it learns costs you a beetroot seed.",
                        ),
                        Point(
                            "You choose how it talks",
                            "Pick how often it speaks and whether it says random things or only what you taught it.",
                        ),
                    ),
                ),
                ModSection.Note(
                    "Still to decide",
                    "Whether you teach it by typing or with your voice, how it shows what it says (speech " +
                        "bubble, chat or sound), how many words it can learn and what it says when it talks at random.",
                ),
            ),
        ),
    ),
)
