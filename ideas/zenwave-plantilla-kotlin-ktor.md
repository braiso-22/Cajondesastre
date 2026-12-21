# Plantilla de ZenWave SDK para Kotlin + Ktor

> Estado: idea con las decisiones del grill (2026-12-21). Sin código todavía.
> Decidido: se aporta como **PR a `zenwave-sdk-template-examples`**. Ivan lo ve bien y
> ofrece ayuda; cuando haya un proyecto de ejemplo montado, revisamos juntos si el prompt
> para crear plantillas nuevas (`NEW-EXAMPLE.md`) funciona bien.

## Idea original

Sale de la charla de Ivan Garcia Sainz-Aja en el Coruña JUG,
[DDD as Code: Markdown is the bottleneck](https://ivangsa.com/talks/2026-12-17-ddd-as-code-markdown-is-the-bottleneck/)
(17-12-2026).

[ZenWave SDK](https://github.com/ZenWave360/zenwave-sdk) genera código a partir de un
modelo de dominio en **ZDL** (entidades, API REST, eventos). Los generadores que hay para
Kotlin son de **Kotlin + Spring Boot**, y no me gusta ese stack. La idea es hacer un
**template set para Kotlin + Ktor**, con el mismo stack que ya uso en este repo.

En [zenwave-sdk-template-examples](https://github.com/ZenWave360/zenwave-sdk-template-examples)
hay template sets de la comunidad (`nodejs-rest-api`, `node-ssr-htmx`, `springmvc`,
`springmvc-jte`, `quarkus`), pero **ninguno es de Ktor**. Se aportará ahí como ejemplo
nuevo (`template-sets/kotlin-ktor/`).

## Cómo encaja en ZenWave

```mermaid
flowchart LR
    Z[zenwave-model.zdl] --> O[OpenAPI / AsyncAPI]
    Z --> G[ZdlProjectPlugin]
    T[template set<br/>kotlin-ktor] --> G
    A[archetype<br/>Gradle + Ktor] --> P
    G --> P[Proyecto generado]
    P --> C[Compilar y<br/>pasar tests]
```

Un template set es una carpeta con `zenwave-templates.yml`, plantillas Handlebars y
helpers en JS. No hace falta compilar Java para usarlo (`templates=<carpeta>#<sección>`).
El archetype trae lo que el proyecto necesita y no sale del modelo: Gradle, version
catalog, configuración de Ktor y Docker.

## Stack objetivo (grill del 2026-12-21)

| Capa | Elección | Alternativa a Spring |
|---|---|---|
| Alcance v1 | **Todo**: REST + BD + eventos + UI | — |
| HTTP | Ktor 3 (Netty), `ContentNegotiation` + kotlinx.serialization | Spring MVC + Jackson |
| Persistencia | **Exposed DSL + data classes** inmutables, repositorios con mapeo explícito, HikariCP | Spring Data JPA |
| BD | **PostgreSQL** en el archetype (como los demás del repo) | — |
| Inyección | **DI nativa de Ktor** (`ktor-server-di`, misma versión que Ktor) | Spring DI |
| Eventos | **Kafka + Avro**, reutilizando los modelos AsyncAPI/Avro del repo | Spring Cloud Stream |
| UI | **kotlinx.html + htmx** (server-side, como en `landing`) | Thymeleaf / JTE |
| Estructura | **Multi-módulo Gradle** (ver abajo) | — |
| Tests | `ktor-server-test-host` + kotlin-test | `@SpringBootTest` |
| Build | Gradle Kotlin DSL + version catalog | Maven |

### Módulos (borrador)

```mermaid
flowchart TB
    app[app<br/>main de Ktor + wiring] --> web & persistence & events
    web[adapters-web<br/>routes REST + UI kotlinx.html] --> application
    persistence[adapters-persistence<br/>tablas Exposed + repos] --> application
    events[adapters-events<br/>Kafka + Avro] --> application
    application[application<br/>servicios, commands, puertos] --> domain
    domain[domain<br/>data classes, eventos de dominio]
```

El build fuerza la arquitectura: `domain` y `application` no dependen de Ktor, Exposed
ni Kafka.

## Qué generaría a partir del ZDL

```mermaid
flowchart TB
    subgraph modelo[ZDL]
        E[entities]
        S[services + commands]
        R["@rest"]
        V[events]
    end
    E --> T1[Tablas Exposed<br/>+ data classes]
    E --> T2[DTOs @Serializable]
    S --> T3[Interfaz + impl<br/>de servicio]
    R --> T4["Routes de Ktor<br/>(fun Route.xxxRoutes)"]
    V --> T5[Publicadores de eventos]
    T1 & T3 & T4 --> T6[Tests con testApplication]
```

## Cómo hacerlo

Siguiendo el método que propone la charla y el
[NEW-EXAMPLE.md](https://github.com/ZenWave360/zenwave-sdk-template-examples/blob/main/NEW-EXAMPLE.md)
del repo de ejemplos:

1. Escribir a mano una **app de referencia** en Ktor para un modelo pequeño (p. ej. `customer`).
2. Darle a un agente la app y el ZDL para que **extraiga las plantillas** a partir de ella.
3. Generar, compilar y corregir en bucle hasta que el resultado compile y los tests pasen.
4. Probarla con otros modelos del repo de ejemplos (`order-fulfillment`…).

## Camino hasta la PR

```mermaid
flowchart LR
    F[Fork de<br/>template-examples] --> N["./new-example.sh kotlin-ktor"]
    N --> R[App de referencia<br/>Ktor con customer]
    R --> I[Revisar con Ivan<br/>el prompt NEW-EXAMPLE.md]
    I --> X[Extraer plantillas<br/>+ archetype ktor]
    X --> G["./generate.sh target kotlin-ktor"]
    G --> PR[PR al repo<br/>de templates]
```

Hace falta un **archetype nuevo** (`archetypes/ktor/`) y añadir su build a `generate.sh`,
porque los que hay son `node`, `quarkus` y `spring-boot`.

## Inyección de dependencias

Se usa la **DI nativa de Ktor** (`io.ktor:ktor-server-di`, 3.6.3 a fecha de 2026-12-21).
Se descartaron el wiring a mano y Koin 4.2.2.

- **Solo en el módulo `app`**: `domain`, `application` y los adapters reciben sus
  dependencias por constructor y no conocen la DI. La plantilla genera el bloque
  `dependencies { provide … }` recorriendo los servicios y adapters del ZDL.
- **Por qué Ktor DI**: es oficial y va con la versión de Ktor (sin librerías de terceros en
  la PR), cierra solo lo `AutoCloseable` al apagar (Hikari, producer de Kafka), admite
  resolución `suspend` y se sustituyen implementaciones en `testApplication`.
- **Lo que se acepta**: si falta una dependencia, falla al arrancar y no al compilar. Lo
  cubre un test generado que arranca la app con `testApplication`. Además, la API es joven.
- **Descartados**: a mano (sin ciclo de vida automático y suena menos a Ktor); Koin
  (dependencia de terceros, y Koin Annotations ensuciaría `domain`/`application`).
