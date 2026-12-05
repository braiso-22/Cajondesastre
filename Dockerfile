# syntax=docker/dockerfile:1

# ---------- Etapa 1: compilar el fat JAR del servidor Ktor ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Primero el wrapper y la configuración de Gradle para aprovechar la caché de capas
COPY gradlew settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle ./gradle
RUN chmod +x gradlew && ./gradlew --version --no-daemon

# Código fuente de los módulos (app/sharedLogic hace falta porque está en settings.gradle.kts)
COPY core ./core
COPY landing ./landing
COPY server ./server
COPY app ./app

RUN --mount=type=cache,target=/root/.gradle \
    ./gradlew :server:buildFatJar --no-daemon --no-configuration-cache

# ---------- Etapa 2: imagen de ejecución mínima ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S ktor && adduser -S ktor -G ktor
COPY --from=build /workspace/server/build/libs/server-all.jar ./server.jar
USER ktor

ENV PORT=8080
EXPOSE 8080

# Ajusta el heap al límite de memoria del contenedor (Container Apps: 0.5–4 GiB)
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/server.jar"]
