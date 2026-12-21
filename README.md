This is a Kotlin Multiplatform project targeting Web, Server.

* [/app/sharedLogic](./app/sharedLogic/src) is for the code that will be shared between app targets in the project.
  The most important subfolder is [commonMain](./app/sharedLogic/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/app/webApp](./app/webApp) contains a React web application. It uses the Kotlin/JS library produced
  by the [sharedLogic](./app/sharedLogic) module.

* [/core](./core/src) is for the code that will be shared between all targets in the project.
  The most important subfolder is [commonMain](./core/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/server](./server/src/main/kotlin) is for the Ktor server application. Routes are split by prefix:
  web pages are served from `/` and every API endpoint lives under `/api` (see `api/ApiRoutes.kt`).

* [/landing](./landing/src/main/kotlin) serves the landing page at `/`, rendered on the server with kotlinx-html.

All JVM modules use a **JDK 25** toolchain (Gradle downloads it if it is missing).

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Server: `./gradlew :server:run`
- Web app:
  1. Install [Node.js](https://nodejs.org/en/download) (which includes `npm`)
  2. Build and run the web application:
     ```shell
     npm run build:shared
     npm install
     npm run start
     ```

### Base de datos (Azure SQL + Exposed)

El servidor usa Azure SQL Database (oferta free, serverless con pausa automática) con Exposed
(`server/src/main/kotlin/.../db/AppDatabase.kt`). Solo se conecta si existen estas variables de entorno:

| Variable | Valor |
|---|---|
| `DB_SERVER` | `cajondesastre-sql.database.windows.net` |
| `DB_NAME` | `cajondesastre` |
| `DB_AUTH` | Opcional. `ActiveDirectoryDefault` por defecto; en la Container App, `ActiveDirectoryManagedIdentity` |

- El servidor solo admite autenticación de Entra ID: no hay usuario ni contraseña. En la Container App se usa
  su managed identity (usuario `cajondesastre` en la base, con permisos de lectura, escritura y DDL).
- Para conectarte desde local a la base de Azure (solo para revisar algo de producción) se usa tu sesión de `az`,
  que tiene que estar en la suscripción personal (`az account set --subscription "Pruebas azure"`), y tu IP tiene
  que estar en el firewall del servidor (regla `dev-local`).
- Recursos: servidor `cajondesastre-sql` (France Central; Spain Central no admite la oferta free) en el RG `pruebas`.
- `GET /api/db/health` hace un `SELECT 1`. Despierta la base si está pausada y gasta cuota gratuita
  (100.000 vCore·s al mes), así que no lo uses como health check periódico. Por lo mismo, el pool no
  mantiene conexiones abiertas en reposo ni conecta al arrancar.

#### Desarrollo local con Docker

En local se usa SQL Server 2025 en Docker (`compose.yaml`), el mismo motor que Azure SQL. No toca producción
ni gasta cuota.

```shell
docker compose up -d   # levanta SQL Server y crea la base `cajondesastre`
```

Después arranca el servidor con la run configuration **server (DB local en Docker)**, o desde la terminal:

```shell
DB_SERVER=localhost DB_NAME=cajondesastre DB_USER=sa DB_PASSWORD=Cajon_desastre_local1 ./gradlew :server:run
```

- Con `DB_USER` y `DB_PASSWORD` se usa usuario y contraseña de SQL Server en vez de Entra ID. La contraseña es
  solo del contenedor local.
- Los datos se guardan en el volumen `sqlserver-data`. Para empezar de cero: `docker compose down -v`.
- En Apple Silicon la imagen corre emulada (no hay versión arm64): activa Rosetta en Docker Desktop
  (*Settings → General → Use Rosetta for x86_64/amd64 emulation*).

### Flights

La página `/es/flights` (y `/en/flights`) explica Flights, un proyecto de modelado de dominio cuyo código es
privado y vive en otro repo. La app se despliega aparte, como otra Container App del mismo entorno. El botón «Abrir
la app» sale solo si la Container App `cajondesastre` tiene la variable `FLIGHTS_URL` con su dirección.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Server tests: `./gradlew :server:test`
- Web tests: `./gradlew :app:sharedLogic:jsTest`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
