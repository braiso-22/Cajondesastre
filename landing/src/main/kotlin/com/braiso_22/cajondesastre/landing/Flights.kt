package com.braiso_22.cajondesastre.landing

/** Ruta de la página de Flights dentro de cada idioma: `/es/flights`. */
internal const val FLIGHTS_PAGE = "/flights"

/**
 * Flights: planificación de vuelos de una aerolínea. El código es privado y vive en su propio repo, y la app se
 * despliega aparte, como otra Container App del mismo entorno. Aquí solo se explica el proyecto y se enlaza a la app.
 *
 * La URL de la app llega por la variable de entorno `FLIGHTS_URL` (la pone el despliegue). Sin ella, la página no
 * enseña el botón.
 */
internal val flights = Mod(
    slug = "flights",
    repo = null,
    parent = LANDING_PAGE,
    app = System.getenv("FLIGHTS_URL")?.takeIf { it.isNotBlank() },
    texts = Translated(
        es = ModTexts(
            name = "Flights",
            summary = "Planificación de vuelos de una aerolínea, modelada con DDD y Event Storming.",
            status = "En desarrollo · código privado",
            tagline = "Un sistema para planificar los vuelos de una aerolínea: el programa de la temporada, qué " +
                "avión hace cada vuelo y, más adelante, las tripulaciones y la operación del día. Es sobre todo un " +
                "ejercicio de modelado del dominio.",
            sections = listOf(
                ModSection.Note(
                    "Cómo se diseña",
                    "El dominio sale de sesiones de Event Storming: eventos, comandos, actores y reglas del negocio, " +
                        "con las dudas apuntadas como preguntas abiertas. El código solo implementa lo que ya está " +
                        "decidido ahí.",
                ),
                ModSection.Points(
                    "Qué se puede hacer ya",
                    listOf(
                        Point(
                            "Programar vuelos",
                            "Con origen, destino y horas locales de cada aeropuerto, que es como se publica un " +
                                "horario. Se comparan por instante, así que los cambios de hora no engañan.",
                        ),
                        Point(
                            "Series",
                            "Un vuelo que se repite unos días de la semana durante un periodo. Al confirmarla " +
                                "genera todos sus vuelos y apunta los días que chocan con otros.",
                        ),
                        Point(
                            "Asignar aviones",
                            "Respetando el tiempo mínimo en tierra entre un vuelo y el siguiente del mismo avión, " +
                                "propio de cada aeropuerto o el de la compañía.",
                        ),
                        Point(
                            "Cancelar",
                            "Un vuelo cancelado no vuelve atrás, y queda en el historial de eventos.",
                        ),
                    ),
                ),
                ModSection.Table(
                    "Un contexto, un estilo",
                    head = listOf("Contexto", "Qué es", "Cómo se modela"),
                    rows = listOf(
                        listOf("Network Planning", "El programa de vuelos y las series", "Event Sourcing + CQRS"),
                        listOf("Crew Registry", "Tripulantes, funciones y habilitaciones", "Event Sourcing"),
                        listOf("Fleet Management", "Los aviones", "Active Record"),
                        listOf("Airport Registry", "Los aeropuertos y su tiempo en tierra", "Transaction Script"),
                    ),
                    note = "Solo los contextos centrales del negocio pagan el coste de guardar cada evento. Los " +
                        "catálogos de apoyo se quedan simples. Cada contexto es un módulo de Gradle aparte.",
                ),
                ModSection.Points(
                    "Por dentro",
                    listOf(
                        Point(
                            "Kotlin Multiplatform",
                            "El dominio no sabe nada de bases de datos ni de HTTP. Se prueba con repositorios en " +
                                "memoria, sin mocks.",
                        ),
                        Point(
                            "Ktor y React",
                            "Una API REST en Ktor y un front en React, servidos juntos desde la misma imagen.",
                        ),
                        Point(
                            "SQL Server con Exposed",
                            "Estado y eventos de cada agregado en Azure SQL, con columnas JSON nativas.",
                        ),
                        Point(
                            "Migraciones vigiladas",
                            "El plugin de Exposed escribe el SQL de cada cambio y Flyway lo aplica. Hooks de git, " +
                                "de la IA y el CI impiden olvidarse de una migración.",
                        ),
                    ),
                ),
            ),
        ),
        en = ModTexts(
            name = "Flights",
            summary = "Airline flight planning, modelled with DDD and Event Storming.",
            status = "In progress · private code",
            tagline = "A system to plan an airline's flights: the season's schedule, which aircraft flies each " +
                "flight and, later on, the crews and the day's operations. Above all, it's an exercise in domain " +
                "modelling.",
            sections = listOf(
                ModSection.Note(
                    "How it is designed",
                    "The domain comes from Event Storming sessions: events, commands, actors and business rules, " +
                        "with doubts written down as open questions. The code only implements what has already been " +
                        "decided there.",
                ),
                ModSection.Points(
                    "What it does today",
                    listOf(
                        Point(
                            "Schedule flights",
                            "With origin, destination and each airport's local times, which is how timetables are " +
                                "published. They are compared as instants, so clock changes don't fool it.",
                        ),
                        Point(
                            "Series",
                            "A flight that repeats on some weekdays over a period. Confirming it generates all " +
                                "its flights and records the days that clash with others.",
                        ),
                        Point(
                            "Assign aircraft",
                            "Respecting the minimum ground time between two flights of the same aircraft, set per " +
                                "airport or company-wide.",
                        ),
                        Point(
                            "Cancel",
                            "A cancelled flight can't come back, and it stays in the event history.",
                        ),
                    ),
                ),
                ModSection.Table(
                    "One context, one style",
                    head = listOf("Context", "What it is", "How it's modelled"),
                    rows = listOf(
                        listOf("Network Planning", "The flight schedule and series", "Event Sourcing + CQRS"),
                        listOf("Crew Registry", "Crew members, functions and type ratings", "Event Sourcing"),
                        listOf("Fleet Management", "The aircraft", "Active Record"),
                        listOf("Airport Registry", "Airports and their ground time", "Transaction Script"),
                    ),
                    note = "Only the core business contexts pay the cost of storing every event. The supporting " +
                        "catalogues stay simple. Each context is a separate Gradle module.",
                ),
                ModSection.Points(
                    "Under the hood",
                    listOf(
                        Point(
                            "Kotlin Multiplatform",
                            "The domain knows nothing about databases or HTTP. It's tested with in-memory " +
                                "repositories, no mocks.",
                        ),
                        Point(
                            "Ktor and React",
                            "A Ktor REST API and a React front end, served together from the same image.",
                        ),
                        Point(
                            "SQL Server with Exposed",
                            "Each aggregate's state and events in Azure SQL, with native JSON columns.",
                        ),
                        Point(
                            "Guarded migrations",
                            "The Exposed plugin writes the SQL for each change and Flyway applies it. Git hooks, AI " +
                                "hooks and CI make it impossible to forget a migration.",
                        ),
                    ),
                ),
            ),
        ),
    ),
)
