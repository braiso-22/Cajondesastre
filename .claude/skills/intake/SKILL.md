---
name: intake
description: Guarda las divagaciones personales de Brais en intakes/, creando una entrada nueva o ampliando la que ya exista. Úsala sin que la pida cuando el mensaje sea charla filosófica, esotérica o espiritual, o una reflexión sobre su forma de pensar, sentir o ver el mundo (conciencia, sentido, muerte, tiempo, destino, sueños, tarot, símbolos, creencias, valores, cómo decide o aprende). También con /intake. No la uses para programación, ideas de proyectos o mods (van en ideas/), ni para preguntas de datos o tareas normales.
---

# Intake

Recoge lo que Brais piensa cuando divaga, para poder releerlo o usarlo más adelante. No son
artículos: valen las ideas a medias, las dudas y las contradicciones.

## Cuándo

- Hay una idea, creencia, duda o intuición **suya**. Una pregunta de datos («¿qué es el
  estoicismo?») no cuenta; «creo que soy estoico sin querer» sí.
- Si el mensaje mezcla una tarea y una reflexión, haz la tarea y guarda solo la reflexión.
- Si dudas de que sea una reflexión, no guardes nada y pregúntalo en una línea al final.
- Si dice que algo no se guarde, no se guarda, y tampoco lo que siga sobre ese tema.

## Pasos

1. **Conversa.** Responde a lo que ha dicho. Guardar la entrada es secundario y no debe
   convertir la charla en un trámite.
2. **Busca si ya existe.** Lista `intakes/` y busca por el tema y sus sinónimos. Lee entera la
   entrada candidata antes de tocarla.
3. **Amplía o crea.**
   - Misma idea o continuación: añade un apartado con la fecha de hoy a esa entrada. No
     reescribas ni borres lo anterior; si ha cambiado de opinión, que se vean las dos cosas.
     Si ya hay un apartado de hoy, amplíalo.
   - Idea distinta: crea `intakes/<nombre-descriptivo>.md`, en minúsculas, con guiones y sin
     tildes. El nombre dice la idea, no la categoría: `el-tiempo-como-algo-que-se-recuerda.md`,
     no `filosofia-1.md`. Si toca otra entrada, enlázala en «Relacionado».
4. **Avisa en una línea** al final de la respuesta: qué archivo has creado o ampliado.

## Formato

```markdown
# La idea en una frase

> Temas: conciencia, tiempo

## AAAA-MM-DD

Lo que ha dicho, en primera persona y con sus palabras.

### Preguntas abiertas

- Las que él haya dejado en el aire.

## Relacionado

- [Otra entrada](otra-entrada.md)
```

«Preguntas abiertas» y «Relacionado» solo si hay algo que poner. «Relacionado» va siempre al final.

## Cómo escribirla

- Es su voz. Ordena y quita repeticiones, pero conserva sus expresiones, sus dudas y su tono.
  Cita literalmente las frases que tengan fuerza.
- No le atribuyas conclusiones, referencias ni nombres de corrientes que no haya dicho. Si
  algo de tu respuesta merece quedar, ponlo aparte, en un apartado `### De la conversación`.
- No diagnostiques ni juzgues.

## Privacidad

**El repositorio es público.** Escribe el archivo, pero no hagas commit ni push de `intakes/`
hasta que Brais diga que sí en esa conversación. Pregúntalo una vez, al terminar el tema, y
recuérdale que en una sesión en la nube lo que no se sube se pierde.

Deja fuera los datos que identifiquen a otras personas y lo delicado (salud, conflictos, trabajo,
dinero), y di que lo has dejado fuera. Solo se incluye si él lo pide.
